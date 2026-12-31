package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CampusPin
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.CampusCrimson
import com.example.ui.theme.CampusGradients
import com.example.ui.theme.CobaltBeacon
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EspressoBorder
import com.example.ui.theme.EspressoDeep
import com.example.ui.theme.EspressoObsidian
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoastedBark
import com.example.ui.theme.RoastedWalnut
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.WalnutNight
import com.example.ui.theme.planarGlassSheen
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class Landmark3DInfo(
    val id: String,
    val label: String,
    val zone: String,
    val x: Float,
    val z: Float,
    val beaconY: Float,
    val accentColor: Color
)

private data class Box3D(
    val cx: Float,
    val cy: Float,
    val cz: Float,
    val sx: Float,
    val sy: Float,
    val sz: Float,
    val topColor: Color,
    val frontColor: Color,
    val sideColor: Color
)

private data class ProjectedPoly(
    val points: List<Offset>,
    val fill: Color,
    val stroke: Color?,
    val depth: Float
)

private fun campusLandmarks3D(): List<Landmark3DInfo> = listOf(
    Landmark3DInfo("gate_main", "Main Gates", "West Entry", -3.4f, 2.7f, 1.35f, LuminousEmerald),
    Landmark3DInfo("vc_secretariat_office", "Old Complex", "West Admin", -3.1f, -2.0f, 1.55f, CampusCrimson),
    Landmark3DInfo("electronics_lab", "CS & Elec Labs", "Spiderfy Hub", -1.4f, -0.3f, 1.45f, CobaltBeacon),
    Landmark3DInfo("campus_transport", "Points Stop", "Central Spine", -0.8f, 1.9f, 1.05f, BrassGold),
    Landmark3DInfo("central_library", "Central Library", "East Wing", 1.3f, -0.6f, 1.55f, CobaltBeacon),
    Landmark3DInfo("new_1_smart_class", "Smart Class", "East Complex", 3.1f, -2.1f, 1.55f, BrassGold),
    Landmark3DInfo("new_building_mosque", "Campus Mosque", "East Sanctuary", 3.2f, 1.1f, 1.65f, LuminousEmerald),
    Landmark3DInfo("campus_cafeteria", "Cafeteria", "Central Spine", 1.2f, 2.2f, 1.15f, BrassGoldSoft)
)

