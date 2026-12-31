package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusCrimson
import com.example.ui.theme.CampusGradients
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EspressoBorder
import com.example.ui.theme.EspressoObsidian
import com.example.ui.theme.HazelnutBorder
import com.example.ui.theme.InkBlack
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedGray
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

/**
 * Renders an optical planar floor reflection beneath a floating hero card, crest, or primary panel:
 * crisp horizon catchlight + soft trapezoidal mirrored sheen fading smoothly into the surface below.
 */
@Composable
fun PlanarMirrorReflection(
    reflectionColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    intensity: Float = 0.24f
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val h = size.height
        val inset = w * 0.06f
        val flare = w * 0.02f

        val trapPath = Path().apply {
            moveTo(inset, 0f)
            lineTo(w - inset, 0f)
            lineTo((w - inset + flare).coerceAtMost(w), h)
            lineTo((inset - flare).coerceAtLeast(0f), h)
            close()
        }

        drawPath(
            path = trapPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    reflectionColor.copy(alpha = intensity),
                    reflectionColor.copy(alpha = intensity * 0.35f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = h
            )
        )

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    reflectionColor.copy(alpha = (intensity * 1.9f).coerceAtMost(0.65f)),
                    Color.Transparent
                )
            ),
            start = Offset(inset * 0.7f, 0.5.dp.toPx()),
            end = Offset(w - inset * 0.7f, 0.5.dp.toPx()),
            strokeWidth = 1.2.dp.toPx()
        )
    }
}

/**
 * Tactile, focus-animated search capsule with multi-stop gradient backing and planar glass sheen.
 */
