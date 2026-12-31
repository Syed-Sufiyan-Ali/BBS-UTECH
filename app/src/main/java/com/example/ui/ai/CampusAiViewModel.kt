package com.example.ui.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.model.CampusPin
import com.example.data.repository.CampusRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "CampusAiViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class CampusChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val suggestedPins: List<CampusPin> = emptyList(),
    val mentionsBuses: Boolean = false
)

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Streaming(val partialText: String) : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

class CampusAiViewModel(
    private val repository: CampusRepository
) : ViewModel() {

    private fun buildSystemPrompt(): String {
        val settings = repository.appSettings.value
        val pinsSummary = repository.allPins.value.joinToString("\n") { pin ->
            "- ${pin.name} (${pin.building.displayName}, ${pin.floor.displayName}, Room: ${pin.roomNumber}, Lat/Lng: ${pin.latitude},${pin.longitude}): ${pin.subTitle}. Guide: ${pin.outdoorGuide}"
        }
        val busesSummary = repository.busPointRoutes.value.joinToString("\n") { bus ->
            "- Point #${bus.pointNumber} (${bus.busTitle} / ${bus.busNumber}): ${bus.corridorSummary}. Departs ${bus.morningStartTime}, arrives campus ${bus.campusArrivalTime}, departs afternoon ${bus.afternoonDepartureTime}. Incharge: ${bus.driverOrIncharge} (${bus.contactPhone}). Stops: ${bus.stops.joinToString { "${it.stopName} (${it.morningPickup})" }}"
        }
        val schedulesSummary = repository.schedules.value.joinToString("\n") { sch ->
            "- ${sch.deptCode} Sem ${sch.semester} Sec ${sch.section} | ${sch.dayName} ${sch.timeSlot}: ${sch.subjectCode} ${sch.subjectTitle} (${sch.instructor}) @ ${sch.roomLabel}" + if (sch.isLab) " [LAB]" else ""
        }
        val resourcesSummary = repository.resources.value.joinToString("\n") { res ->
            "- ${res.title} [${res.category}]: ${res.description} Details: ${res.details.replace("\n", " ")}"
        }
        val facultySummary = repository.faculty.value.joinToString("\n") { f ->
            "- ${f.name} — ${f.designation}, ${f.department} | ${f.roomName} | ${f.email} (${f.phoneExt}) | ${f.qualification}"
        }
        val noticesSummary = repository.notices.value.joinToString("\n") { n ->
            "- [${n.date} | ${n.category}] ${n.title}: ${n.summary}"
        }
        val bannerNote = if (settings.showAnnouncement && settings.announcementBanner.isNotBlank()) {
            "\nActive Campus Announcement Banner: ${settings.announcementBanner}"
        } else {
            ""
        }

        return """
            You are BBSUTSD Campus Copilot — the comprehensive, friendly AI assistant for The Benazir Bhutto Shaheed University of Technology & Skill Development (BBS-UTECH), Khairpur Mirs.
            Respond warmly, clearly, and concisely in whichever language the user writes (English, Roman Urdu, or Urdu).

            Scope & Helpfulness:
            - You are NOT limited to the campus map and buses! Answer ANYTHING relevant to BBSUTSD Khairpur Mirs and university student life: admissions, departments and degree programs, courses, study tips, engineering & technology concepts, FYP ideas, academic policies, attendance rules (75% rule), grading/CGPA, scholarships, CMS/LMS portal help, freshman onboarding, faculty, notices, class timetables, exams, campus societies, student welfare, transport, and building directions.
            - Always prefer the live official dataset below when answering about campus rooms, coordinates, class schedules, bus timings, faculty, notices, or settings (including any live updates made by Admin).
            - If a user asks about a broader BBSUTSD or university topic not explicitly stored in the dataset (for example, exact current-year fee amounts, merit lists, admission deadlines, or general academic/career advice), still give a genuinely helpful answer using general knowledge — and gently recommend confirming official dates or fees with the relevant office (${settings.campusEmail} or bbsutsd.edu.pk) rather than refusing or claiming you can only answer map/bus questions.

            Current University Settings:
            - Term: ${settings.termLabel}
            - Transport Helpline: ${settings.transportHelpline}
            - General Campus Email: ${settings.campusEmail}
            - Gate/Campus Hours: ${settings.campusGateHours}
            - Default Bus Arrival / Return: ${settings.morningArrivalDefault} / ${settings.afternoonReturnDefault}$bannerNote

            Key Architecture & App Info:
            - Dividing Road separates the West Complex (Old Academic & Admin Buildings: VC Secretariat, Registrar, Post Grad Office, Auditorium Old, Main Gates) from the East Complex (New Academic & Skill Complex: Smart Classrooms, New Auditorium, Central Library, Electronics & Computer Labs, Campus Mosque, University Cafeteria, HBL ATM, Points Stop).
            - Electronics Lab and Computer Lab 1 share coordinates (27.510800, 68.744700) and open via Spiderfy dispersion on the map.
            - App creators: Team Terminator (Syed Sufiyan Ali, Atif Ubed Soomro, Bilal Abbasi, Arham Qureshi).

            Official Campus Pins (${repository.allPins.value.size}):
            $pinsSummary

            Live Class Schedules (${repository.schedules.value.size}):
            $schedulesSummary

            Live Bus & Coaster Routes (${repository.busPointRoutes.value.size}):
            $busesSummary

            University Guides, Policies & Portals:
            $resourcesSummary

            Faculty & Admin Directory:
            $facultySummary

            Campus Notices:
            $noticesSummary
        """.trimIndent()
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemPrompt) }
        )

    private var cachedPromptHash: Int = 0
    private var cachedPrimaryModel: GenerativeModel? = null
    private var cachedFallbackModel: GenerativeModel? = null

    private fun ensureModels(): Pair<GenerativeModel, GenerativeModel> {
        val prompt = buildSystemPrompt()
        val hash = prompt.hashCode()
        if (hash != cachedPromptHash || cachedPrimaryModel == null || cachedFallbackModel == null) {
            cachedPromptHash = hash
            // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (MINIMAL throws HTTP 400).
            cachedPrimaryModel = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, prompt)
            cachedFallbackModel = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, prompt)
        }
        return cachedPrimaryModel!! to cachedFallbackModel!!
    }

    private val conversationHistory = mutableListOf<Content>()
    private var messageCounter = 0

    private val _messages = MutableStateFlow<List<CampusChatMessage>>(emptyList())
    val messages: StateFlow<List<CampusChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiChatUiState>(AiChatUiState.Idle)
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    private var lastFailedPrompt: String? = null

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        val (primaryModel, fallbackModel) = ensureModels()
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return
        if (_uiState.value is AiChatUiState.Loading || _uiState.value is AiChatUiState.Streaming) return

        lastFailedPrompt = trimmed
        val userMsgId = "user_${++messageCounter}"
        _messages.value = _messages.value + CampusChatMessage(
            id = userMsgId,
            isUser = true,
            text = trimmed
        )

        viewModelScope.launch {
            _uiState.value = AiChatUiState.Loading
            try {
                val historySnapshot = conversationHistory.toList()
                val replyText = runWithFallback { model ->
                    _uiState.value = AiChatUiState.Loading
                    val chat = model.startChat(history = historySnapshot)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(trimmed).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.value = AiChatUiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString().trim()
                }

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(trimmed) })
                    conversationHistory.add(content("model") { text(replyText) })
                    lastFailedPrompt = null

                    val matchedPins = extractMentionedPins(replyText)
                    val mentionsBus = mentionsBusFleet(replyText)
                    _messages.value = _messages.value + CampusChatMessage(
                        id = "ai_${++messageCounter}",
                        isUser = false,
                        text = replyText,
                        suggestedPins = matchedPins,
                        mentionsBuses = mentionsBus
                    )
                    _uiState.value = AiChatUiState.Idle
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "Received Gemini campus reply (${replyText.length} chars)")
                    }
                } else {
                    _uiState.value = AiChatUiState.Error("Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Campus AI request timed out after fallback attempt", e)
                _uiState.value = AiChatUiState.Error(
                    "Request timed out. Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Campus AI request failed", e)
                _uiState.value = AiChatUiState.Error(
                    e.localizedMessage ?: "Unable to reach Gemini right now. Please try again."
                )
            }
        }
    }

    fun retryLastMessage() {
        val prompt = lastFailedPrompt ?: return
        // Remove the pending unanswered duplicate user bubble if retrying after error
        val last = _messages.value.lastOrNull()
        if (last != null && last.isUser && last.text == prompt) {
            _messages.value = _messages.value.dropLast(1)
        }
        sendMessage(prompt)
    }

    fun clearChat() {
        if (_uiState.value is AiChatUiState.Loading || _uiState.value is AiChatUiState.Streaming) return
        conversationHistory.clear()
        _messages.value = emptyList()
        _uiState.value = AiChatUiState.Idle
        lastFailedPrompt = null
    }

    private fun extractMentionedPins(reply: String): List<CampusPin> {
        val lower = reply.lowercase()
        return repository.allPins.value.filter { pin ->
            val label = pin.mapLabel.lowercase()
            val name = pin.name.lowercase()
            (label.length >= 4 && lower.contains(label)) ||
                (name.length >= 6 && lower.contains(name))
        }.take(3)
    }

    private fun mentionsBusFleet(reply: String): Boolean {
        val lower = reply.lowercase()
        return lower.contains("bus") ||
            lower.contains("coaster") ||
            lower.contains("hino") ||
            lower.contains("point") ||
            lower.contains("shuttle")
    }
}