@Composable
fun Interactive3DCampusCard(
    pins: List<CampusPin>,
    pinCount: Int,
    hasLiveGps: Boolean,
    onLocatePinById: (String) -> Unit,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier,
    busCount: Int = 7
) {
    val landmarks = remember { campusLandmarks3D() }
    var selectedId by remember { mutableStateOf("new_1_smart_class") }
    var autoOrbit by remember { mutableStateOf(true) }

    val yawAnim = remember { Animatable(38f) }
    val pitchAnim = remember { Animatable(30f) }
    var animTimeSec by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(autoOrbit) {
        var lastTime = 0L
        while (true) {
            val dt = withFrameMillis { now ->
                if (lastTime == 0L) lastTime = now
                val delta = ((now - lastTime).coerceAtMost(50L)) / 1000f
                lastTime = now
                delta
            }
            animTimeSec += dt
            if (autoOrbit && !yawAnim.isRunning) {
                val nextYaw = (yawAnim.value + dt * 15f) % 360f
                yawAnim.snapTo(nextYaw)
            }
        }
    }

    val activeLandmark = remember(selectedId, landmarks) {
        landmarks.find { it.id == selectedId } ?: landmarks.first()
    }
    val activePin = remember(selectedId, pins) {
        pins.find { it.id == selectedId }
    }

    val cameraSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun animateCamera(targetYaw: Float, targetPitch: Float) {
        scope.launch { yawAnim.animateTo(targetYaw, cameraSpec) }
        scope.launch { pitchAnim.animateTo(targetPitch, cameraSpec) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CampusGradients.walnutNightStage)
            .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.11f)
            .border(1.dp, EspressoBorder, RoundedCornerShape(24.dp))
            .testTag("campus_3d_diorama_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Controls Header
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
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(LuminousEmerald)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "3D CAMPUS DIORAMA • DRAG",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrassGoldSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DioramaPresetChip("ISO") {
                        animateCamera(38f, 32f)
                    }
                    DioramaPresetChip("TOP") {
                        animateCamera(15f, 64f)
                    }
                    Surface(
                        color = WalnutNight,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EspressoBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { autoOrbit = !autoOrbit }
                    ) {
                        Box(
                            modifier = Modifier.padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (autoOrbit) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (autoOrbit) "Pause 3D orbit" else "Play 3D orbit",
                                tint = BrassGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Smooth 60/120fps Interactive 3D Viewport Canvas with Planar Glass & Mirror Floor
            val sweepPhase = (animTimeSec * 0.16f) % 1f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(EspressoDeep, EspressoObsidian, WalnutNight.copy(alpha = 0.72f))
                        )
                    )
                    .planarGlassSheen(
                        highlightColor = BrassGoldSoft,
                        intensity = 0.13f,
                        sweepProgress = sweepPhase
                    )
                    .border(1.dp, EspressoBorder, RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            autoOrbit = false
                            scope.launch {
                                yawAnim.snapTo((yawAnim.value - dragAmount.x * 0.42f + 360f) % 360f)
                                pitchAnim.snapTo((pitchAnim.value + dragAmount.y * 0.30f).coerceIn(16f, 68f))
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCampusScene3D(
                        yawDeg = yawAnim.value,
                        pitchDeg = pitchAnim.value,
                        timeSec = animTimeSec,
                        landmarks = landmarks,
                        activeLandmark = activeLandmark
                    )
                }

                // Status badge
                Surface(
                    color = EspressoObsidian.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EspressoBorder),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (hasLiveGps) "GPS LOCKED • 3D" else "360° LIVE 3D",
                        fontFamily = MonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrassGold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                // Reset Camera pill
                Surface(
                    color = EspressoObsidian.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EspressoBorder),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            autoOrbit = true
                            animateCamera(38f, 32f)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.RotateLeft,
                            contentDescription = "Reset 3D view",
                            tint = BrassGoldSoft,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Reset",
                            fontFamily = MonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrassGoldSoft
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Clickable 3D Building Focus Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 1.dp)
            ) {
                items(landmarks, key = { it.id }) { lm ->
                    val isSelected = lm.id == selectedId
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) CampusGradients.brassMetallic
                                else CampusGradients.walnutNightStage
                            )
                            .planarGlassSheen(
                                highlightColor = if (isSelected) PureWhite else BrassGoldSoft,
                                intensity = if (isSelected) 0.24f else 0.08f
                            )
                            .border(
                                1.dp,
                                if (isSelected) BrassGoldSoft else EspressoBorder,
                                RoundedCornerShape(50)
                            )
                            .clickable {
                                selectedId = lm.id
                                autoOrbit = false
                                val targetYaw = if (lm.x < 0f) 54f else 318f
                                animateCamera(targetYaw, 30f)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) EspressoObsidian else lm.accentColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = lm.label,
                                fontFamily = DisplayFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) EspressoObsidian else IvoryCream
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Selected Building Action Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CampusGradients.walnutNightStage)
                    .planarGlassSheen(highlightColor = BrassGoldSoft, intensity = 0.09f)
                    .border(1.dp, EspressoBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeLandmark.zone.uppercase(),
                            fontFamily = MonoFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrassGold
                        )
                        Text(
                            text = activePin?.name ?: activeLandmark.label,
                            fontFamily = DisplayFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = IvoryCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(CampusGradients.brassMetallic)
                            .planarGlassSheen(highlightColor = PureWhite, intensity = 0.28f)
                            .clickable { onLocatePinById(activeLandmark.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Locate on map",
                                tint = EspressoObsidian,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Locate",
                                fontFamily = DisplayFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EspressoObsidian
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3 Telemetry Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DioramaMetricPill(
                    value = "$pinCount",
                    label = "Pins",
                    valueColor = BrassGoldSoft,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMap
                )
                DioramaMetricPill(
                    value = "5",
                    label = "Depts",
                    valueColor = CobaltBeacon,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMap
                )
                DioramaMetricPill(
                    value = "$busCount",
                    label = "Buses",
                    valueColor = LuminousEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMap
                )
            }
        }
    }
}

