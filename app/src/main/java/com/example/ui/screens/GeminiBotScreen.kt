package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CampusPin
import com.example.ui.MainViewModel
import com.example.ui.ai.AiChatUiState
import com.example.ui.ai.CampusAiViewModel
import com.example.ui.ai.CampusChatMessage
import com.example.ui.components.RichCampusReplyText
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusCrimson
import com.example.ui.theme.CampusCrimsonTint
import com.example.ui.theme.CampusEmeraldDark
import com.example.ui.theme.CampusEmeraldTint
import com.example.ui.theme.CampusGradients
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EspressoBorder
import com.example.ui.theme.EspressoObsidian
import com.example.ui.theme.HazelnutBorder
import com.example.ui.theme.InkBlack
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedGray
import com.example.ui.theme.PixelBlue
import com.example.ui.theme.PixelBlueTint
import com.example.ui.theme.PorcelainCanvas
import com.example.ui.theme.PureSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoastedBark
import com.example.ui.theme.RoastedWalnut
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SlateGray
import com.example.ui.theme.ToastedCreamTint
import com.example.ui.theme.TonalMist
import com.example.ui.theme.WalnutNight
import com.example.ui.theme.planarGlassSheen
import com.example.ui.theme.warmShadow
import kotlinx.coroutines.delay

private val QUICK_TOPIC_PROMPTS = listOf(
    "Admissions" to "What documents and steps are required for new admissions at BBSUTSD?",
    "CGPA Rules" to "Explain the grading scale, GPA, and 75% attendance rule at BBSUTSD.",
    "CMS Portal" to "How do students log in to the BBSUTSD CMS / LMS portal?",
    "Bus Fleet" to "List all BBSUTSD morning bus & coaster routes and departure timings.",
    "Labs & Lib" to "Where are Electronics Lab, Computer Lab 1, and Central Library?",
    "Scholarships" to "What scholarships are available and where is the SWO office?"
)

