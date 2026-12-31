package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppSettings
import com.example.data.model.BusPointRoute
import com.example.data.model.BusStopTiming
import com.example.data.model.ClassScheduleItem
import com.example.ui.MainViewModel
import com.example.ui.components.PlanarMirrorReflection
import com.example.ui.components.TactileFormField
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusCrimson
import com.example.ui.theme.CampusEmerald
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
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PixelBlue
import com.example.ui.theme.PixelBlueTint
import com.example.ui.theme.PorcelainCanvas
import com.example.ui.theme.PureSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoastedBark
import com.example.ui.theme.RoastedWalnut
import com.example.ui.theme.SlateGray
import com.example.ui.theme.ToastedCreamTint
import com.example.ui.theme.TonalMist
import com.example.ui.theme.WalnutNight
import com.example.ui.theme.planarGlassSheen
import com.example.ui.theme.warmShadow

private enum class AdminTab(val label: String, val icon: ImageVector) {
    SETTINGS("Settings", Icons.Default.Settings),
    CLASSES("Classes", Icons.Default.CalendarMonth),
    BUSES("Buses", Icons.Default.DirectionsBus)
}

private val ADMIN_DEPARTMENTS = listOf(
    "Computer Systems Engineering" to "CSE",
    "Electrical Engineering" to "EE",
    "Civil Engineering" to "CE",
    "Mechanical Engineering" to "ME",
    "Petroleum & Gas Tech" to "PGE"
)

