package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.components.PlanarMirrorReflection
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassDeep
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusEmeraldDark
import com.example.ui.theme.CampusGradients
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EspressoBorder
import com.example.ui.theme.EspressoObsidian
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoastedBark
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.WalnutNight
import com.example.ui.theme.planarGlassSheen
import com.example.ui.theme.warmShadow
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    termLabel: String,
    pinCount: Int,
    classCount: Int,
    busCount: Int,
    onSelectRole: (UserRole) -> Unit,
    modifier: Modifier = Modifier,
    campusHours: String = "08:00 AM - 05:00 PM"
) {
    var headerVisible by remember { mutableStateOf(false) }
    var cardsVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        headerVisible = true
        delay(90)
        cardsVisible = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "login_astrolabe")
    val dialRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dial_rot"
    )
    val beaconAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beacon_pulse"
    )
    val glassSweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "login_glass_sweep"
    )

    val dayLabel = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "MON"
            Calendar.TUESDAY -> "TUE"
            Calendar.WEDNESDAY -> "WED"
            Calendar.THURSDAY -> "THU"
            Calendar.FRIDAY -> "FRI"
            Calendar.SATURDAY -> "SAT"
            else -> "SUN"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EspressoObsidian, RoastedBark, Color(0xFF19120D))
                )
            )
            .testTag("role_login_screen")
    ) {
        // Architectural Ambient Stage Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrassGold.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LuminousEmerald.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.84f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.84f),
                radius = size.width * 0.65f
            )
            val step = 56.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = BrassGold.copy(alpha = 0.04f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = BrassGold.copy(alpha = 0.04f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = headerVisible,
                    enter = fadeIn(tween(420)) + slideInVertically(
                        tween(420, easing = FastOutSlowInEasing)
                    ) { -it / 6 }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Animated Rotating Brass Astrolabe Compass Dial around University Crest
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(122.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val rOuter = size.minDimension * 0.47f
                                val rInner = size.minDimension * 0.41f
                                rotate(degrees = dialRotation) {
                                    drawCircle(
                                        color = BrassGold.copy(alpha = 0.36f),
                                        radius = rOuter,
                                        style = Stroke(
                                            width = 1.4.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f))
                                        )
                                    )
                                    for (i in 0 until 24) {
                                        val angle = (i * 15f) * PI.toFloat() / 180f
                                        val tickInner = if (i % 6 == 0) rInner - 4.dp.toPx() else rInner
                                        val start = Offset(
                                            center.x + cos(angle) * tickInner,
                                            center.y + sin(angle) * tickInner
                                        )
                                        val end = Offset(
                                            center.x + cos(angle) * rOuter,
                                            center.y + sin(angle) * rOuter
                                        )
                                        drawLine(
                                            color = if (i % 6 == 0) BrassGold else BrassGold.copy(alpha = 0.35f),
                                            start = start,
                                            end = end,
                                            strokeWidth = if (i % 6 == 0) 2.dp.toPx() else 1.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(CircleShape)
                                    .background(CampusGradients.walnutNightStage)
                                    .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.24f)
                                    .border(2.dp, CampusGradients.brassMetallic, CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.bbsutsd_signature_logo_1795881011709),
                                    contentDescription = "BBSUTSD University Emblem",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }

                        // Planar Mirror Floor Reflection beneath Crest Medallion
                        PlanarMirrorReflection(
                            reflectionColor = BrassGold,
                            height = 14.dp,
                            intensity = 0.28f,
                            modifier = Modifier.width(124.dp)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Live Campus Pulse Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CampusGradients.walnutNightStage)
                                .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.14f)
                                .border(1.dp, EspressoBorder, RoundedCornerShape(50))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(LuminousEmerald.copy(alpha = beaconAlpha))
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = "$dayLabel • ${termLabel.uppercase()}",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrassGoldSoft,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = IvoryCream)) {
                                    append("BBS-UTECH ")
                                }
                                withStyle(SpanStyle(color = BrassGold)) {
                                    append("Campus Portal")
                                }
                            },
                            fontFamily = DisplayFontFamily,
                            fontSize = 28.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Khairpur Mirs • Choose your workspace below to continue.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = SandstoneMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                AnimatedVisibility(
                    visible = cardsVisible,
                    enter = fadeIn(tween(420)) + slideInVertically(
                        tween(420, easing = FastOutSlowInEasing)
                    ) { it / 8 }
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ImmersiveRoleCard(
                            title = "Student",
                            subtitle = "Explore live campus GPS, interactive 3D buildings, class timetables, bus routes & Gemini university assistant.",
                            badge = "CAMPUS COMPANION",
                            icon = Icons.Default.School,
                            accentColor = BrassGold,
                            containerGradient = listOf(WalnutNight, RoastedBark, Color(0xFF1F1610)),
                            borderColor = BrassGold.copy(alpha = 0.58f),
                            featurePills = listOf(
                                Icons.Default.Explore to "$pinCount Map Pins",
                                Icons.Default.AutoAwesome to "Gemini AI",
                                Icons.Default.DirectionsBus to "$busCount Buses"
                            ),
                            buttonLabel = "Continue as Student",
                            buttonGradient = listOf(BrassGoldSoft, BrassGold, BrassDeep),
                            buttonContent = EspressoObsidian,
                            sweepProgress = glassSweep,
                            testTag = "login_student_button",
                            onClick = { onSelectRole(UserRole.STUDENT) }
                        )

                        ImmersiveRoleCard(
                            title = "Admin",
                            subtitle = "Edit university settings, broadcast Home screen notices, and add or remove class & bus timetables.",
                            badge = "MANAGEMENT CONSOLE",
                            icon = Icons.Default.AdminPanelSettings,
                            accentColor = LuminousEmerald,
                            containerGradient = listOf(Color(0xFF1D2B22), Color(0xFF231C16), RoastedBark),
                            borderColor = LuminousEmerald.copy(alpha = 0.52f),
                            featurePills = listOf(
                                Icons.Default.CalendarMonth to "$classCount Classes",
                                Icons.Default.DirectionsBus to "$busCount Buses",
                                Icons.Default.Settings to "Settings"
                            ),
                            buttonLabel = "Open Admin Portal",
                            buttonGradient = listOf(LuminousEmerald, CampusEmerald, CampusEmeraldDark),
                            buttonContent = PureWhite,
                            sweepProgress = (glassSweep + 0.5f) % 1f,
                            testTag = "login_admin_button",
                            onClick = { onSelectRole(UserRole.ADMIN) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CampusGradients.walnutNightStage)
                        .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.10f)
                        .border(1.dp, EspressoBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = campusHours,
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                color = BrassGoldSoft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Team Terminator",
                            fontFamily = MonoFontFamily,
                            fontSize = 9.5.sp,
                            color = SandstoneMuted.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImmersiveRoleCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    containerGradient: List<Color>,
    borderColor: Color,
    featurePills: List<Pair<ImageVector, String>>,
    buttonLabel: String,
    buttonGradient: List<Color>,
    buttonContent: Color,
    sweepProgress: Float,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "role_card_scale"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .warmShadow(12.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(colors = containerGradient))
                .planarGlassSheen(
                    highlightColor = accentColor,
                    intensity = 0.14f,
                    sweepProgress = sweepProgress
                )
                .border(1.2.dp, borderColor, RoundedCornerShape(26.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .testTag(testTag)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(accentColor.copy(alpha = 0.28f), WalnutNight)
                                )
                            )
                            .planarGlassSheen(highlightColor = PureWhite, intensity = 0.22f)
                            .border(1.dp, accentColor.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = badge,
                            fontFamily = MonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = title,
                            fontFamily = DisplayFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IvoryCream
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = subtitle,
                    fontFamily = BodyFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = SandstoneMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    featurePills.forEach { (pillIcon, pillText) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.linearGradient(
                                        listOf(WalnutNight.copy(alpha = 0.85f), EspressoObsidian.copy(alpha = 0.90f))
                                    )
                                )
                                .planarGlassSheen(highlightColor = accentColor, intensity = 0.10f)
                                .border(1.dp, EspressoBorder, RoundedCornerShape(50))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = pillIcon,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = pillText,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IvoryCream
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.linearGradient(colors = buttonGradient))
                        .planarGlassSheen(highlightColor = PureWhite, intensity = 0.28f)
                        .border(1.dp, PureWhite.copy(alpha = 0.24f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buttonLabel,
                            fontFamily = DisplayFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = buttonContent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = buttonContent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        PlanarMirrorReflection(
            reflectionColor = accentColor,
            height = 12.dp,
            intensity = 0.16f
        )
    }
}
