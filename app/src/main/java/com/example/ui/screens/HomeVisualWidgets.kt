package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CampusPin
import com.example.data.model.PinCategory
import com.example.ui.components.PlanarMirrorReflection
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusCrimson
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusGradients
import com.example.ui.theme.CobaltBeacon
import com.example.ui.theme.CobaltSilkEnd
import com.example.ui.theme.CrimsonSilkEnd
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldSilkEnd
import com.example.ui.theme.EspressoBorder
import com.example.ui.theme.EspressoObsidian
import com.example.ui.theme.HazelnutBorder
import com.example.ui.theme.InkBlack
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LibraryViolet
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MidnightCobaltBottom
import com.example.ui.theme.MidnightCobaltTop
import com.example.ui.theme.MistOutline
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PixelBlue
import com.example.ui.theme.PixelBlueContainer
import com.example.ui.theme.PixelBlueTint
import com.example.ui.theme.PureSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoastedBark
import com.example.ui.theme.RoastedWalnut
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SkyTeal
import com.example.ui.theme.SlateGray
import com.example.ui.theme.ToastedCreamTint
import com.example.ui.theme.WalnutNight
import com.example.ui.theme.planarGlassSheen
import com.example.ui.theme.warmShadow

@Composable
fun AnimatedCampusRadarCanvas(
    pinCount: Int,
    hasLiveGps: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_hero")
    val routeProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "route_sweep"
    )
    val radarWave by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_wave"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "radar_scale"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = RoastedBark,
        border = BorderStroke(1.dp, EspressoBorder),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(LuminousEmerald)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LIVE TOPOLOGY RADAR",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = BrassGoldSoft
                    )
                }
                Surface(
                    color = WalnutNight,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EspressoBorder)
                ) {
                    Text(
                        text = if (hasLiveGps) "GPS LOCKED" else "27.51°N • 68.74°E",
                        fontFamily = MonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrassGold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(EspressoObsidian)
                    .border(1.dp, EspressoBorder, RoundedCornerShape(18.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Warm architectural blueprint grid
                    val step = 26.dp.toPx()
                    var gx = step
                    while (gx < w) {
                        drawLine(BrassGold.copy(alpha = 0.08f), Offset(gx, 0f), Offset(gx, h), 1f)
                        gx += step
                    }
                    var gy = step
                    while (gy < h) {
                        drawLine(BrassGold.copy(alpha = 0.08f), Offset(0f, gy), Offset(w, gy), 1f)
                        gy += step
                    }

                    // Concentric radar sonar rings from center
                    val center = Offset(w * 0.50f, h * 0.50f)
                    drawCircle(
                        color = BrassGold.copy(alpha = 0.10f),
                        radius = w * 0.24f,
                        center = center,
                        style = Stroke(width = 1.2f)
                    )
                    drawCircle(
                        color = BrassGold.copy(alpha = 0.07f),
                        radius = w * 0.40f,
                        center = center,
                        style = Stroke(width = 1.2f)
                    )
                    drawCircle(
                        color = LuminousEmerald.copy(alpha = (1f - radarWave) * 0.28f),
                        radius = (w * 0.42f) * radarWave,
                        center = center,
                        style = Stroke(width = 2.2f)
                    )

                    // Old Complex (Crimson glass block)
                    drawRoundRect(
                        color = CampusCrimson.copy(alpha = 0.22f),
                        topLeft = Offset(w * 0.07f, h * 0.14f),
                        size = Size(w * 0.30f, h * 0.30f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(
                        color = CampusCrimson.copy(alpha = 0.72f),
                        topLeft = Offset(w * 0.07f, h * 0.14f),
                        size = Size(w * 0.30f, h * 0.30f),
                        cornerRadius = CornerRadius(14f, 14f),
                        style = Stroke(width = 2f)
                    )

                    // New Complex (Emerald glass block)
                    drawRoundRect(
                        color = LuminousEmerald.copy(alpha = 0.16f),
                        topLeft = Offset(w * 0.60f, h * 0.54f),
                        size = Size(w * 0.33f, h * 0.32f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(
                        color = LuminousEmerald.copy(alpha = 0.68f),
                        topLeft = Offset(w * 0.60f, h * 0.54f),
                        size = Size(w * 0.33f, h * 0.32f),
                        cornerRadius = CornerRadius(14f, 14f),
                        style = Stroke(width = 2f)
                    )

                    // Dividing Road Spine
                    drawLine(
                        color = EspressoBorder,
                        start = Offset(w * 0.09f, h * 0.85f),
                        end = Offset(w * 0.89f, h * 0.15f),
                        strokeWidth = 14f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = BrassGold.copy(alpha = 0.45f),
                        start = Offset(w * 0.09f, h * 0.85f),
                        end = Offset(w * 0.89f, h * 0.15f),
                        strokeWidth = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f)),
                        cap = StrokeCap.Round
                    )

                    // Shortest Path Route + Animated Traveling Beacon
                    val routePath = Path().apply {
                        moveTo(w * 0.16f, h * 0.79f)
                        lineTo(w * 0.49f, h * 0.50f)
                        lineTo(w * 0.64f, h * 0.63f)
                        lineTo(w * 0.77f, h * 0.63f)
                    }
                    val measure = PathMeasure()
                    measure.setPath(routePath, false)
                    val totalLen = measure.length
                    val animatedPath = Path()
                    measure.getSegment(0f, totalLen * routeProgress, animatedPath, true)

                    drawPath(
                        path = routePath,
                        color = CobaltBeacon.copy(alpha = 0.24f),
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = animatedPath,
                        color = CobaltBeacon,
                        style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    val headPos = measure.getPosition(totalLen * routeProgress)
                    drawCircle(
                        color = BrassGoldSoft.copy(alpha = 0.35f),
                        radius = 15f,
                        center = headPos
                    )
                    drawCircle(
                        color = PureWhite,
                        radius = 7f,
                        center = headPos
                    )

                    // Main Gate Origin Beacon
                    drawCircle(
                        color = PureWhite,
                        radius = 11f,
                        center = Offset(w * 0.16f, h * 0.79f)
                    )
                    drawCircle(
                        color = LuminousEmerald,
                        radius = 7f,
                        center = Offset(w * 0.16f, h * 0.79f)
                    )

                    // Destination Node
                    drawCircle(
                        color = CobaltBeacon.copy(alpha = 0.28f),
                        radius = 16f,
                        center = Offset(w * 0.77f, h * 0.63f)
                    )
                    drawCircle(
                        color = PureWhite,
                        radius = 11f,
                        center = Offset(w * 0.77f, h * 0.63f)
                    )
                    drawCircle(
                        color = CobaltBeacon,
                        radius = 7f,
                        center = Offset(w * 0.77f, h * 0.63f)
                    )
                }

                Text(
                    text = "OLD COMPLEX",
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrassGoldSoft,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 30.dp, top = 28.dp)
                )
                Text(
                    text = "NEW COMPLEX",
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuminousEmerald,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 28.dp, bottom = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EspressoMetricPill(value = "$pinCount", label = "Campus Pins", valueColor = BrassGoldSoft, modifier = Modifier.weight(1f))
                EspressoMetricPill(value = "5", label = "Departments", valueColor = CobaltBeacon, modifier = Modifier.weight(1f))
                EspressoMetricPill(value = "7", label = "Bus Routes", valueColor = LuminousEmerald, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EspressoMetricPill(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WalnutNight.copy(alpha = 0.75f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, EspressoBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor
            )
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontSize = 10.sp,
                color = SandstoneMuted
            )
        }
    }
}

@Composable
fun QuickCampusJumpRow(
    pins: List<CampusPin>,
    onPinSelected: (CampusPin) -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredOrder = remember {
        listOf(
            "gate_main",
            "central_library",
            "new_1_smart_class",
            "campus_transport",
            "campus_cafeteria",
            "electronics_lab",
            "new_building_mosque",
            "campus_atm"
        )
    }
    val featuredPins = remember(pins) {
        featuredOrder.mapNotNull { id -> pins.find { it.id == id } }.ifEmpty { pins.take(8) }
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(featuredPins, key = { it.id }) { pin ->
            val dotColor = when (pin.category) {
                PinCategory.ADMIN -> CampusCrimson
                PinCategory.STUDENT_SERVICE -> PixelBlue
                PinCategory.LAB -> CampusEmerald
                PinCategory.LIBRARY -> LibraryViolet
                PinCategory.AMENITY -> SkyTeal
                PinCategory.TRANSPORT_GATE -> CampusEmerald
                PinCategory.ACADEMIC -> RoastedWalnut
            }
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.95f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "chip_scale"
            )
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .warmShadow(5.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(CampusGradients.cardSilkLight)
                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.34f)
                    .border(1.dp, HazelnutBorder, RoundedCornerShape(50))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onPinSelected(pin) }
                    )
                    .testTag("quick_jump_${pin.id}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pin.mapLabel.ifBlank { pin.name },
                        fontFamily = DisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SpotlightMapBentoCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "spotlight_scale"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .warmShadow(11.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(CampusGradients.cobaltSapphire)
                .planarGlassSheen(highlightColor = CobaltBeacon, intensity = 0.18f)
                .border(1.dp, CobaltBeacon.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag("pillar_campus_map")
                .padding(20.dp)
        ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CobaltBeacon.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CobaltBeacon.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = CobaltBeacon,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "01 • LIVE GPS NAVIGATION",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PixelBlueContainer
                        )
                    }
                }
                Surface(
                    color = PixelBlue,
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Interactive Campus Atlas",
                fontFamily = DisplayFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Turn-by-turn shortest walking paths, Spiderfy lab clusters, and smart Main Gate fallback whenever you're off campus.",
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = PixelBlueContainer.copy(alpha = 0.88f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.linearGradient(listOf(PureWhite, PixelBlueTint)))
                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.32f),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NearMe,
                        contentDescription = null,
                        tint = PixelBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Open Campus Map",
                        fontFamily = DisplayFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MidnightCobaltTop
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = PixelBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        }
        PlanarMirrorReflection(
            reflectionColor = PixelBlue,
            height = 12.dp,
            intensity = 0.16f
        )
    }
}

@Composable
fun CompactBentoModuleCard(
    eyebrow: String,
    title: String,
    description: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    ctaLabel: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .warmShadow(5.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(CampusGradients.cardSilkLight)
            .planarGlassSheen(highlightColor = PureWhite, intensity = 0.36f)
            .border(1.dp, HazelnutBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = iconBg,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = eyebrow,
                    fontFamily = MonoFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoastedWalnut
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontFamily = DisplayFontFamily,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = InkBlack,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontFamily = BodyFontFamily,
                fontSize = 11.5.sp,
                lineHeight = 16.5.sp,
                color = SlateGray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = ToastedCreamTint,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HazelnutBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ctaLabel,
                        fontFamily = DisplayFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoastedWalnut
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = RoastedWalnut,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ArchitecturalZoneCard(
    indexNumber: String,
    badge: String,
    title: String,
    summary: String,
    containerColor: Color,
    borderColor: Color,
    badgeBg: Color,
    badgeTint: Color,
    actionLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    val gradientBrush = when (indexNumber) {
        "01" -> Brush.linearGradient(listOf(PureSurface, containerColor, CrimsonSilkEnd))
        "02" -> Brush.linearGradient(listOf(PureSurface, containerColor, CobaltSilkEnd))
        else -> Brush.linearGradient(listOf(PureSurface, containerColor, EmeraldSilkEnd))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .warmShadow(4.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(gradientBrush)
            .planarGlassSheen(highlightColor = PureWhite, intensity = 0.34f)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = badge,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTint,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = indexNumber,
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeTint.copy(alpha = 0.65f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontFamily = DisplayFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InkBlack
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = summary,
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.5.sp,
                color = SlateGray
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .warmShadow(elevation = 2.dp, shape = RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(CampusGradients.cardSilkLight)
                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.25f)
                    .border(1.dp, HazelnutBorder, RoundedCornerShape(50))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = RoastedWalnut,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = actionLabel,
                        fontFamily = DisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = RoastedWalnut,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EspressoTeamTerminatorCard() {
    val developers = listOf(
        "Syed Sufiyan Ali" to "SS",
        "Atif Ubed Soomro" to "AU",
        "Bilal Abbasi" to "BA",
        "Arham Qureshi" to "AQ"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .warmShadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(CampusGradients.espressoHero)
                .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.14f)
                .border(1.dp, EspressoBorder, RoundedCornerShape(28.dp))
                .testTag("team_terminator_credits_card")
                .padding(20.dp)
        ) {
        Column {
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
                        contentDescription = "BBSUTSD Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(2.dp, BrassGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CRAFTED BY",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrassGold
                            )
                        }
                        Text(
                            text = "Team Terminator",
                            fontFamily = DisplayFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IvoryCream
                        )
                    }
                }

                Surface(
                    color = WalnutNight,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "4 Devs",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrassGoldSoft
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = EspressoBorder)
            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                developers.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { (name, initials) ->
                            Surface(
                                color = WalnutNight.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, EspressoBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(CampusGradients.brassMetallic),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            fontFamily = DisplayFontFamily,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EspressoObsidian
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(9.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            fontFamily = DisplayFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = IvoryCream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Team Terminator",
                                            fontFamily = MonoFontFamily,
                                            fontSize = 9.5.sp,
                                            color = BrassGold.copy(alpha = 0.85f)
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
        PlanarMirrorReflection(
            reflectionColor = RoastedWalnut,
            height = 12.dp,
            intensity = 0.14f
        )
    }
}
