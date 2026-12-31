package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val PixelLightColorScheme = lightColorScheme(
    primary = PixelBlue,
    onPrimary = PureWhite,
    primaryContainer = PixelBlueContainer,
    onPrimaryContainer = OnPixelBlueContainer,
    secondary = CampusEmerald,
    onSecondary = PureWhite,
    secondaryContainer = CampusEmeraldTint,
    onSecondaryContainer = CampusEmeraldDark,
    tertiary = WarmHazelnut,
    onTertiary = PureWhite,
    tertiaryContainer = ToastedCreamTint,
    onTertiaryContainer = RoastedWalnut,
    background = PorcelainCanvas,
    onBackground = InkBlack,
    surface = PureSurface,
    onSurface = InkBlack,
    surfaceVariant = TonalMist,
    onSurfaceVariant = SlateGray,
    outline = MistOutline,
    outlineVariant = SoftOutline,
    error = CampusCrimson,
    onError = PureWhite,
    errorContainer = CampusCrimsonTint,
    onErrorContainer = CampusCrimson
)

val PixelShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object CampusGradients {
    val silkCanvas: Brush
        get() = Brush.verticalGradient(
            colors = listOf(PorcelainCanvas, SilkWarmMid, SilkWarmBottom)
        )

    val cardSilkLight: Brush
        get() = Brush.linearGradient(
            colors = listOf(PureSurface, PorcelainCanvas, ToastedCreamTint.copy(alpha = 0.72f))
        )

    val espressoHero: Brush
        get() = Brush.linearGradient(
            colors = listOf(EspressoDeep, EspressoObsidian, RoastedBark, WalnutNight)
        )

    val walnutNightStage: Brush
        get() = Brush.linearGradient(
            colors = listOf(WalnutNight, RoastedBark, EspressoObsidian)
        )

    val brassMetallic: Brush
        get() = Brush.linearGradient(
            colors = listOf(BrassGoldSoft, BrassGold, BrassDeep)
        )

    val emeraldLuminous: Brush
        get() = Brush.linearGradient(
            colors = listOf(LuminousEmerald, CampusEmerald, CampusEmeraldDark)
        )

    val emeraldSilkCard: Brush
        get() = Brush.linearGradient(
            colors = listOf(PureSurface, CampusEmeraldTint, EmeraldSilkEnd)
        )

    val cobaltSapphire: Brush
        get() = Brush.linearGradient(
            colors = listOf(MidnightCobaltTop, MidnightCobaltBottom, MidnightCobaltGlow.copy(alpha = 0.85f))
        )

    val cobaltSilkCard: Brush
        get() = Brush.linearGradient(
            colors = listOf(PureSurface, PixelBlueTint, CobaltSilkEnd)
        )

    val crimsonSilkCard: Brush
        get() = Brush.linearGradient(
            colors = listOf(PureSurface, CampusCrimsonTint, CrimsonSilkEnd)
        )

    val toastedCreamSilk: Brush
        get() = Brush.linearGradient(
            colors = listOf(PureSurface, ToastedCreamTint, WalnutSilkEnd)
        )

    val cobaltAction: Brush
        get() = Brush.linearGradient(
            colors = listOf(PixelBlueBright, PixelBlue, MidnightCobaltBottom)
        )
}

/**
 * Draws a planar glass reflection sheen across a surface:
 * 1) A crisp specular catchlight hairline along the top plane,
 * 2) A subtle angled planar mirror light band across the upper half,
 * 3) A soft horizon glow along the bottom edge.
 */
fun Modifier.planarGlassSheen(
    highlightColor: Color = PureWhite,
    intensity: Float = 0.16f,
    sweepProgress: Float? = null
): Modifier = drawWithCache {
    val w = size.width
    val h = size.height
    val topLipBrush = Brush.horizontalGradient(
        colors = listOf(
            Color.Transparent,
            highlightColor.copy(alpha = (intensity * 2.1f).coerceAtMost(0.55f)),
            Color.Transparent
        )
    )
    val diagonalGlassBrush = Brush.linearGradient(
        colors = listOf(
            highlightColor.copy(alpha = intensity * 0.9f),
            highlightColor.copy(alpha = intensity * 0.28f),
            Color.Transparent
        ),
        start = Offset(0f, 0f),
        end = Offset(w * 0.85f, h * 0.65f)
    )
    val glassPath = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(w, h * 0.26f)
        lineTo(0f, h * 0.56f)
        close()
    }
    onDrawWithContent {
        drawContent()
        drawPath(path = glassPath, brush = diagonalGlassBrush)
        if (sweepProgress != null) {
            val bandW = w * 0.34f
            val left = -bandW + (w + bandW * 2f) * sweepProgress
            val sweepPath = Path().apply {
                moveTo(left, 0f)
                lineTo(left + bandW, 0f)
                lineTo(left + bandW - h * 0.45f, h)
                lineTo(left - h * 0.45f, h)
                close()
            }
            drawPath(
                path = sweepPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        highlightColor.copy(alpha = (intensity * 0.95f).coerceAtMost(0.32f)),
                        Color.Transparent
                    ),
                    start = Offset(left, 0f),
                    end = Offset(left + bandW, h * 0.4f)
                )
            )
        }
        drawRect(
            brush = topLipBrush,
            topLeft = Offset(0f, 0f),
            size = androidx.compose.ui.geometry.Size(w, 1.5.dp.toPx())
        )
    }
}

fun Modifier.warmShadow(
    elevation: Dp = 5.dp,
    shape: Shape = RoundedCornerShape(24.dp)
): Modifier = shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = RoastedWalnut.copy(alpha = 0.28f),
    spotColor = RoastedWalnut.copy(alpha = 0.34f)
)

@Composable
fun nuttyButtonElevation(): ButtonElevation = ButtonDefaults.buttonElevation(
    defaultElevation = 5.dp,
    pressedElevation = 2.dp,
    focusedElevation = 6.dp,
    hoveredElevation = 8.dp,
    disabledElevation = 0.dp
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PixelLightColorScheme,
        typography = Typography,
        shapes = PixelShapes,
        content = content
    )
}