@Composable
fun GeminiBotScreen(
    mainViewModel: MainViewModel,
    aiViewModel: CampusAiViewModel,
    onAfterNavigationAction: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val messages by aiViewModel.messages.collectAsState()
    val uiState by aiViewModel.uiState.collectAsState()
    var inputDraft by remember { mutableStateOf("") }
    var composerFocused by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val isBusy = uiState is AiChatUiState.Loading || uiState is AiChatUiState.Streaming

    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty() || uiState is AiChatUiState.Streaming || uiState is AiChatUiState.Loading) {
            val lastIdx = listState.layoutInfo.totalItemsCount - 1
            if (lastIdx >= 0) {
                listState.animateScrollToItem(lastIdx)
            }
        }
    }

    val submitMessage = {
        val text = inputDraft.trim()
        if (text.isNotEmpty() && !isBusy) {
            inputDraft = ""
            aiViewModel.sendMessage(text)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CampusGradients.silkCanvas)
            .testTag("gemini_bot_screen")
    ) {
        // =====================================================================
        // 1. ESPRESSO-OBSIDIAN GEMINI HEADER BAR + PLANAR SHEEN
        // =====================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CampusGradients.espressoHero)
                .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.14f)
                .border(1.dp, EspressoBorder)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bbsutsd_signature_logo_1795881011709),
                        contentDescription = "BBSUTSD Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, BrassGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(LuminousEmerald)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GEMINI • UNIVERSITY COPILOT",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrassGold
                            )
                        }
                        Text(
                            text = "BBSUTSD Smart Assistant",
                            fontFamily = DisplayFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IvoryCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { aiViewModel.clearChat() },
                    enabled = messages.isNotEmpty() && !isBusy,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("gemini_clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Start new Gemini conversation",
                        tint = if (messages.isNotEmpty() && !isBusy) BrassGold else SandstoneMuted.copy(alpha = 0.45f)
                    )
                }
            }
        }

        // =====================================================================
        // 2. CONVERSATION THREAD + STARTER PROMPTS
        // =====================================================================
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    GeminiWelcomeStarterCard(
                        onPromptSelected = { prompt -> aiViewModel.sendMessage(prompt) }
                    )
                }
            }

            items(messages, key = { it.id }) { msg ->
                GeminiChatBubble(
                    message = msg,
                    onLocatePin = { pin ->
                        onAfterNavigationAction()
                        mainViewModel.locatePinOutdoor(pin)
                    },
                    onOpenBuses = {
                        onAfterNavigationAction()
                        mainViewModel.openBusTimings()
                    }
                )
            }

            when (val state = uiState) {
                is AiChatUiState.Loading -> {
                    item(key = "streaming_loading") {
                        GeminiThinkingBubble()
                    }
                }
                is AiChatUiState.Streaming -> {
                    item(key = "streaming_partial") {
                        GeminiStreamingBubble(partialText = state.partialText)
                    }
                }
                is AiChatUiState.Error -> {
                    item(key = "streaming_error") {
                        GeminiErrorCard(
                            errorMessage = state.message,
                            onRetry = { aiViewModel.retryLastMessage() }
                        )
                    }
                }
                AiChatUiState.Idle -> Unit
            }
        }

        // =====================================================================
        // 3. FLOATING QUICK-TOPIC RIBBON + TACTILE CAPSULE COMPOSER
        // =====================================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PorcelainCanvas.copy(alpha = 0f),
                            PorcelainCanvas.copy(alpha = 0.92f),
                            PureSurface
                        )
                    )
                )
                .padding(top = 6.dp, bottom = 10.dp)
        ) {
            // One-tap University Topic Chips right above the text box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QUICK_TOPIC_PROMPTS.forEach { (label, fullPrompt) ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(CampusGradients.toastedCreamSilk)
                            .planarGlassSheen(highlightColor = PureWhite, intensity = 0.25f)
                            .border(1.dp, HazelnutBorder, RoundedCornerShape(50))
                            .clickable(enabled = !isBusy) {
                                aiViewModel.sendMessage(fullPrompt)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = RoastedWalnut,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = label,
                                fontFamily = MonoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val composerBorderColor by animateColorAsState(
                targetValue = if (composerFocused) RoastedWalnut else HazelnutBorder,
                animationSpec = tween(200),
                label = "composer_border"
            )
            val composerBorderWidth by animateDpAsState(
                targetValue = if (composerFocused) 1.7.dp else 1.dp,
                animationSpec = tween(200),
                label = "composer_border_w"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .warmShadow(if (composerFocused) 10.dp else 5.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(CampusGradients.cardSilkLight)
                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.36f)
                    .border(composerBorderWidth, composerBorderColor, RoundedCornerShape(28.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 38.dp)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputDraft.isEmpty()) {
                            Text(
                                text = "Ask about courses, CGPA, admissions, buses...",
                                fontFamily = BodyFontFamily,
                                fontSize = 13.sp,
                                color = MutedGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = inputDraft,
                            onValueChange = { inputDraft = it },
                            maxLines = 4,
                            textStyle = TextStyle(
                                fontFamily = BodyFontFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = InkBlack
                            ),
                            cursorBrush = SolidColor(RoastedWalnut),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submitMessage() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { composerFocused = it.isFocused }
                                .testTag("gemini_input_field")
                        )
                    }

                    val sendInteraction = remember { MutableInteractionSource() }
                    val sendPressed by sendInteraction.collectIsPressedAsState()
                    val sendScale by animateFloatAsState(
                        targetValue = if (sendPressed) 0.90f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "gemini_send_scale"
                    )
                    val canSend = inputDraft.trim().isNotEmpty() && !isBusy

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                scaleX = sendScale
                                scaleY = sendScale
                            }
                            .clip(CircleShape)
                            .background(
                                if (canSend) CampusGradients.espressoHero
                                else CampusGradients.toastedCreamSilk
                            )
                            .planarGlassSheen(
                                highlightColor = if (canSend) BrassGoldSoft else PureWhite,
                                intensity = 0.24f
                            )
                            .border(
                                1.dp,
                                if (canSend) BrassGold.copy(alpha = 0.55f) else HazelnutBorder,
                                CircleShape
                            )
                            .clickable(
                                enabled = canSend,
                                interactionSource = sendInteraction,
                                indication = null,
                                onClick = submitMessage
                            )
                            .testTag("gemini_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send prompt to Gemini",
                            tint = if (canSend) BrassGold else SlateGray.copy(alpha = 0.5f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GeminiWelcomeStarterCard(
    onPromptSelected: (String) -> Unit
) {
    val starterPrompts = listOf(
        "What is the CGPA & 75% attendance rule at BBSUTSD?",
        "How do freshmen get ID card, library & CMS portal access?",
        "Bus 03 Sukkur timing & stops batao",
        "Electronics & Computer Lab kahan hai?"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .warmShadow(6.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(CampusGradients.espressoHero)
                .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.14f)
                .border(1.dp, EspressoBorder, RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = BrassGold.copy(alpha = 0.16f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Assalam-o-Alaikum!",
                            fontFamily = DisplayFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IvoryCream
                        )
                        Text(
                            text = "Full University Knowledge • English & Roman Urdu",
                            fontFamily = MonoFontFamily,
                            fontSize = 9.5.sp,
                            color = BrassGoldSoft
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Ask anything about BBSUTSD Khairpur Mirs — admissions, exams, CGPA rules, scholarships, CMS portal, faculty offices, classes, study guidance, campus directions, or bus routes.",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 19.sp,
                    color = SandstoneMuted
                )
            }
        }

        Text(
            text = "SUGGESTED QUESTIONS",
            fontFamily = MonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = RoastedWalnut,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )

        starterPrompts.forEachIndexed { idx, prompt ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .warmShadow(3.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(CampusGradients.cardSilkLight)
                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.34f)
                    .border(1.dp, HazelnutBorder, RoundedCornerShape(18.dp))
                    .clickable { onPromptSelected(prompt) }
                    .testTag("gemini_starter_prompt_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(ToastedCreamTint)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = RoastedWalnut,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = prompt,
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkBlack
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeminiChatBubble(
    message: CampusChatMessage,
    onLocatePin: (CampusPin) -> Unit,
    onOpenBuses: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(message.id) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            val bubbleShape = RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .warmShadow(4.dp, bubbleShape)
                    .clip(bubbleShape)
                    .background(CampusGradients.walnutNightStage)
                    .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.14f)
                    .border(1.dp, EspressoBorder, bubbleShape)
            ) {
                Text(
                    text = message.text,
                    fontFamily = BodyFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = IvoryCream,
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp)
                )
            }
        } else {
            val aiBubbleShape = RoundedCornerShape(22.dp, 22.dp, 22.dp, 6.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .warmShadow(5.dp, aiBubbleShape)
                    .clip(aiBubbleShape)
                    .background(CampusGradients.cardSilkLight)
                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.36f)
                    .border(1.dp, HazelnutBorder, aiBubbleShape)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = RoastedWalnut,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GEMINI COPILOT",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoastedWalnut
                            )
                        }

                        Surface(
                            color = if (copied) CampusEmeraldTint else TonalMist,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    clipboard.setText(AnnotatedString(message.text))
                                    copied = true
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy reply",
                                    tint = if (copied) CampusEmeraldDark else SlateGray,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (copied) "Copied" else "Copy",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (copied) CampusEmeraldDark else SlateGray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    RichCampusReplyText(rawText = message.text)

                    AnimatedVisibility(
                        visible = message.suggestedPins.isNotEmpty() || message.mentionsBuses,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            message.suggestedPins.forEach { pin ->
                                Surface(
                                    color = PixelBlueTint,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, PixelBlue.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onLocatePin(pin) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = PixelBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Map: ${pin.mapLabel.ifBlank { pin.name }}",
                                            fontFamily = DisplayFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PixelBlue
                                        )
                                    }
                                }
                            }
                            if (message.mentionsBuses) {
                                Surface(
                                    color = ToastedCreamTint,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, HazelnutBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onOpenBuses)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DirectionsBus,
                                            contentDescription = null,
                                            tint = RoastedWalnut,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Open Bus Timings",
                                            fontFamily = DisplayFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoastedWalnut
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeminiThinkingBubble() {
    val transition = rememberInfiniteTransition(label = "gemini_wave")
    val bar1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(460), RepeatMode.Reverse),
        label = "bar1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(460, delayMillis = 120), RepeatMode.Reverse),
        label = "bar2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(460, delayMillis = 240), RepeatMode.Reverse),
        label = "bar3"
    )

    Box(
        modifier = Modifier
            .warmShadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(CampusGradients.cardSilkLight)
            .planarGlassSheen(highlightColor = PureWhite, intensity = 0.35f)
            .border(1.dp, HazelnutBorder, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(16.dp)
            ) {
                listOf(bar1, bar2, bar3).forEach { factor ->
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height((6 + factor * 10).dp)
                            .clip(RoundedCornerShape(50))
                            .background(CampusGradients.brassMetallic)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Gemini is thinking...",
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = SlateGray
            )
        }
    }
}

@Composable
private fun GeminiStreamingBubble(partialText: String) {
    val streamShape = RoundedCornerShape(22.dp, 22.dp, 22.dp, 6.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .warmShadow(4.dp, streamShape)
            .clip(streamShape)
            .background(CampusGradients.cardSilkLight)
            .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.25f)
            .border(1.2.dp, BrassGold, streamShape)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "GEMINI STREAMING...",
                fontFamily = MonoFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = RoastedWalnut
            )
            Spacer(modifier = Modifier.height(6.dp))
            RichCampusReplyText(rawText = partialText)
        }
    }
}

@Composable
private fun GeminiErrorCard(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Surface(
        color = CampusCrimsonTint,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CampusCrimson.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gemini_error_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Unable to get Gemini response",
                fontFamily = DisplayFontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = CampusCrimson
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorMessage,
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                color = InkBlack
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusCrimson,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = "Retry",
                    fontFamily = DisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