@Composable
fun TactileSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    inputTag: String? = null,
    darkStage: Boolean = false,
    quickSuggestions: List<String> = emptyList(),
    onSuggestionClick: ((String) -> Unit)? = null,
    leadingIcon: ImageVector = Icons.Default.Search
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused && darkStage -> BrassGold
            isFocused && !darkStage -> RoastedWalnut
            darkStage -> EspressoBorder
            else -> HazelnutBorder
        },
        animationSpec = tween(220),
        label = "search_border_color"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 1.7.dp else 1.dp,
        animationSpec = tween(200),
        label = "search_border_width"
    )

    val containerBrush = when {
        darkStage && isFocused -> Brush.linearGradient(
            colors = listOf(WalnutNight, RoastedBark, EspressoObsidian)
        )
        darkStage -> Brush.linearGradient(
            colors = listOf(WalnutNight.copy(alpha = 0.88f), EspressoObsidian.copy(alpha = 0.88f))
        )
        isFocused -> Brush.linearGradient(
            colors = listOf(PureSurface, PorcelainCanvas, ToastedCreamTint.copy(alpha = 0.55f))
        )
        else -> CampusGradients.cardSilkLight
    }

    val textColor = if (darkStage) IvoryCream else InkBlack
    val hintColor = if (darkStage) SandstoneMuted.copy(alpha = 0.78f) else MutedGray
    val iconColor = if (darkStage) BrassGold else RoastedWalnut

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .warmShadow(if (isFocused) 9.dp else 4.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(containerBrush)
                .planarGlassSheen(
                    highlightColor = if (darkStage) BrassGoldSoft else PureWhite,
                    intensity = if (darkStage) 0.12f else 0.35f
                )
                .border(borderWidth, borderColor, RoundedCornerShape(24.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (darkStage) {
                                Brush.linearGradient(listOf(WalnutNight, EspressoObsidian))
                            } else {
                                CampusGradients.toastedCreamSilk
                            }
                        )
                        .border(
                            0.8.dp,
                            if (darkStage) BrassGold.copy(alpha = 0.35f) else HazelnutBorder,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = hintColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = BodyFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = textColor
                        ),
                        cursorBrush = SolidColor(iconColor),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                            .then(if (inputTag != null) Modifier.testTag(inputTag) else Modifier)
                    )
                }

                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(150))
                ) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (darkStage) EspressoObsidian else TonalMist
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = if (darkStage) BrassGoldSoft else SlateGray,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        if (quickSuggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickSuggestions.forEach { chip ->
                    val isSelected = query.equals(chip, ignoreCase = true)
                    val chipBrush = when {
                        isSelected && darkStage -> CampusGradients.brassMetallic
                        darkStage -> Brush.linearGradient(
                            listOf(WalnutNight.copy(alpha = 0.78f), EspressoObsidian.copy(alpha = 0.85f))
                        )
                        isSelected -> CampusGradients.walnutNightStage
                        else -> CampusGradients.toastedCreamSilk
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(50))
                            .background(chipBrush)
                            .planarGlassSheen(
                                highlightColor = PureWhite,
                                intensity = if (isSelected) 0.22f else 0.14f
                            )
                            .border(
                                1.dp,
                                when {
                                    isSelected && darkStage -> BrassGold
                                    darkStage -> EspressoBorder
                                    isSelected -> RoastedWalnut
                                    else -> HazelnutBorder
                                },
                                RoundedCornerShape(50)
                            )
                            .clickable {
                                val next = if (isSelected) "" else chip
                                if (onSuggestionClick != null) {
                                    onSuggestionClick(next)
                                } else {
                                    onQueryChange(next)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chip,
                            fontFamily = MonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isSelected && darkStage -> EspressoObsidian
                                darkStage -> BrassGoldSoft
                                isSelected -> BrassGoldSoft
                                else -> RoastedWalnut
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Editorial, tactile form input field with eyebrow caption, optional leading icon,
 * helper/validation hint, and optional 1-tap preset suggestion chips.
 */
@Composable
fun TactileFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    helperText: String? = null,
    isError: Boolean = false,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    quickPresets: List<String> = emptyList(),
    testTag: String? = null
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> CampusCrimson
            isFocused -> RoastedWalnut
            else -> HazelnutBorder
        },
        animationSpec = tween(180),
        label = "form_border_color"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused || isError) 1.6.dp else 1.dp,
        animationSpec = tween(180),
        label = "form_border_width"
    )
    val containerBrush = if (isFocused) {
        CampusGradients.cardSilkLight
    } else {
        Brush.linearGradient(listOf(PureSurface, PorcelainCanvas, TonalMist.copy(alpha = 0.65f)))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isError) CampusCrimson else if (isFocused) RoastedWalnut else SlateGray
            )
            if (helperText != null) {
                Text(
                    text = helperText,
                    fontFamily = BodyFontFamily,
                    fontSize = 10.5.sp,
                    color = if (isError) CampusCrimson else MutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .warmShadow(if (isFocused) 6.dp else 2.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(containerBrush)
                .planarGlassSheen(highlightColor = PureWhite, intensity = 0.30f)
                .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (singleLine) 48.dp else 76.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                if (leadingIcon != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CampusGradients.toastedCreamSilk)
                            .border(0.8.dp, HazelnutBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = RoastedWalnut,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = MutedGray,
                            maxLines = if (singleLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        maxLines = maxLines,
                        textStyle = TextStyle(
                            fontFamily = BodyFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkBlack,
                            lineHeight = 19.sp
                        ),
                        cursorBrush = SolidColor(RoastedWalnut),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = keyboardType,
                            imeAction = imeAction
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                    )
                }

                if (value.isNotEmpty() && singleLine) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(TonalMist)
                            .clickable { onValueChange("") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear $label",
                            tint = SlateGray,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        if (quickPresets.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPresets.forEach { preset ->
                    val active = value == preset
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (active) CampusGradients.walnutNightStage
                                else CampusGradients.toastedCreamSilk
                            )
                            .planarGlassSheen(
                                highlightColor = PureWhite,
                                intensity = if (active) 0.16f else 0.22f
                            )
                            .border(
                                1.dp,
                                if (active) EspressoObsidian else HazelnutBorder,
                                RoundedCornerShape(50)
                            )
                            .clickable { onValueChange(preset) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset,
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) BrassGold else RoastedWalnut,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders Gemini replies cleanly without ugly raw **markdown** asterisks or backticks.
 * Converts headings, bullet items, **bold**, *italic*, and `code` into polished typography.
 */
@Composable
fun RichCampusReplyText(
    rawText: String,
    textColor: Color = InkBlack,
    accentColor: Color = RoastedWalnut,
    modifier: Modifier = Modifier
) {
    val lines = remember(rawText) { rawText.replace("\r\n", "\n").split("\n") }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                return@forEach
            }

            when {
                trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ") -> {
                    val headingText = trimmed.trimStart('#').trim()
                    Text(
                        text = parseInlineMarkdown(headingText, accentColor),
                        fontFamily = DisplayFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }

                trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                    val itemBody = trimmed.drop(2).trim()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = parseInlineMarkdown(itemBody, accentColor),
                            fontFamily = BodyFontFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                else -> {
                    val numMatch = Regex("""^(\d{1,2})\.\s+(.*)$""").find(trimmed)
                    if (numMatch != null) {
                        val num = numMatch.groupValues[1]
                        val body = numMatch.groupValues[2]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                color = ToastedCreamTint,
                                shape = CircleShape,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = num,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = parseInlineMarkdown(body, accentColor),
                                fontFamily = BodyFontFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Text(
                            text = parseInlineMarkdown(trimmed, accentColor),
                            fontFamily = BodyFontFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

private fun parseInlineMarkdown(text: String, accentColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        val n = text.length
        while (i < n) {
            when {
                i + 1 < n && text[i] == '*' && text[i + 1] == '*' -> {
                    val end = text.indexOf("**", startIndex = i + 2)
                    if (end != -1) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = InkBlack))
                        append(text.substring(i + 2, end))
                        pop()
                        i = end + 2
                    } else {
                        append(text[i])
                        i++
                    }
                }

                text[i] == '`' -> {
                    val end = text.indexOf('`', startIndex = i + 1)
                    if (end != -1) {
                        pushStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor,
                                background = ToastedCreamTint
                            )
                        )
                        append(" ${text.substring(i + 1, end)} ")
                        pop()
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }

                text[i] == '*' -> {
                    val end = text.indexOf('*', startIndex = i + 1)
                    if (end != -1 && end > i + 1 && text[i + 1] != ' ') {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                        append(text.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }

                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
}
