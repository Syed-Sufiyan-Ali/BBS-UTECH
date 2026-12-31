package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.model.AcademicResource
import com.example.data.model.CampusPin
import com.example.ui.MainViewModel
import com.example.ui.components.PlanarMirrorReflection
import com.example.ui.components.TactileSearchBar
import com.example.ui.navigation.AppScreen
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusCrimson
import com.example.ui.theme.CampusCrimsonTint
import com.example.ui.theme.CampusEmeraldBorder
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
import com.example.ui.theme.MistOutline
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PixelBlue
import com.example.ui.theme.PixelBlueContainer
import com.example.ui.theme.PixelBlueTint
import com.example.ui.theme.PorcelainCanvas
import com.example.ui.theme.PureSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoastedBark
import com.example.ui.theme.RoastedWalnut
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.SlateGray
import com.example.ui.theme.WalnutNight
import com.example.ui.theme.nuttyButtonElevation
import com.example.ui.theme.planarGlassSheen
import com.example.ui.theme.warmShadow
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onAskGeminiPrompt: ((String) -> Unit)? = null
) {
    val allPins by viewModel.repository.allPins.collectAsState()
    val busRoutes by viewModel.repository.busPointRoutes.collectAsState()
    val resources by viewModel.repository.resources.collectAsState()
    val appSettings by viewModel.repository.appSettings.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val nextClass by viewModel.nextClassItem.collectAsState()
    val userLocation by viewModel.locationHelper.currentLocation.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<CampusPin>>(emptyList()) }
    var selectedResource by remember { mutableStateOf<AcademicResource?>(null) }
    var heroVisible by remember { mutableStateOf(false) }
    var quickStripVisible by remember { mutableStateOf(false) }
    var sectionsVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        heroVisible = true
        delay(90)
        quickStripVisible = true
        delay(110)
        sectionsVisible = true
    }

    val heroShimmer by rememberInfiniteTransition(label = "home_planar").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "home_sweep"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CampusGradients.silkCanvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // =====================================================================
        // 1. ARCHITECTURAL ROASTED-ESPRESSO HERO STAGE + PLANAR GLASS REFLECTION
        // =====================================================================
        item {
            AnimatedVisibility(
                visible = heroVisible,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420, easing = FastOutSlowInEasing)) { it / 12 }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .warmShadow(14.dp, RoundedCornerShape(30.dp))
                            .clip(RoundedCornerShape(30.dp))
                            .background(CampusGradients.espressoHero)
                            .planarGlassSheen(
                                highlightColor = BrassGoldSoft,
                                intensity = 0.14f,
                                sweepProgress = heroShimmer
                            )
                            .border(1.dp, EspressoBorder, RoundedCornerShape(30.dp))
                    ) {
                    // Ambient Golden-Brass & Emerald Radial Glows
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(BrassGold.copy(alpha = 0.22f), BrassGold.copy(alpha = 0f)),
                                center = Offset(size.width * 0.88f, size.height * 0.08f),
                                radius = size.width * 0.55f
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.08f),
                            radius = size.width * 0.55f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(LuminousEmerald.copy(alpha = 0.14f), LuminousEmerald.copy(alpha = 0f)),
                                center = Offset(size.width * 0.12f, size.height * 0.92f),
                                radius = size.width * 0.45f
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.92f),
                            radius = size.width * 0.45f
                        )
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        // Top Emblem & Smart Campus Chip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.bbsutsd_signature_logo_1795881011709),
                                contentDescription = "BBSUTSD Signature Emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, BrassGold, CircleShape)
                            )
                            Surface(
                                color = WalnutNight.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, EspressoBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { viewModel.navigateToScreen(AppScreen.ASK_AI) }
                                    .testTag("hero_ask_gemini_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Ask Gemini AI",
                                        tint = BrassGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "BBS-UTECH • Ask Gemini AI",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrassGoldSoft
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                color = WalnutNight.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { viewModel.switchRole() }
                                    .testTag("home_switch_role_chip")
                            ) {
                                Text(
                                    text = if (userRole == com.example.data.model.UserRole.ADMIN) "Admin • Exit" else "Role",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrassGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }

                        if (appSettings.showAnnouncement && appSettings.announcementBanner.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                BrassGold.copy(alpha = 0.22f),
                                                WalnutNight.copy(alpha = 0.85f)
                                            )
                                        )
                                    )
                                    .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.15f)
                                    .border(1.dp, BrassGold.copy(alpha = 0.48f), RoundedCornerShape(16.dp))
                                    .testTag("home_announcement_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(BrassGold.copy(alpha = 0.2f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Campaign,
                                            contentDescription = null,
                                            tint = BrassGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "CAMPUS NOTICE",
                                            fontFamily = MonoFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrassGold
                                        )
                                        Text(
                                            text = appSettings.announcementBanner,
                                            fontFamily = BodyFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IvoryCream
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = IvoryCream)) {
                                    append("Navigate every lab, hall & bus route at ")
                                }
                                withStyle(SpanStyle(color = BrassGold)) {
                                    append("BBS-UTECH")
                                }
                                withStyle(SpanStyle(color = IvoryCream)) {
                                    append(".")
                                }
                            },
                            fontFamily = DisplayFontFamily,
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Khairpur Mirs' unified digital guide — live GPS campus routing, department timetables, and all 7 official city bus & coaster routes in one fluid hub.",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 18.5.sp,
                            color = SandstoneMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Spring-Press Action Buttons
                        val launchInteraction = remember { MutableInteractionSource() }
                        val launchPressed by launchInteraction.collectIsPressedAsState()
                        val launchScale by animateFloatAsState(
                            targetValue = if (launchPressed) 0.96f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "hero_launch_scale"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .height(48.dp)
                                    .graphicsLayer {
                                        scaleX = launchScale
                                        scaleY = launchScale
                                    }
                                    .warmShadow(6.dp, RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .background(CampusGradients.brassMetallic)
                                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.30f)
                                    .border(1.dp, BrassGoldSoft.copy(alpha = 0.7f), RoundedCornerShape(50))
                                    .clickable(
                                        interactionSource = launchInteraction,
                                        indication = null,
                                        onClick = { viewModel.navigateToScreen(AppScreen.OUTDOOR_MAP) }
                                    )
                                    .testTag("hero_launch_map_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.NearMe,
                                        contentDescription = null,
                                        tint = EspressoObsidian,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Campus Map",
                                        fontFamily = DisplayFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EspressoObsidian
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(CampusGradients.walnutNightStage)
                                    .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.14f)
                                    .border(1.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    .clickable { viewModel.openBusTimings() }
                                    .testTag("hero_bus_timetables_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.DirectionsBus,
                                        contentDescription = null,
                                        tint = BrassGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Buses (${busRoutes.size})",
                                        fontFamily = DisplayFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = IvoryCream
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Bespoke Tactile Hero Search Capsule + Quick Filter Pills
                        TactileSearchBar(
                            query = searchQuery,
                            onQueryChange = { q ->
                                searchQuery = q
                                searchResults = if (q.trim().isNotEmpty()) {
                                    viewModel.repository.searchPins(q).take(5)
                                } else {
                                    emptyList()
                                }
                            },
                            placeholder = "Search Library, Labs, HOD, Mosque, Gates...",
                            inputTag = "home_instant_search_input",
                            darkStage = true,
                            quickSuggestions = listOf("Library", "Electronics", "Mosque", "Cafeteria", "HOD", "Gates")
                        )

                        AnimatedVisibility(
                            visible = searchQuery.isNotBlank(),
                            enter = fadeIn() + slideInVertically { -it / 4 },
                            exit = fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (searchResults.isEmpty()) {
                                    Text(
                                        text = "No landmark matching \"$searchQuery\".",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 12.sp,
                                        color = SandstoneMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                } else {
                                    searchResults.forEach { pin ->
                                        Surface(
                                            color = PureSurface,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, HazelnutBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.selectPin(pin) }
                                                .testTag("search_result_${pin.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(color = PixelBlueTint, shape = RoundedCornerShape(50)) {
                                                    Text(
                                                        text = pin.roomNumber,
                                                        fontFamily = MonoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        color = PixelBlue,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = pin.name,
                                                        fontFamily = DisplayFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = InkBlack,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${pin.building.shortName} • ${pin.floor.displayName}",
                                                        fontFamily = BodyFontFamily,
                                                        fontSize = 11.sp,
                                                        color = SlateGray
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { viewModel.locatePinOutdoor(pin) },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.NearMe,
                                                        contentDescription = "Locate on campus map",
                                                        tint = PixelBlue
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Interactive3DCampusCard(
                            pins = allPins,
                            pinCount = allPins.size,
                            hasLiveGps = userLocation != null,
                            onLocatePinById = { pinId -> viewModel.locatePinById(pinId) },
                            onOpenMap = { viewModel.navigateToScreen(AppScreen.OUTDOOR_MAP) },
                            busCount = busRoutes.size
                        )
                    }
                    }
                    PlanarMirrorReflection(
                        reflectionColor = RoastedWalnut,
                        height = 14.dp,
                        intensity = 0.16f
                    )
                }
            }
        }

        // =====================================================================
        // 2. ONE-TAP POPULAR LANDMARK JUMP STRIP
        // =====================================================================
        item {
            AnimatedVisibility(
                visible = quickStripVisible,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 8 }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INSTANT JUMP • POPULAR PINS",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoastedWalnut
                        )
                        Text(
                            text = "Tap to locate",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = SlateGray
                        )
                    }
                    QuickCampusJumpRow(
                        pins = allPins,
                        onPinSelected = { pin -> viewModel.selectPin(pin) }
                    )
                }
            }
        }

        // =====================================================================
        // 3. LIVE NEXT-CLASS PULSE (WHEN SCHEDULE EXISTS)
        // =====================================================================
        nextClass?.let { next ->
            item {
                AnimatedVisibility(
                    visible = quickStripVisible,
                    enter = fadeIn(tween(460, delayMillis = 60))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .warmShadow(5.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .background(CampusGradients.emeraldSilkCard)
                            .planarGlassSheen(highlightColor = PureWhite, intensity = 0.36f)
                            .border(1.dp, CampusEmeraldBorder, RoundedCornerShape(22.dp))
                            .clickable {
                                if (next.locationPinId.isNotBlank()) {
                                    viewModel.locatePinById(next.locationPinId)
                                } else {
                                    viewModel.navigateToScreen(AppScreen.SCHEDULE)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = PureSurface,
                                    shape = CircleShape,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = CampusEmeraldDark,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "UP NEXT • ${next.timeSlot}",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CampusEmeraldDark
                                    )
                                    Text(
                                        text = "${next.subjectTitle} (${next.roomLabel})",
                                        fontFamily = DisplayFontFamily,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(CampusGradients.emeraldLuminous)
                                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.25f)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Locate Class",
                                    tint = PureWhite,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 4. ASYMMETRIC BENTO PORTAL MODULES
        // =====================================================================
        item {
            AnimatedVisibility(
                visible = sectionsVisible,
                enter = fadeIn(tween(480)) + slideInVertically(tween(480)) { it / 10 }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            tint = RoastedWalnut,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PORTAL BENTO • 3 CORE MODULES",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoastedWalnut
                        )
                    }

                    SpotlightMapBentoCard(
                        onClick = { viewModel.navigateToScreen(AppScreen.OUTDOOR_MAP) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactBentoModuleCard(
                            eyebrow = "02 • CLASSES",
                            title = "Timetable",
                            description = "Department lectures, labs & 1-tap GPS pinpointing.",
                            icon = Icons.Default.CalendarMonth,
                            iconBg = CampusEmeraldTint,
                            iconTint = CampusEmeraldDark,
                            ctaLabel = "Schedule",
                            testTag = "pillar_timetable",
                            onClick = { viewModel.navigateToScreen(AppScreen.SCHEDULE) },
                            modifier = Modifier.weight(1f)
                        )

                        CompactBentoModuleCard(
                            eyebrow = "03 • TRANSIT",
                            title = "Buses (${busRoutes.size})",
                            description = "Bus 01–05, Hino & Coaster stops & contacts.",
                            icon = Icons.Default.DirectionsBus,
                            iconBg = CampusCrimsonTint,
                            iconTint = CampusCrimson,
                            ctaLabel = "Routes",
                            testTag = "pillar_buses_hub",
                            onClick = { viewModel.openBusTimings() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // =====================================================================
        // 5. ARCHITECTURAL CAMPUS ZONES (3 ZONES)
        // =====================================================================
        item {
            AnimatedVisibility(
                visible = sectionsVisible,
                enter = fadeIn(tween(520, delayMillis = 100))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = CampusEmeraldDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "UNIVERSITY GROUNDS • CAMPUS STRUCTURE",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CampusEmeraldDark
                        )
                    }

                    ArchitecturalZoneCard(
                        indexNumber = "01",
                        badge = "West of Dividing Road",
                        title = "Old Academic & Admin Complex",
                        summary = "Vice Chancellor Secretariat, Registrar, Examinations Branch, Finance, Admissions, and Engineering Technology workshops.",
                        containerColor = CampusCrimsonTint.copy(alpha = 0.55f),
                        borderColor = CampusCrimson.copy(alpha = 0.35f),
                        badgeBg = CampusCrimsonTint,
                        badgeTint = CampusCrimson,
                        actionLabel = "Locate on Map",
                        testTag = "shortcut_old_building"
                    ) {
                        viewModel.locatePinById("gate_main")
                    }

                    ArchitecturalZoneCard(
                        indexNumber = "02",
                        badge = "Central Spine • Main Gates",
                        title = "Campus Dividing Road",
                        summary = "Main road connecting Main Gates, Campus Masjid, University Canteen, Hostels, and the Points Stop terminal.",
                        containerColor = PixelBlueTint.copy(alpha = 0.55f),
                        borderColor = PixelBlueContainer,
                        badgeBg = PixelBlueTint,
                        badgeTint = PixelBlue,
                        actionLabel = "Trace Route on Map",
                        testTag = "shortcut_campus_gps"
                    ) {
                        viewModel.navigateToScreen(AppScreen.OUTDOOR_MAP)
                    }

                    ArchitecturalZoneCard(
                        indexNumber = "03",
                        badge = "East of Dividing Road",
                        title = "New Academic & Skill Complex",
                        summary = "Computer Science & AI labs, Skill Development Directorate, Central Digital Library, Medical Unit, and Auditorium.",
                        containerColor = CampusEmeraldTint.copy(alpha = 0.65f),
                        borderColor = CampusEmeraldBorder,
                        badgeBg = CampusEmeraldTint,
                        badgeTint = CampusEmeraldDark,
                        actionLabel = "Locate on Map",
                        testTag = "shortcut_new_building"
                    ) {
                        viewModel.locatePinById("new_1_smart_class")
                    }
                }
            }
        }

        // =====================================================================
        // 6. UNIVERSITY HANDBOOK & STUDENT SERVICES DECK
        // =====================================================================
        item {
            AnimatedVisibility(
                visible = sectionsVisible,
                enter = fadeIn(tween(540, delayMillis = 120))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = RoastedWalnut,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HANDBOOK & STUDENT SERVICES",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoastedWalnut
                            )
                        }
                        Text(
                            text = "Tap to read",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = SlateGray
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 1.dp)
                    ) {
                        items(resources, key = { it.id }) { res ->
                            Box(
                                modifier = Modifier
                                    .width(245.dp)
                                    .warmShadow(5.dp, RoundedCornerShape(22.dp))
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(CampusGradients.cardSilkLight)
                                    .planarGlassSheen(highlightColor = PureWhite, intensity = 0.36f)
                                    .border(1.dp, HazelnutBorder, RoundedCornerShape(22.dp))
                                    .clickable { selectedResource = res }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(CampusGradients.toastedCreamSilk)
                                            .border(1.dp, HazelnutBorder, RoundedCornerShape(50))
                                    ) {
                                        Text(
                                            text = res.category.uppercase(),
                                            fontFamily = MonoFontFamily,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoastedWalnut,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = res.title,
                                        fontFamily = DisplayFontFamily,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkBlack,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = res.description,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = SlateGray,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = res.actionText,
                                            fontFamily = DisplayFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoastedWalnut
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = RoastedWalnut,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 7. DEV TEAM CREDITS — ESPRESSO TEAM TERMINATOR SHOWCASE
        // =====================================================================
        item {
            EspressoTeamTerminatorCard()
        }
    }

    if (selectedResource != null) {
        val resource = selectedResource!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedResource = null },
            sheetState = sheetState,
            containerColor = PorcelainCanvas
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = com.example.ui.theme.ToastedCreamTint,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, HazelnutBorder)
                ) {
                    Text(
                        text = resource.category.uppercase(),
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoastedWalnut,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = resource.title,
                    fontFamily = DisplayFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBlack
                )

                Surface(
                    color = PureSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, HazelnutBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = resource.details,
                        fontFamily = BodyFontFamily,
                        fontSize = 13.5.sp,
                        lineHeight = 21.sp,
                        color = InkBlack,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Button(
                    onClick = {
                        val prompt = "Tell me more about ${resource.title} at BBSUTSD."
                        selectedResource = null
                        if (onAskGeminiPrompt != null) {
                            onAskGeminiPrompt(prompt)
                        } else {
                            viewModel.navigateToScreen(AppScreen.ASK_AI)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoObsidian,
                        contentColor = BrassGold
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ask Gemini Copilot About This",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

