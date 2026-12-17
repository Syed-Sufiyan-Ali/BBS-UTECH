package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CampusCrimson
import com.example.ui.theme.CampusCrimsonTint
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EspressoBorder
import com.example.ui.theme.EspressoObsidian
import com.example.ui.theme.HazelnutBorder
import com.example.ui.theme.InkBlack
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MonoFontFamily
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
import com.example.ui.theme.WalnutNight
import com.example.ui.theme.warmShadow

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
            .background(PorcelainCanvas)
            .testTag("gemini_bot_screen")
    ) {
        // =====================================================================
        // 1. ESPRESSO-OBSIDIAN GEMINI HEADER BAR
        // =====================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(EspressoObsidian, RoastedBark, WalnutNight)
                    )
                )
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
                                text = "GEMINI • CAMPUS COPILOT",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrassGold
                            )
                        }
                        Text(
                            text = "BBSUTSD Smart Guide",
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
        // 3. COMPOSER BAR
        // =====================================================================
        Surface(
            color = PureSurface,
            border = BorderStroke(1.dp, HazelnutBorder),
            modifier = Modifier
                .fillMaxWidth()
                .warmShadow(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputDraft,
                    onValueChange = { inputDraft = it },
                    placeholder = {
                        Text(
                            text = "Ask about labs, buses, offices...",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = SlateGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitMessage() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PorcelainCanvas,
                        unfocusedContainerColor = PorcelainCanvas,
                        focusedBorderColor = RoastedWalnut,
                        unfocusedBorderColor = HazelnutBorder,
                        focusedTextColor = InkBlack,
                        unfocusedTextColor = InkBlack,
                        cursorColor = RoastedWalnut
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gemini_input_field")
                )

                val sendInteraction = remember { MutableInteractionSource() }
                val sendPressed by sendInteraction.collectIsPressedAsState()
                val sendScale by animateFloatAsState(
                    targetValue = if (sendPressed) 0.92f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "gemini_send_scale"
                )
                val canSend = inputDraft.trim().isNotEmpty() && !isBusy

                Surface(
                    color = if (canSend) BrassGold else ToastedCreamTint,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (canSend) BrassGold else HazelnutBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = sendScale
                            scaleY = sendScale
                        }
                        .clip(CircleShape)
                        .clickable(
                            enabled = canSend,
                            interactionSource = sendInteraction,
                            indication = null,
                            onClick = submitMessage
                        )
                        .testTag("gemini_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send prompt to Gemini",
                            tint = if (canSend) EspressoObsidian else SlateGray.copy(alpha = 0.55f),
                            modifier = Modifier.size(20.dp)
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
        "Electronics & Computer Lab kahan hai?",
        "Bus 03 Sukkur timing & stops batao",
        "Guide me from Main Gate to Central Library",
        "Who built this BBSUTSD campus app?"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = PureSurface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, HazelnutBorder),
            modifier = Modifier
                .fillMaxWidth()
                .warmShadow(6.dp, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = WalnutNight,
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp)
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
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Assalam-o-Alaikum!",
                            fontFamily = DisplayFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkBlack
                        )
                        Text(
                            text = "Powered by Firebase AI Logic • Gemini",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = RoastedWalnut
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Ask me anything about BBSUTSD Khairpur Mirs—building directions, labs, offices, Main Gate distances, or any of the 7 official city bus & coaster timetables (in English or Roman Urdu).",
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = SlateGray
                )
            }
        }

        Text(
            text = "TRY ASKING",
            fontFamily = MonoFontFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = RoastedWalnut,
            modifier = Modifier.padding(start = 4.dp)
        )

        starterPrompts.forEachIndexed { idx, prompt ->
            Surface(
                color = PureSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, HazelnutBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .warmShadow(2.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onPromptSelected(prompt) }
                    .testTag("gemini_starter_prompt_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = RoastedWalnut,
                        modifier = Modifier.size(15.dp)
                    )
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.isUser) {
            Surface(
                color = WalnutNight,
                shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
                border = BorderStroke(1.dp, EspressoBorder),
                modifier = Modifier.fillMaxWidth(0.84f)
            ) {
                Text(
                    text = message.text,
                    fontFamily = BodyFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = IvoryCream,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                )
            }
        } else {
            Surface(
                color = PureSurface,
                shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                border = BorderStroke(1.dp, HazelnutBorder),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .warmShadow(4.dp, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.text,
                        fontFamily = BodyFontFamily,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = InkBlack
                    )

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
    val pulseTransition = rememberInfiniteTransition(label = "gemini_pulse")
    val alpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Surface(
        color = PureSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HazelnutBorder),
        modifier = Modifier.graphicsLayer { this.alpha = alpha }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = RoastedWalnut,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Gemini is checking BBSUTSD campus guide...",
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                color = SlateGray
            )
        }
    }
}

@Composable
private fun GeminiStreamingBubble(partialText: String) {
    Surface(
        color = PureSurface,
        shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
        border = BorderStroke(1.dp, BrassGold),
        modifier = Modifier.fillMaxWidth(0.92f)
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
            Text(
                text = partialText,
                fontFamily = BodyFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = InkBlack
            )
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