@Composable
private fun DioramaPresetChip(label: String, onClick: () -> Unit) {
    Surface(
        color = WalnutNight,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, EspressoBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = IvoryCream,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun DioramaMetricPill(
    value: String,
    label: String,
    valueColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WalnutNight.copy(alpha = 0.72f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, EspressoBorder),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor
            )
            Text(
                text = label,
                fontFamily = MonoFontFamily,
                fontSize = 9.5.sp,
                color = SandstoneMuted
            )
        }
    }
}

private fun DrawScope.drawCampusScene3D(
    yawDeg: Float,
    pitchDeg: Float,
    timeSec: Float,
    landmarks: List<Landmark3DInfo>,
    activeLandmark: Landmark3DInfo
) {
    val yaw = (yawDeg * PI / 180.0).toFloat()
    val pitch = (pitchDeg * PI / 180.0).toFloat()
    val cosY = cos(yaw)
    val sinY = sin(yaw)
    val cosP = cos(pitch)
    val sinP = sin(pitch)

    val camDist = 14.5f
    val fovScale = size.minDimension * 1.44f
    val cxScreen = size.width * 0.5f
    val cyScreen = size.height * 0.57f

    fun transformToCamera(v: Vec3): Vec3 {
        val rx = v.x * cosY - v.z * sinY
        val rz = v.x * sinY + v.z * cosY
        val ry = v.y * cosP - rz * sinP
        val cz = v.y * sinP + rz * cosP
        return Vec3(rx, ry, cz)
    }

    fun transformPoint(v: Vec3): Pair<Offset, Float> {
        val cam = transformToCamera(v)
        // Camera sits at (0, 0, +camDist) looking toward origin (-Z).
        // Subtracting cz ensures closer (+Z) and higher (+Y) points have smaller depth
        // and render larger & in front of further/lower points.
        val depth = (camDist - cam.z).coerceAtLeast(2.0f)
        val sx = cxScreen + (cam.x / depth) * fovScale
        val sy = cyScreen - (cam.y / depth) * fovScale
        return Offset(sx, sy) to depth
    }

    val polys = mutableListOf<ProjectedPoly>()

    fun addBoxPolys(box: Box3D, strokeColor: Color? = null) {
        val hx = box.sx * 0.5f
        val hy = box.sy
        val hz = box.sz * 0.5f
        val y0 = box.cy
        val y1 = box.cy + hy

        val v = arrayOf(
            Vec3(box.cx - hx, y0, box.cz - hz), // 0: L B
            Vec3(box.cx + hx, y0, box.cz - hz), // 1: R B
            Vec3(box.cx + hx, y0, box.cz + hz), // 2: R F
            Vec3(box.cx - hx, y0, box.cz + hz), // 3: L F
            Vec3(box.cx - hx, y1, box.cz - hz), // 4: L B top
            Vec3(box.cx + hx, y1, box.cz - hz), // 5: R B top
            Vec3(box.cx + hx, y1, box.cz + hz), // 6: R F top
            Vec3(box.cx - hx, y1, box.cz + hz)  // 7: L F top
        )

        val camVerts = v.map { transformToCamera(it) }
        val projected = v.map { transformPoint(it) }

        data class FaceSpec(val indices: List<Int>, val normal: Vec3, val color: Color, val depthBias: Float)
        val faces = listOf(
            FaceSpec(listOf(4, 5, 6, 7), Vec3(0f, 1f, 0f), box.topColor, -0.02f),                          // Top (+Y)
            FaceSpec(listOf(3, 2, 6, 7), Vec3(0f, 0f, 1f), box.frontColor, 0f),                            // Front (+Z)
            FaceSpec(listOf(0, 1, 5, 4), Vec3(0f, 0f, -1f), box.frontColor.copy(alpha = 0.85f), 0f),       // Back (-Z)
            FaceSpec(listOf(1, 2, 6, 5), Vec3(1f, 0f, 0f), box.sideColor, 0f),                             // Right (+X)
            FaceSpec(listOf(0, 3, 7, 4), Vec3(-1f, 0f, 0f), box.sideColor.copy(alpha = 0.88f), 0f)         // Left (-X)
        )
        faces.forEach { face ->
            val rotN = transformToCamera(face.normal)
            val centerX = face.indices.map { camVerts[it].x }.average().toFloat()
            val centerY = face.indices.map { camVerts[it].y }.average().toFloat()
            val centerZ = face.indices.map { camVerts[it].z }.average().toFloat()
            // View vector from face center toward camera at (0, 0, camDist)
            val facing = rotN.x * (-centerX) + rotN.y * (-centerY) + rotN.z * (camDist - centerZ)
            if (facing > 0f) {
                val pts = face.indices.map { projected[it].first }
                val avgDepth = face.indices.map { projected[it].second }.average().toFloat() + face.depthBias
                polys.add(ProjectedPoly(pts, face.color, strokeColor, avgDepth))
            }
        }
    }

    // Planar Mirror Floor + Architectural Campus Buildings
    val buildingBoxes = listOf(
        // Main Gates Twin Arch Pillars
        Box3D(-3.8f, 0f, 2.7f, 0.28f, 0.85f, 0.28f, BrassGold, IvoryCream.copy(alpha = 0.90f), SandstoneMuted.copy(alpha = 0.82f)),
        Box3D(-3.0f, 0f, 2.7f, 0.28f, 0.85f, 0.28f, BrassGold, IvoryCream.copy(alpha = 0.90f), SandstoneMuted.copy(alpha = 0.82f)),
        Box3D(-3.4f, 0.85f, 2.7f, 1.25f, 0.16f, 0.30f, BrassGoldSoft, BrassGold, RoastedWalnut),
        // Old Academic & Admin Complex (West Terracotta)
        Box3D(-3.1f, 0f, -2.0f, 1.7f, 0.62f, 1.15f, IvoryCream, IvoryCream.copy(alpha = 0.90f), SandstoneMuted.copy(alpha = 0.82f)),
        Box3D(-3.1f, 0.62f, -2.0f, 1.3f, 0.42f, 0.85f, CampusCrimson, CampusCrimson.copy(alpha = 0.82f), CampusCrimson.copy(alpha = 0.68f)),
        // Electronics & CS Spiderfy Labs
        Box3D(-1.4f, 0f, -0.3f, 1.15f, 0.56f, 0.95f, CobaltBeacon.copy(alpha = 0.85f), IvoryCream.copy(alpha = 0.90f), CobaltBeacon.copy(alpha = 0.55f)),
        // Points Stop Canopy
        Box3D(-0.8f, 0f, 1.9f, 1.1f, 0.09f, 0.58f, WalnutNight, EspressoObsidian, EspressoObsidian),
        Box3D(-0.8f, 0.45f, 1.9f, 1.15f, 0.09f, 0.62f, BrassGold, BrassGoldSoft, RoastedWalnut),
        // Central Library Rotunda (stepped 3D tiers)
        Box3D(1.3f, 0f, -0.6f, 1.35f, 0.55f, 1.35f, IvoryCream, IvoryCream.copy(alpha = 0.90f), SandstoneMuted.copy(alpha = 0.82f)),
        Box3D(1.3f, 0.55f, -0.6f, 1.05f, 0.42f, 1.05f, CobaltBeacon, CobaltBeacon.copy(alpha = 0.78f), CobaltBeacon.copy(alpha = 0.62f)),
        Box3D(1.3f, 0.97f, -0.6f, 1.12f, 0.08f, 1.12f, BrassGold, BrassGoldSoft, RoastedWalnut),
        // New Academic & Smart Classrooms Complex
        Box3D(3.1f, 0f, -2.1f, 1.85f, 0.88f, 1.1f, BrassGoldSoft, IvoryCream, CobaltBeacon.copy(alpha = 0.48f)),
        // Campus Mosque (White Sanctuary + Stepped Dome + Minarets)
        Box3D(3.2f, 0f, 1.1f, 1.25f, 0.55f, 1.25f, PureWhite, IvoryCream, SandstoneMuted),
        Box3D(3.2f, 0.55f, 1.1f, 0.75f, 0.38f, 0.75f, PureWhite, BrassGoldSoft, IvoryCream),
        Box3D(3.2f, 0.93f, 1.1f, 0.38f, 0.25f, 0.38f, BrassGold, BrassGoldSoft, BrassGold),
        Box3D(2.65f, 0f, 0.55f, 0.16f, 1.22f, 0.16f, BrassGold, PureWhite, SandstoneMuted),
        Box3D(3.75f, 0f, 0.55f, 0.16f, 1.22f, 0.16f, BrassGold, PureWhite, SandstoneMuted),
        // University Cafeteria
        Box3D(1.2f, 0f, 2.2f, 1.2f, 0.45f, 0.88f, BrassGold, IvoryCream.copy(alpha = 0.90f), SandstoneMuted.copy(alpha = 0.82f))
    )

    // 1. Planar Floor Mirror Plane (Glossy Dark Obsidian Plinth + Mirrored Reflection Pass)
    val plinthCorners = listOf(
        transformPoint(Vec3(-4.4f, 0f, -3.4f)).first,
        transformPoint(Vec3(4.4f, 0f, -3.4f)).first,
        transformPoint(Vec3(4.4f, 0f, 3.4f)).first,
        transformPoint(Vec3(-4.4f, 0f, 3.4f)).first
    )
    val plinthPath = Path().apply {
        moveTo(plinthCorners[0].x, plinthCorners[0].y)
        lineTo(plinthCorners[1].x, plinthCorners[1].y)
        lineTo(plinthCorners[2].x, plinthCorners[2].y)
        lineTo(plinthCorners[3].x, plinthCorners[3].y)
        close()
    }
    drawPath(
        path = plinthPath,
        brush = Brush.linearGradient(
            colors = listOf(EspressoDeep, RoastedBark, WalnutNight.copy(alpha = 0.92f)),
            start = plinthCorners[0],
            end = plinthCorners[2]
        )
    )

    // Inverted Planar Reflections across y = 0 mirror plane beneath the glass surface
    val reflectionPolys = mutableListOf<ProjectedPoly>()
    fun addReflectedBox(box: Box3D) {
        val hx = box.sx * 0.5f
        val hz = box.sz * 0.5f
        val refSy = box.sy * 0.72f
        val y0 = -box.cy * 0.72f
        val y1 = y0 - refSy
        val rv = arrayOf(
            Vec3(box.cx - hx, y0, box.cz - hz),
            Vec3(box.cx + hx, y0, box.cz - hz),
            Vec3(box.cx + hx, y0, box.cz + hz),
            Vec3(box.cx - hx, y0, box.cz + hz),
            Vec3(box.cx - hx, y1, box.cz - hz),
            Vec3(box.cx + hx, y1, box.cz - hz),
            Vec3(box.cx + hx, y1, box.cz + hz),
            Vec3(box.cx - hx, y1, box.cz + hz)
        )
        val proj = rv.map { transformPoint(it) }
        val rFaces = listOf(
            listOf(3, 2, 6, 7) to box.frontColor.copy(alpha = 0.16f),
            listOf(0, 1, 5, 4) to box.frontColor.copy(alpha = 0.12f),
            listOf(1, 2, 6, 5) to box.sideColor.copy(alpha = 0.14f),
            listOf(0, 3, 7, 4) to box.sideColor.copy(alpha = 0.12f)
        )
        rFaces.forEach { (idx, col) ->
            val pts = idx.map { proj[it].first }
            val avgDepth = idx.map { proj[it].second }.average().toFloat()
            reflectionPolys.add(ProjectedPoly(pts, col, null, avgDepth))
        }
    }
    buildingBoxes.forEach { addReflectedBox(it) }
    reflectionPolys.sortByDescending { it.depth }
    reflectionPolys.forEach { rp ->
        val p = Path().apply {
            moveTo(rp.points[0].x, rp.points[0].y)
            for (i in 1 until rp.points.size) lineTo(rp.points[i].x, rp.points[i].y)
            close()
        }
        drawPath(p, rp.fill)
    }

    // Specular Glass Mirror Glaze over the Plinth Plane
    drawPath(
        path = plinthPath,
        brush = Brush.linearGradient(
            colors = listOf(
                BrassGoldSoft.copy(alpha = 0.18f),
                EspressoObsidian.copy(alpha = 0.42f),
                LuminousEmerald.copy(alpha = 0.08f)
            ),
            start = plinthCorners[3],
            end = plinthCorners[1]
        )
    )
    drawPath(plinthPath, BrassGold.copy(alpha = 0.45f), style = Stroke(width = 1.6f))

    // 2. Plinth Skirt Depth & Courtyard Lawns
    addBoxPolys(
        Box3D(0f, -0.32f, 0f, 8.8f, 0.30f, 6.8f, Color.Transparent, WalnutNight, EspressoObsidian),
        strokeColor = EspressoBorder
    )
    addBoxPolys(
        Box3D(2.2f, 0.01f, -0.2f, 3.2f, 0.04f, 4.4f, LuminousEmerald.copy(alpha = 0.24f), WalnutNight, WalnutNight)
    )
    addBoxPolys(
        Box3D(-2.3f, 0.01f, -1.1f, 3.0f, 0.04f, 3.6f, LuminousEmerald.copy(alpha = 0.20f), WalnutNight, WalnutNight)
    )

    // 3. Upright 3D Campus Buildings
    buildingBoxes.forEach { addBoxPolys(it) }

    // Painter's Algorithm Sort (back-to-front)
    polys.sortByDescending { it.depth }
    polys.forEach { poly ->
        if (poly.fill != Color.Transparent) {
            val path = Path().apply {
                moveTo(poly.points[0].x, poly.points[0].y)
                for (i in 1 until poly.points.size) {
                    lineTo(poly.points[i].x, poly.points[i].y)
                }
                close()
            }
            drawPath(path, poly.fill)
            poly.stroke?.let { s ->
                drawPath(path, s, style = Stroke(width = 1.2f))
            }
        }
    }

    // Dividing Road Spine Stroke across Campus
    val roadStart = transformPoint(Vec3(-3.6f, 0.04f, 3.0f)).first
    val roadEnd = transformPoint(Vec3(3.6f, 0.04f, -2.8f)).first
    drawLine(BrassGold.copy(alpha = 0.55f), roadStart, roadEnd, strokeWidth = 6f, cap = StrokeCap.Round)

    // Rotating 3D Spiderfy Halo over Electronics/CS Lab
    val spiderPts = (0..18).map { i ->
        val a = (i / 18f) * (2f * PI.toFloat()) + timeSec * 1.4f
        transformPoint(Vec3(-1.4f + cos(a) * 0.65f, 0.88f + sin(a * 2f) * 0.06f, -0.3f + sin(a) * 0.65f)).first
    }
    val spiderPath = Path().apply {
        moveTo(spiderPts[0].x, spiderPts[0].y)
        spiderPts.drop(1).forEach { lineTo(it.x, it.y) }
    }
    drawPath(spiderPath, BrassGold.copy(alpha = 0.78f), style = Stroke(width = 2.5f))

    // 3D Animated Elevated Route Arc from Main Gate -> Active Landmark
    if (activeLandmark.id != "gate_main") {
        val p0 = Vec3(-3.4f, 0.25f, 2.7f)
        val p2 = Vec3(activeLandmark.x, 0.35f, activeLandmark.z)
        val steps = 24
        val arcOffsets = (0..steps).map { idx ->
            val t = idx / steps.toFloat()
            val x = p0.x + (p2.x - p0.x) * t
            val z = p0.z + (p2.z - p0.z) * t
            val y = p0.y + (p2.y - p0.y) * t + sin(t * PI.toFloat()) * 1.15f
            transformPoint(Vec3(x, y, z)).first
        }
        val arcPath = Path().apply {
            moveTo(arcOffsets.first().x, arcOffsets.first().y)
            arcOffsets.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(arcPath, LuminousEmerald.copy(alpha = 0.9f), style = Stroke(width = 4.2f, cap = StrokeCap.Round))

        // Traveling Golden Energy Orb along 3D arc
        val orbIdx = (((timeSec * 0.45f) % 1f) * steps).toInt().coerceIn(0, steps)
        drawCircle(BrassGold.copy(alpha = 0.45f), 11f, arcOffsets[orbIdx])
        drawCircle(PureWhite, 5.5f, arcOffsets[orbIdx])
    }

    // Floating 3D Diamond Beacons over every Landmark
    landmarks.forEach { lm ->
        val isActive = lm.id == activeLandmark.id
        val bob = sin(timeSec * 2.8f + lm.x) * 0.14f
        val pos = transformPoint(Vec3(lm.x, lm.beaconY + bob, lm.z)).first
        val baseR = if (isActive) 8.5f else 5f
        if (isActive) {
            drawCircle(lm.accentColor.copy(alpha = 0.32f), 17f, pos)
        }
        drawCircle(PureWhite, baseR + 2f, pos)
        drawCircle(lm.accentColor, baseR, pos)
    }
}
