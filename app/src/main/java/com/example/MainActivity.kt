package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.configureAppCheck
import com.example.data.model.UserRole
import com.example.data.repository.CampusRepository
import com.example.location.LocationHelper
import com.example.ui.MainViewModel
import com.example.ui.ai.CampusAiViewModel
import com.example.ui.navigation.AppScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.BusesScreen
import com.example.ui.screens.GeminiBotScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OutdoorMapScreen
import com.example.ui.screens.PinDetailSheet
import com.example.ui.screens.ScheduleScreen
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusGradients
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EspressoBorder
import com.example.ui.theme.EspressoObsidian
import com.example.ui.theme.HazelnutBorder
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PorcelainCanvas
import com.example.ui.theme.PureSurface
import com.example.ui.theme.RoastedWalnut
import com.example.ui.theme.SlateGray
import com.example.ui.theme.ToastedCreamTint
import com.example.ui.theme.planarGlassSheen
import com.example.ui.theme.warmShadow

class MainActivity : ComponentActivity() {

    private lateinit var locationHelper: LocationHelper
    private lateinit var repository: CampusRepository
    private lateinit var viewModel: MainViewModel
    private lateinit var aiViewModel: CampusAiViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )

        repository = CampusRepository(applicationContext)
        locationHelper = LocationHelper(applicationContext)
        viewModel = MainViewModel(repository, locationHelper)
        aiViewModel = CampusAiViewModel(repository)

        setContent {
            MyApplicationTheme {
                BBSUTSDApp(viewModel = viewModel, aiViewModel = aiViewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        locationHelper.startLocationUpdates()
    }

    override fun onStop() {
        super.onStop()
        locationHelper.stopLocationUpdates()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BBSUTSDApp(
    viewModel: MainViewModel,
    aiViewModel: CampusAiViewModel
) {
    val userRole by viewModel.userRole.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val selectedPin by viewModel.selectedPin.collectAsState()
    val userLocation by viewModel.locationHelper.currentLocation.collectAsState()
    val allPins by viewModel.repository.allPins.collectAsState()
    val allSchedules by viewModel.repository.schedules.collectAsState()
    val allBuses by viewModel.repository.busPointRoutes.collectAsState()
    val appSettings by viewModel.repository.appSettings.collectAsState()
    var showAssistantSheet by remember { mutableStateOf(false) }

    if (userRole == null) {
        LoginScreen(
            termLabel = appSettings.termLabel,
            pinCount = allPins.size,
            classCount = allSchedules.size,
            busCount = allBuses.size,
            campusHours = appSettings.campusGateHours,
            onSelectRole = { role -> viewModel.selectRole(role) }
        )
        return
    }

    val defaultScreen = if (userRole == UserRole.ADMIN) AppScreen.ADMIN else AppScreen.HOME
    val navItems = if (userRole == UserRole.ADMIN) {
        listOf(AppScreen.HOME, AppScreen.OUTDOOR_MAP, AppScreen.SCHEDULE, AppScreen.BUSES, AppScreen.ADMIN)
    } else {
        listOf(AppScreen.HOME, AppScreen.OUTDOOR_MAP, AppScreen.SCHEDULE, AppScreen.BUSES, AppScreen.ASK_AI)
    }

    BackHandler(enabled = showAssistantSheet || currentScreen != defaultScreen) {
        if (showAssistantSheet) {
            showAssistantSheet = false
        } else {
            viewModel.navigateToScreen(defaultScreen)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = PorcelainCanvas,
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentScreen != AppScreen.ASK_AI && currentScreen != AppScreen.OUTDOOR_MAP,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .warmShadow(elevation = 12.dp, shape = RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(CampusGradients.espressoHero)
                        .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.22f)
                        .border(1.2.dp, BrassGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable { showAssistantSheet = true }
                        .testTag("floating_ai_assistant_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LuminousEmerald)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Open AI Campus Assistant",
                            tint = BrassGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ask AI",
                            fontFamily = DisplayFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrassGold
                        )
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .warmShadow(elevation = 10.dp)
                    .background(CampusGradients.cardSilkLight)
            ) {
                HorizontalDivider(color = HazelnutBorder, thickness = 1.dp)
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars,
                    modifier = Modifier.testTag("main_bottom_nav_bar")
                ) {
                    navItems.forEach { screen ->
                        val isSelected = currentScreen == screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.navigateToScreen(screen) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = when (screen) {
                                        AppScreen.HOME -> "Home"
                                        AppScreen.OUTDOOR_MAP -> "Map"
                                        AppScreen.SCHEDULE -> "Classes"
                                        AppScreen.BUSES -> "Buses"
                                        AppScreen.ASK_AI -> "Gemini"
                                        AppScreen.ADMIN -> "Admin"
                                    },
                                    fontFamily = BodyFontFamily,
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RoastedWalnut,
                                selectedTextColor = InkBlack,
                                indicatorColor = ToastedCreamTint,
                                unselectedIconColor = SlateGray,
                                unselectedTextColor = SlateGray
                            ),
                            modifier = Modifier.testTag(screen.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PorcelainCanvas)
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                AppScreen.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onAskGeminiPrompt = { prompt ->
                        aiViewModel.sendMessage(prompt)
                        showAssistantSheet = true
                    }
                )
                AppScreen.OUTDOOR_MAP -> OutdoorMapScreen(viewModel = viewModel)
                AppScreen.SCHEDULE -> ScheduleScreen(viewModel = viewModel)
                AppScreen.BUSES -> BusesScreen(viewModel = viewModel)
                AppScreen.ASK_AI -> GeminiBotScreen(mainViewModel = viewModel, aiViewModel = aiViewModel)
                AppScreen.ADMIN -> AdminScreen(viewModel = viewModel)
            }

            if (selectedPin != null) {
                PinDetailSheet(
                    pin = selectedPin!!,
                    userLocation = userLocation,
                    repository = viewModel.repository,
                    onDismiss = { viewModel.selectPin(null) },
                    onNavigateOutdoor = { pin -> viewModel.locatePinOutdoor(pin) },
                    onLocateMainGateFromOutside = { viewModel.locateMainGateFromOutside() },
                    onOpenBusTimings = { viewModel.openBusTimings() }
                )
            }

            if (showAssistantSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showAssistantSheet = false },
                    sheetState = sheetState,
                    containerColor = PorcelainCanvas,
                    dragHandle = null
                ) {
                    GeminiBotScreen(
                        mainViewModel = viewModel,
                        aiViewModel = aiViewModel,
                        onAfterNavigationAction = { showAssistantSheet = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.88f)
                    )
                }
            }
        }
    }
}