private val ADMIN_DAYS = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val schedules by viewModel.repository.schedules.collectAsState()
    val busRoutes by viewModel.repository.busPointRoutes.collectAsState()
    val appSettings by viewModel.repository.appSettings.collectAsState()

    var selectedTab by remember { mutableStateOf(AdminTab.CLASSES) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    var showAddClassSheet by remember { mutableStateOf(false) }
    var classToDelete by remember { mutableStateOf<ClassScheduleItem?>(null) }

    var showAddBusSheet by remember { mutableStateOf(false) }
    var busToDelete by remember { mutableStateOf<BusPointRoute?>(null) }

    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CampusGradients.silkCanvas)
            .testTag("admin_portal_screen")
    ) {
        // Espresso-Obsidian Admin Header + Planar Glass Sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CampusGradients.espressoHero)
                .planarGlassSheen(highlightColor = LuminousEmerald, intensity = 0.13f)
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
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(LuminousEmerald.copy(alpha = 0.16f))
                            .border(1.dp, LuminousEmerald.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Portal",
                            tint = LuminousEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ADMIN CONSOLE",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuminousEmerald
                        )
                        Text(
                            text = "Schedules, Buses & Settings",
                            fontFamily = DisplayFontFamily,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IvoryCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.switchRole() },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_switch_role_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Switch Role",
                        tint = BrassGold
                    )
                }
            }
        }

        // Gradient Section Switcher Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CampusGradients.cardSilkLight)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminTab.values().forEach { tab ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isSelected) CampusGradients.espressoHero
                            else CampusGradients.toastedCreamSilk
                        )
                        .planarGlassSheen(
                            highlightColor = if (isSelected) BrassGoldSoft else PureWhite,
                            intensity = if (isSelected) 0.16f else 0.28f
                        )
                        .border(
                            1.dp,
                            if (isSelected) BrassGold.copy(alpha = 0.45f) else HazelnutBorder,
                            RoundedCornerShape(50)
                        )
                        .clickable {
                            selectedTab = tab
                            feedbackMessage = null
                        }
                        .testTag("admin_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (isSelected) BrassGold else SlateGray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (tab) {
                                AdminTab.SETTINGS -> "Settings"
                                AdminTab.CLASSES -> "Classes (${schedules.size})"
                                AdminTab.BUSES -> "Buses (${busRoutes.size})"
                            },
                            fontFamily = DisplayFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) BrassGoldSoft else InkBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (feedbackMessage != null) {
            Surface(
                color = CampusEmeraldTint,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CampusEmeraldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = CampusEmeraldDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feedbackMessage.orEmpty(),
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CampusEmeraldDark
                    )
                }
            }
        }

        when (selectedTab) {
            AdminTab.SETTINGS -> AdminSettingsSection(
                current = appSettings,
                onSave = { updated ->
                    viewModel.updateAppSettings(updated)
                    feedbackMessage = "Campus settings saved & synced with Gemini AI."
                },
                onRequestReset = { showResetConfirm = true }
            )

            AdminTab.CLASSES -> AdminClassesSection(
                schedules = schedules,
                onAddClick = { showAddClassSheet = true },
                onDeleteClick = { classToDelete = it }
            )

            AdminTab.BUSES -> AdminBusesSection(
                routes = busRoutes,
                onAddClick = { showAddBusSheet = true },
                onDeleteClick = { busToDelete = it }
            )
        }
    }

    if (showAddClassSheet) {
        AddClassBottomSheet(
            onDismiss = { showAddClassSheet = false },
            onAdd = { item ->
                viewModel.addClassSchedule(item)
                showAddClassSheet = false
                feedbackMessage = "Added ${item.subjectCode} (${item.dayName}) to timetable."
            }
        )
    }

    if (classToDelete != null) {
        val target = classToDelete!!
        AlertDialog(
            onDismissRequest = { classToDelete = null },
            containerColor = PureSurface,
            title = {
                Text(
                    "Remove Class?",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            },
            text = {
                Text(
                    "Remove ${target.subjectCode} — ${target.subjectTitle} (${target.dayName}, ${target.timeSlot})?",
                    fontFamily = BodyFontFamily,
                    color = SlateGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeClassSchedule(target.id)
                        classToDelete = null
                        feedbackMessage = "Removed ${target.subjectCode} from timetable."
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusCrimson,
                        contentColor = PureWhite
                    )
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { classToDelete = null }) {
                    Text("Cancel", color = SlateGray)
                }
            }
        )
    }

    if (showAddBusSheet) {
        val nextPoint = (busRoutes.maxOfOrNull { it.pointNumber } ?: 0) + 1
        AddBusBottomSheet(
            suggestedPointNumber = nextPoint,
            defaultArrival = appSettings.morningArrivalDefault,
            defaultReturn = appSettings.afternoonReturnDefault,
            defaultPhone = appSettings.transportHelpline,
            onDismiss = { showAddBusSheet = false },
            onAdd = { route ->
                viewModel.addBusRoute(route)
                showAddBusSheet = false
                feedbackMessage = "Saved Bus Point #${route.pointNumber} (${route.busNumber})."
            }
        )
    }

    if (busToDelete != null) {
        val target = busToDelete!!
        AlertDialog(
            onDismissRequest = { busToDelete = null },
            containerColor = PureSurface,
            title = {
                Text(
                    "Remove Bus Route?",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            },
            text = {
                Text(
                    "Remove Point #${target.pointNumber} — ${target.busTitle} (${target.busNumber})?",
                    fontFamily = BodyFontFamily,
                    color = SlateGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeBusRoute(target.pointNumber)
                        busToDelete = null
                        feedbackMessage = "Removed Bus Point #${target.pointNumber}."
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusCrimson,
                        contentColor = PureWhite
                    )
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { busToDelete = null }) {
                    Text("Cancel", color = SlateGray)
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = PureSurface,
            title = {
                Text(
                    "Reset All Data?",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            },
            text = {
                Text(
                    "This restores default class schedules, the 7 official bus routes, and default campus settings on this device.",
                    fontFamily = BodyFontFamily,
                    color = SlateGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAdminDataToDefaults()
                        showResetConfirm = false
                        feedbackMessage = "Restored default campus schedules, buses, and settings."
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusCrimson,
                        contentColor = PureWhite
                    )
                ) {
                    Text("Reset Defaults")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = SlateGray)
                }
            }
        )
    }
}

@Composable
private fun AdminSettingsSection(
    current: AppSettings,
    onSave: (AppSettings) -> Unit,
    onRequestReset: () -> Unit
) {
    var termLabel by remember(current) { mutableStateOf(current.termLabel) }
    var bannerText by remember(current) { mutableStateOf(current.announcementBanner) }
    var showBanner by remember(current) { mutableStateOf(current.showAnnouncement) }
    var helpline by remember(current) { mutableStateOf(current.transportHelpline) }
    var email by remember(current) { mutableStateOf(current.campusEmail) }
    var gateHours by remember(current) { mutableStateOf(current.campusGateHours) }
    var arrivalDefault by remember(current) { mutableStateOf(current.morningArrivalDefault) }
    var returnDefault by remember(current) { mutableStateOf(current.afternoonReturnDefault) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Home Announcement Banner Preview with Planar Mirror Floor
        if (showBanner && bannerText.isNotBlank()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .warmShadow(7.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(CampusGradients.espressoHero)
                        .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.16f)
                        .border(1.dp, BrassGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "LIVE HOME BANNER PREVIEW",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrassGold
                            )
                            Text(
                                text = bannerText,
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                color = IvoryCream
                            )
                        }
                    }
                }
                PlanarMirrorReflection(
                    reflectionColor = BrassGold,
                    height = 10.dp,
                    intensity = 0.16f
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .warmShadow(5.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(CampusGradients.cardSilkLight)
                .planarGlassSheen(highlightColor = PureWhite, intensity = 0.36f)
                .border(1.dp, HazelnutBorder, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "University Settings & Broadcast",
                    fontFamily = DisplayFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )

                TactileFormField(
                    label = "Semester / Term Label",
                    value = termLabel,
                    onValueChange = { termLabel = it },
                    leadingIcon = Icons.Default.School,
                    quickPresets = listOf("Fall 2026 Timetable", "Spring 2027 Timetable", "Summer Session")
                )

                Surface(
                    color = ToastedCreamTint,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HazelnutBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Broadcast Notice on Home",
                                fontFamily = DisplayFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                            Text(
                                text = "Shows live notice card to all students",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = SlateGray
                            )
                        }
                        Switch(
                            checked = showBanner,
                            onCheckedChange = { showBanner = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BrassGold,
                                checkedTrackColor = EspressoObsidian
                            ),
                            modifier = Modifier.testTag("admin_banner_toggle")
                        )
                    }
                }

                TactileFormField(
                    label = "Announcement Banner Message",
                    value = bannerText,
                    onValueChange = { bannerText = it },
                    placeholder = "Type an announcement for students...",
                    leadingIcon = Icons.Default.Campaign,
                    singleLine = false,
                    quickPresets = listOf(
                        "Mid-Term exams start Nov 15 — bring admit cards.",
                        "All point buses depart at 02:30 PM today.",
                        "University remains closed tomorrow (Gazetted Holiday)."
                    )
                )

                TactileFormField(
                    label = "Transport Helpline",
                    value = helpline,
                    onValueChange = { helpline = it },
                    leadingIcon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )

                TactileFormField(
                    label = "Campus Contact Email",
                    value = email,
                    onValueChange = { email = it },
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email
                )

                TactileFormField(
                    label = "Campus & Gate Hours",
                    value = gateHours,
                    onValueChange = { gateHours = it },
                    leadingIcon = Icons.Default.Schedule
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TactileFormField(
                        label = "Default Arrival",
                        value = arrivalDefault,
                        onValueChange = { arrivalDefault = it },
                        quickPresets = listOf("08:15 AM", "08:25 AM"),
                        modifier = Modifier.weight(1f)
                    )
                    TactileFormField(
                        label = "Default Return",
                        value = returnDefault,
                        onValueChange = { returnDefault = it },
                        quickPresets = listOf("02:30 PM", "03:30 PM"),
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = {
                        onSave(
                            AppSettings(
                                termLabel = termLabel.trim().ifBlank { "Fall 2026 Timetable" },
                                announcementBanner = bannerText.trim(),
                                showAnnouncement = showBanner,
                                transportHelpline = helpline.trim().ifBlank { "0304-3482840" },
                                campusEmail = email.trim().ifBlank { "info@bbsutsd.edu.pk" },
                                campusGateHours = gateHours.trim().ifBlank { "08:00 AM - 05:00 PM" },
                                morningArrivalDefault = arrivalDefault.trim().ifBlank { "08:25 AM" },
                                afternoonReturnDefault = returnDefault.trim().ifBlank { "03:30 PM" }
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoObsidian,
                        contentColor = BrassGold
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_save_settings_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Settings",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onRequestReset,
                    border = BorderStroke(1.dp, CampusCrimson.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CampusCrimson),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_reset_defaults_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Restore Default Data",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AdminClassesSection(
    schedules: List<ClassScheduleItem>,
    onAddClick: () -> Unit,
    onDeleteClick: (ClassScheduleItem) -> Unit
) {
    var deptFilter by remember { mutableStateOf("ALL") }

    val filtered = remember(schedules, deptFilter) {
        if (deptFilter == "ALL") schedules else schedules.filter { it.deptCode == deptFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Class Schedules",
                        fontFamily = DisplayFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                    Text(
                        text = "${filtered.size} sessions listed",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = SlateGray
                    )
                }
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoObsidian,
                        contentColor = BrassGold
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_add_class_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Class", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val options = listOf("ALL") + ADMIN_DEPARTMENTS.map { it.second }
                options.forEach { code ->
                    val selected = deptFilter == code
                    Surface(
                        color = if (selected) RoastedWalnut else PureSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) RoastedWalnut else HazelnutBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { deptFilter = code }
                    ) {
                        Text(
                            text = code,
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) PureWhite else SlateGray,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    color = PureSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, HazelnutBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No classes found for $deptFilter. Tap \"Add Class\" to add one.",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = SlateGray,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .warmShadow(4.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(CampusGradients.cardSilkLight)
                        .planarGlassSheen(highlightColor = PureWhite, intensity = 0.34f)
                        .border(1.dp, HazelnutBorder, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = if (item.isLab) CampusEmeraldTint else PixelBlueTint,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${item.deptCode} S${item.semester}${item.section} • ${item.subjectCode}",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isLab) CampusEmeraldDark else PixelBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = item.dayName.take(3),
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    color = RoastedWalnut,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = item.subjectTitle,
                                fontFamily = DisplayFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                            Text(
                                text = "${item.timeSlot} • ${item.instructor} • ${item.roomLabel}",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = SlateGray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onDeleteClick(item) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("admin_delete_class_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove ${item.subjectCode}",
                                tint = CampusCrimson
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun AdminBusesSection(
    routes: List<BusPointRoute>,
    onAddClick: () -> Unit,
    onDeleteClick: (BusPointRoute) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bus & Coaster Fleet",
                        fontFamily = DisplayFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                    Text(
                        text = "${routes.size} active routes",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = SlateGray
                    )
                }
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EspressoObsidian,
                        contentColor = BrassGold
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_add_bus_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Bus", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (routes.isEmpty()) {
            item {
                Surface(
                    color = PureSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, HazelnutBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No bus routes configured. Tap \"Add Bus\" to create one.",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = SlateGray,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(routes, key = { it.pointNumber }) { route ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .warmShadow(4.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(CampusGradients.cardSilkLight)
                        .planarGlassSheen(highlightColor = PureWhite, intensity = 0.34f)
                        .border(1.dp, HazelnutBorder, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CampusGradients.walnutNightStage)
                                .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.16f)
                        ) {
                            Text(
                                text = "#${route.pointNumber}",
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrassGold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = route.busTitle,
                                fontFamily = DisplayFontFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${route.busNumber} • ${route.morningStartTime} → ${route.campusArrivalTime} (Return ${route.afternoonDepartureTime})",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                color = CampusEmeraldDark
                            )
                            Text(
                                text = "${route.stops.size} stops • ${route.driverOrIncharge} (${route.contactPhone})",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = SlateGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onDeleteClick(route) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("admin_delete_bus_${route.pointNumber}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove Point #${route.pointNumber}",
                                tint = CampusCrimson
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddClassBottomSheet(
    onDismiss: () -> Unit,
    onAdd: (ClassScheduleItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var deptIndex by remember { mutableIntStateOf(0) }
    var semester by remember { mutableIntStateOf(1) }
    var section by remember { mutableStateOf("A") }
    var dayIndex by remember { mutableIntStateOf(0) }
    var subjectCode by remember { mutableStateOf("") }
    var subjectTitle by remember { mutableStateOf("") }
    var timeSlot by remember { mutableStateOf("08:30 AM - 10:00 AM") }
    var instructor by remember { mutableStateOf("") }
    var roomLabel by remember { mutableStateOf("New Bldg - Smart Room CR-101") }
    var isLab by remember { mutableStateOf(false) }

    val selectedDept = ADMIN_DEPARTMENTS[deptIndex]
    val selectedDay = ADMIN_DAYS[dayIndex]

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PorcelainCanvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Add Class Session",
                fontFamily = DisplayFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkBlack
            )

            Text("DEPARTMENT", fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateGray)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ADMIN_DEPARTMENTS.forEachIndexed { idx, (_, code) ->
                    val selected = deptIndex == idx
                    Surface(
                        color = if (selected) EspressoObsidian else PureSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) EspressoObsidian else HazelnutBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { deptIndex = idx }
                    ) {
                        Text(
                            text = code,
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) BrassGold else InkBlack,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Semester Stepper + Section Segmented Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PureSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HazelnutBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (semester > 1) semester-- },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease semester", tint = RoastedWalnut)
                        }
                        Text(
                            text = "Sem $semester",
                            fontFamily = MonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkBlack
                        )
                        IconButton(
                            onClick = { if (semester < 8) semester++ },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase semester", tint = RoastedWalnut)
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    listOf("A", "B").forEach { sec ->
                        val active = section == sec
                        Surface(
                            color = if (active) EspressoObsidian else PureSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (active) EspressoObsidian else HazelnutBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { section = sec }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                Text(
                                    text = "Sec $sec",
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) BrassGold else InkBlack
                                )
                            }
                        }
                    }
                }
            }

            Text("WEEKDAY", fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateGray)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ADMIN_DAYS.forEachIndexed { idx, d ->
                    val selected = dayIndex == idx
                    Surface(
                        color = if (selected) RoastedWalnut else PureSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (selected) RoastedWalnut else HazelnutBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { dayIndex = idx }
                    ) {
                        Text(
                            text = d.take(3),
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) PureWhite else InkBlack,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            TactileFormField(
                label = "Course Code",
                value = subjectCode,
                onValueChange = { subjectCode = it },
                placeholder = "e.g. CS-204",
                leadingIcon = Icons.Default.MenuBook
            )

            TactileFormField(
                label = "Course Title",
                value = subjectTitle,
                onValueChange = { subjectTitle = it },
                placeholder = "e.g. Data Structures & Algorithms",
                leadingIcon = Icons.Default.School
            )

            TactileFormField(
                label = "Time Slot",
                value = timeSlot,
                onValueChange = { timeSlot = it },
                leadingIcon = Icons.Default.AccessTime,
                quickPresets = listOf(
                    "08:30 AM - 10:00 AM",
                    "10:15 AM - 01:15 PM",
                    "02:00 PM - 03:30 PM"
                )
            )

            TactileFormField(
                label = "Instructor Name",
                value = instructor,
                onValueChange = { instructor = it },
                placeholder = "e.g. Engr. Faheem Ahmed",
                leadingIcon = Icons.Default.Person
            )

            TactileFormField(
                label = "Room / Lab Venue",
                value = roomLabel,
                onValueChange = { roomLabel = it },
                leadingIcon = Icons.Default.LocationOn,
                quickPresets = listOf(
                    "New Bldg - Smart Room CR-101",
                    "New Bldg - CS Lab 1 (2F)",
                    "New Bldg - Electronics Lab",
                    "Old Bldg - LT 1 (2nd Floor)",
                    "New Bldg - Central Library"
                )
            )

            Surface(
                color = if (isLab) CampusEmeraldTint else PureSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isLab) CampusEmerald else HazelnutBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { isLab = !isLab }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isLab) "Marked as Lab / Practical Session" else "Theory Lecture (Tap to mark as Lab)",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLab) CampusEmeraldDark else InkBlack
                    )
                    Switch(
                        checked = isLab,
                        onCheckedChange = { isLab = it }
                    )
                }
            }

            Button(
                enabled = subjectCode.isNotBlank() && subjectTitle.isNotBlank(),
                onClick = {
                    val startMin = parseStartMinutes(timeSlot)
                    onAdd(
                        ClassScheduleItem(
                            id = "adm_${System.currentTimeMillis()}",
                            department = selectedDept.first,
                            deptCode = selectedDept.second,
                            semester = semester,
                            section = section,
                            dayName = selectedDay,
                            subjectCode = subjectCode.trim().uppercase(),
                            subjectTitle = subjectTitle.trim(),
                            timeSlot = timeSlot.trim().ifBlank { "08:30 AM - 10:00 AM" },
                            startMinutes = startMin,
                            endMinutes = startMin + 90,
                            instructor = instructor.trim().ifBlank { "Faculty Member" },
                            locationPinId = when {
                                roomLabel.contains("Smart", ignoreCase = true) -> "new_1_smart_class"
                                roomLabel.contains("CS Lab", ignoreCase = true) -> "computer_lab_1"
                                roomLabel.contains("Electronics", ignoreCase = true) -> "electronics_lab"
                                roomLabel.contains("Library", ignoreCase = true) -> "central_library"
                                else -> ""
                            },
                            roomLabel = roomLabel.trim().ifBlank { "Campus Room" },
                            isLab = isLab
                        )
                    )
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
                Text(
                    text = "Save Class to Timetable",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBusBottomSheet(
    suggestedPointNumber: Int,
    defaultArrival: String,
    defaultReturn: String,
    defaultPhone: String,
    onDismiss: () -> Unit,
    onAdd: (BusPointRoute) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pointNumText by remember { mutableStateOf(suggestedPointNumber.toString()) }
    var busTitle by remember { mutableStateOf("") }
    var busNumber by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("07:00 AM") }
    var arrivalTime by remember { mutableStateOf(defaultArrival) }
    var returnTime by remember { mutableStateOf(defaultReturn) }
    var driverName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf(defaultPhone) }

    val stopsList = remember {
        mutableStateListOf(
            BusStopTiming("Origin Stop", "Starting Town", "07:00 AM"),
            BusStopTiming("Main Highway Stop", "Midway Point", "07:40 AM")
        )
    }
    var newStopName by remember { mutableStateOf("") }
    var newStopTime by remember { mutableStateOf("07:20 AM") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PorcelainCanvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Add Bus / Coaster Route",
                fontFamily = DisplayFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkBlack
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TactileFormField(
                    label = "Point #",
                    value = pointNumText,
                    onValueChange = { pointNumText = it },
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(0.35f)
                )
                TactileFormField(
                    label = "Bus Plate / Code",
                    value = busNumber,
                    onValueChange = { busNumber = it },
                    placeholder = "e.g. GSF-326",
                    leadingIcon = Icons.Default.DirectionsBus,
                    modifier = Modifier.weight(0.65f)
                )
            }

            TactileFormField(
                label = "Route Title",
                value = busTitle,
                onValueChange = { busTitle = it },
                placeholder = "e.g. Bus No. 08 — Gambat Express to BBSUTSD"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TactileFormField(
                    label = "Start",
                    value = startTime,
                    onValueChange = { startTime = it },
                    quickPresets = listOf("06:30 AM", "07:00 AM"),
                    modifier = Modifier.weight(1f)
                )
                TactileFormField(
                    label = "Campus Arrival",
                    value = arrivalTime,
                    onValueChange = { arrivalTime = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TactileFormField(
                    label = "Afternoon Return",
                    value = returnTime,
                    onValueChange = { returnTime = it },
                    modifier = Modifier.weight(1f)
                )
                TactileFormField(
                    label = "Driver Contact",
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    keyboardType = KeyboardType.Phone,
                    modifier = Modifier.weight(1f)
                )
            }

            TactileFormField(
                label = "Driver / In-Charge Name",
                value = driverName,
                onValueChange = { driverName = it },
                placeholder = "e.g. Muhammad Ali (Driver)",
                leadingIcon = Icons.Default.Person
            )

            // Interactive Bus Stops Builder
            Surface(
                color = PureSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, HazelnutBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ROUTE STOPS (${stopsList.size} + CAMPUS ARRIVAL)",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoastedWalnut
                    )

                    stopsList.forEachIndexed { idx, stop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PorcelainCanvas, RoundedCornerShape(12.dp))
                                .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. ${stop.stopName}",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkBlack,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = stop.morningPickup,
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = CampusEmeraldDark
                            )
                            IconButton(
                                onClick = { if (stopsList.size > 1) stopsList.removeAt(idx) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove stop",
                                    tint = CampusCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        TactileFormField(
                            label = "New Stop",
                            value = newStopName,
                            onValueChange = { newStopName = it },
                            placeholder = "Stop name",
                            modifier = Modifier.weight(1f)
                        )
                        TactileFormField(
                            label = "Time",
                            value = newStopTime,
                            onValueChange = { newStopTime = it },
                            modifier = Modifier.weight(0.62f)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (newStopName.isNotBlank()) {
                                stopsList.add(
                                    BusStopTiming(
                                        stopName = newStopName.trim(),
                                        cityArea = newStopName.trim(),
                                        morningPickup = newStopTime.trim().ifBlank { startTime.trim() }
                                    )
                                )
                                newStopName = ""
                            }
                        },
                        border = BorderStroke(1.dp, HazelnutBorder),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = RoastedWalnut, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Stop to Route", fontFamily = DisplayFontFamily, color = RoastedWalnut)
                    }
                }
            }

            Button(
                enabled = busTitle.isNotBlank() && busNumber.isNotBlank(),
                onClick = {
                    val pt = pointNumText.trim().toIntOrNull() ?: suggestedPointNumber
                    val finalStops = stopsList.toMutableList().apply {
                        add(
                            BusStopTiming(
                                stopName = "University (BBSUTSD, KHP)",
                                cityArea = "BBSUTSD Khairpur",
                                morningPickup = arrivalTime.trim().ifBlank { defaultArrival },
                                note = "Final Campus Arrival"
                            )
                        )
                    }
                    onAdd(
                        BusPointRoute(
                            pointNumber = pt,
                            busTitle = busTitle.trim(),
                            busNumber = busNumber.trim(),
                            corridorSummary = finalStops.joinToString(" • ") { it.stopName },
                            citiesCovered = finalStops.map { it.cityArea }.distinct(),
                            morningStartTime = startTime.trim().ifBlank { "07:00 AM" },
                            campusArrivalTime = arrivalTime.trim().ifBlank { defaultArrival },
                            afternoonDepartureTime = returnTime.trim().ifBlank { defaultReturn },
                            driverOrIncharge = driverName.trim().ifBlank { "Transport Staff" },
                            contactPhone = contactPhone.trim().ifBlank { defaultPhone },
                            stops = finalStops
                        )
                    )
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
                Text(
                    text = "Save Bus Route",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

private fun parseStartMinutes(timeSlot: String): Int {
    val startPart = timeSlot.substringBefore("-").trim().uppercase()
    val regex = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)?""")
    val match = regex.find(startPart) ?: return 540
    var hour = match.groupValues[1].toIntOrNull() ?: 9
    val min = match.groupValues[2].toIntOrNull() ?: 0
    val period = match.groupValues[3]
    if (period == "PM" && hour < 12) hour += 12
    if (period == "AM" && hour == 12) hour = 0
    return hour * 60 + min
}
