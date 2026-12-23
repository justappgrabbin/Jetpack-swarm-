package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.swarm.AddressRecipeEngine
import com.example.core.swarm.HexaMorphEngine
import com.example.core.swarm.MaterializedBuild
import com.example.core.swarm.MorphKind
import com.example.core.swarm.MorphLabState
import com.example.core.swarm.OrganismPurpose
import com.example.core.swarm.PieceKind
import com.example.core.swarm.SurfacePiece
import com.example.core.swarm.SwarmVal
import com.example.core.swarm.VirtualFood
import com.example.ui.OrganismUiState
import com.example.ui.PaletteVariant
import com.example.ui.RecipeEntryUi
import com.example.ui.RecipeVaultState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.MintAccent
import com.example.ui.theme.VioletAccent
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

@Composable
fun OrganismBodyPanel(
    state: OrganismUiState,
    compactHeight: Boolean = false,
    onTouchBody: (Double) -> Unit,
    onClearTouch: () -> Unit,
) {
    val snap = state.snapshot
    val paletteColors = when (state.palette) {
        PaletteVariant.CORAL -> listOf(Color(0xFFFF7CAA), Color(0xFF91E8FF), Color(0xFFFFD6AE), Color(0xFF9D92FF))
        PaletteVariant.NEBULA -> listOf(Color(0xFF8ADFFF), Color(0xFFB6A6FF), Color(0xFF54F6DC), Color(0xFFE5BEFC))
        PaletteVariant.FOREST -> listOf(Color(0xFFFFB45E), Color(0xFFA6EFFF), Color(0xFF94FDAA), Color(0xFFF9ECC0))
    }
    var animTime by remember { mutableFloatStateOf(0f) }
    val smoothPoints = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(32L)
            animTime += 0.032f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compactHeight) 240.dp else 310.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1D2B4A), Color(0xFF070913)),
                )
            )
            .semantics {
                contentDescription = "Interactive 2D projection of the Synthia swarm organism body. Tap or drag to sense touch."
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onTouchBody(0.65)
                        tryAwaitRelease()
                        onClearTouch()
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { onTouchBody(0.75) },
                    onDrag = { _, _ -> onTouchBody(0.75) },
                    onDragEnd = { onClearTouch() },
                    onDragCancel = { onClearTouch() },
                )
            }
            .testTag("organism_body_canvas"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val scale = min(w / 380f, h / 430f)
            val cx = w * 0.5f
            val cy = h * 0.49f
            val growth = 1f + min(0.52f, snap.tissue.toFloat() / 22f)
            val breathe = sin(animTime * 1.7f) * 2.2f

            fun tx(px: Float): Float = cx + px * scale
            fun ty(py: Float): Float = cy + py * scale

            val layers = 7
            for (k in layers - 1 downTo 0) {
                val z = k.toFloat() / layers
                val spread = 1f + z * 0.16f
                val yOff = breathe * z
                val path = Path().apply {
                    moveTo(tx(-18f * spread), ty(-72f + yOff))
                    cubicTo(tx(-33f * spread), ty(-91f + yOff), tx(-51f * spread), ty(-113f + yOff), tx(-38f * spread), ty(-145f + yOff))
                    cubicTo(tx(-25f * spread), ty(-181f + yOff), tx(20f * spread), ty(-183f + yOff), tx(39f * spread), ty(-146f + yOff))
                    cubicTo(tx(53f * spread), ty(-116f + yOff), tx(35f * spread), ty(-90f + yOff), tx(19f * spread), ty(-72f + yOff))
                    cubicTo(tx((53f + z * 14f) * growth * spread), ty(-58f + yOff), tx(82f * growth * spread), ty(-39f + yOff), tx(68f * growth * spread), ty(3f + yOff))
                    cubicTo(tx(63f * growth * spread), ty(48f + yOff), tx(53f * growth * spread), ty(70f + yOff), tx(77f * growth * spread), ty(122f + yOff))
                    cubicTo(tx(31f * growth * spread), ty(145f + yOff), tx(-15f * growth * spread), ty(158f + yOff), tx(-79f * growth * spread), ty(119f + yOff))
                    cubicTo(tx(-48f * growth * spread), ty(70f + yOff), tx(-61f * growth * spread), ty(34f + yOff), tx(-73f * growth * spread), ty(-1f + yOff))
                    cubicTo(tx(-85f * growth * spread), ty(-41f + yOff), tx(-54f * growth * spread), ty(-58f + yOff), tx(-18f * spread), ty(-72f + yOff))
                    close()
                }
                drawPath(
                    path = path,
                    color = paletteColors[k % 4].copy(alpha = 0.14f + 0.06f * (1f - z)),
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }

            for (k in 0 until 24) {
                val a = (k / 24f) * 2f * PI.toFloat()
                val sx = cos(a) * 35f
                val sy = -138f + sin(a) * 28f
                val drift = sin(animTime * 1.25f + k * 0.71f) * 9f
                val curl = cos(animTime * 0.6f + k) * 10f
                val strand = Path().apply {
                    moveTo(tx(sx), ty(sy))
                    cubicTo(
                        tx(cos(a) * 56f), ty(-170f + sin(a) * 52f),
                        tx(cos(a) * 90f + drift), ty(-154f + sin(a) * 64f),
                        tx(cos(a) * 112f + drift), ty(-137f + sin(a) * 64f + curl),
                    )
                }
                drawPath(
                    path = strand,
                    color = paletteColors[k % 4].copy(alpha = 0.28f),
                    style = Stroke(width = 0.9.dp.toPx()),
                )
            }

            val activeIds = snap.lastStep?.executions?.filter { it.requested || it.practiced }?.map { it.id }?.toSet().orEmpty()
            state.units.forEach { u ->
                val q = u.x / 400f - 0.5f
                val r = u.y / 400f
                val head = r < 0.25f
                val targetY = if (head) -164f + r * 240f else -83f + (r - 0.25f) * 250f
                val widthSpan = if (head) 48f else (sin(((r - 0.25f) / 0.75f) * PI).toFloat() * 64f + 20f).coerceAtLeast(24f) * growth
                val targetX = q * 2f * widthSpan
                val prev = smoothPoints[u.id] ?: (targetX to targetY)
                smoothPoints[u.id] = (prev.first + (targetX - prev.first) * 0.16f) to (prev.second + (targetY - prev.second) * 0.16f)
            }

            state.bonds.forEach { (idA, idB) ->
                val a = smoothPoints[idA] ?: return@forEach
                val b = smoothPoints[idB] ?: return@forEach
                val isHot = idA in activeIds || idB in activeIds
                val bondPath = Path().apply {
                    moveTo(tx(a.first), ty(a.second))
                    quadraticTo(
                        tx((a.first + b.first) * 0.5f + sin(animTime + idA) * 8f),
                        ty((a.second + b.second) * 0.5f),
                        tx(b.first),
                        ty(b.second),
                    )
                }
                drawPath(
                    path = bondPath,
                    color = paletteColors[1].copy(alpha = if (isHot) 0.75f else 0.28f),
                    style = Stroke(width = if (isHot) 1.6.dp.toPx() else 0.9.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            val dimIndex = mapOf("Movement" to 0, "Evolution" to 1, "Being" to 2, "Design" to 3, "Space" to 1)
            state.units.forEach { u ->
                val pt = smoothPoints[u.id] ?: return@forEach
                val col = paletteColors[dimIndex[u.address.dimension.label] ?: 0]
                val active = u.id in activeIds
                val tissue = (state.unitTissue[u.id] ?: 0.0).toFloat()
                val rad = (2.5f + tissue * 3f + if (active) 2.2f else 0f) * scale
                if (active) {
                    drawCircle(
                        color = col.copy(alpha = 0.25f),
                        radius = rad * 2.1f,
                        center = Offset(tx(pt.first), ty(pt.second)),
                    )
                }
                drawCircle(
                    color = col.copy(alpha = if (active) 0.98f else 0.60f),
                    radius = rad,
                    center = Offset(tx(pt.first), ty(pt.second)),
                )
            }

            snap.voice?.let { v ->
                if (snap.tick - v.tick < 6) {
                    val frac = ((snap.tick - v.tick) + (animTime * 2f) % 1f) / 6f
                    drawCircle(
                        color = paletteColors[0].copy(alpha = (0.5f * (1f - frac)).coerceIn(0f, 1f)),
                        radius = (14f + frac * 70f) * scale,
                        center = Offset(tx(0f), ty(-77f)),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PillBadge("${if (state.running) "LIVE" else "PAUSED"} · T${snap.tick}")
            PillBadge("◇ ${snap.bits.joinToString("")} · ${snap.feeling.name}")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${snap.bondCount} bonds · ${snap.grownTools.size} grown tools",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Tap/drag to sense",
                style = MaterialTheme.typography.labelSmall,
                color = CyanAccent,
            )
        }
    }
}

@Composable
private fun PillBadge(text: String) {
    Surface(
        color = Color(0xBD07111E),
        shape = CircleShape,
        border = BorderStroke(1.dp, Color(0xFF365B6B)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF95EADF),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PurposeDirectivePanel(
    state: OrganismUiState,
    onSetPurpose: (OrganismPurpose, String) -> Unit,
) {
    val snap = state.snapshot
    var customPurposeInput by rememberSaveable(snap.customPurposeNote) { mutableStateOf(snap.customPurposeNote) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = snap.purpose.goalSummary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OrganismPurpose.entries.forEach { p ->
                FilterChip(
                    selected = snap.purpose == p,
                    onClick = { onSetPurpose(p, customPurposeInput) },
                    label = { Text(p.title, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("purpose_${p.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = CyanAccent,
                    ),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = customPurposeInput,
                onValueChange = { customPurposeInput = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_purpose_input"),
                singleLine = true,
                label = { Text("Custom purpose directive") },
            )
            Button(
                onClick = { onSetPurpose(snap.purpose, customPurposeInput) },
                modifier = Modifier.testTag("apply_purpose_button"),
            ) {
                Text("Align")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricChip("Reserve", "%.1f".format(snap.reserve), Modifier.weight(1f))
            MetricChip("Tissue", "%.1f".format(snap.tissue), Modifier.weight(1f))
            MetricChip("Units", "${snap.unitCount}", Modifier.weight(1f))
            MetricChip("Pressure", "${(snap.pressure * 100).toInt()}%", Modifier.weight(1f))
        }
        LinearProgressIndicator(
            progress = { snap.pressure.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = VioletAccent,
            trackColor = Color(0xFF26304B),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Movement", "Being", "Evolution", "Design").forEach { dim ->
                val pct = ((snap.dimActivation[dim] ?: 0f) * 100).toInt()
                Column(modifier = Modifier.weight(1f)) {
                    Text(dim, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$pct%", style = MaterialTheme.typography.titleSmall, color = CyanAccent)
                }
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color(0xFF0C1523),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFF243450)),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, color = Color(0xFFC9F4FF))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SurfacePiecesPanel(
    state: OrganismUiState,
    onPressPiece: (String) -> Unit,
    onTeachButtons: () -> Unit,
) {
    val snap = state.snapshot
    val lesson = state.buttonLesson
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            color = Color(0xFF0A1424),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Button Profile: FOLLOWS(handles-click) -> EXPRESSES -> CONTAINS",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent,
                        )
                        if (lesson != null) {
                            Text(
                                text = "${lesson.liveCount} live wired · ${lesson.deadCount} dead/gap",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lesson.deadCount == 0 && lesson.liveCount > 0) MintAccent else AmberAccent,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onTeachButtons,
                        modifier = Modifier.testTag("teach_buttons_button"),
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Teach Buttons", maxLines = 1)
                    }
                }
            }
        }
        if (snap.surfacePieces.isEmpty()) {
            Text(
                text = "Tap 'Teach Buttons' above or feed/step the Swarm to bond units into clickable BUTTON pieces.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                snap.surfacePieces.forEach { piece ->
                    SurfacePieceChipCard(piece = piece, onPress = { onPressPiece(piece.key) })
                }
            }
        }
        if (state.lastPieceOutput.isNotBlank()) {
            Surface(
                color = Color(0xFF0C1523),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Executed: ${state.lastPieceOutput}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MintAccent,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
        if (snap.grownTools.isNotEmpty()) {
            Text(
                text = "Grown composite tools: ${snap.grownTools.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = VioletAccent,
            )
        }
    }
}

@Composable
private fun SurfacePieceChipCard(piece: SurfacePiece, onPress: () -> Unit) {
    val accent = Color(piece.colorHex)
    val isButton = piece.kind == PieceKind.BUTTON
    Surface(
        onClick = onPress,
        shape = RoundedCornerShape(piece.cornerRadiusDp.dp),
        color = if (isButton) accent.copy(alpha = 0.16f) else Color(0xFF131B2F),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isButton) 0.9f else 0.55f)),
        modifier = Modifier.testTag("surface_piece_${piece.key}"),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .widthIn(min = 110.dp, max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "${piece.kind.label.uppercase()} · G${piece.address.gate}.${piece.address.line}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Text(
                text = piece.toolName ?: "cluster",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            when (val v = piece.value) {
                is SwarmVal.Numbers -> {
                    Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
                        val nums = v.v.take(16)
                        val maxAbs = nums.maxOfOrNull { abs(it) }?.coerceAtLeast(1.0) ?: 1.0
                        nums.forEachIndexed { i, x ->
                            val cx = (i.toFloat() / nums.size.coerceAtLeast(1)) * size.width + 4f
                            val cy = size.height * 0.5f - ((x / maxAbs).toFloat() * (size.height * 0.38f))
                            drawCircle(color = accent, radius = 3.dp.toPx(), center = Offset(cx, cy))
                        }
                    }
                }
                else -> {
                    Text(
                        text = v?.summary(38) ?: "awaiting input",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun NutrientMetabolismPanel(
    state: OrganismUiState,
    onFeed: (String) -> Unit,
    onRest: () -> Unit,
    onFeedback: (Double) -> Unit,
) {
    val snap = state.snapshot
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VirtualFood.entries.forEach { food ->
                OutlinedButton(
                    onClick = { onFeed(food.id) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("feed_${food.id}"),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(food.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        Text("${food.energy.toInt()}u", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = onRest, modifier = Modifier.weight(1f).testTag("rest_button")) {
                Icon(Icons.Default.Spa, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Rest", maxLines = 1)
            }
            OutlinedButton(
                onClick = { onFeedback(0.25) },
                modifier = Modifier.weight(1f).testTag("resonate_button"),
            ) {
                Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Resonate", maxLines = 1)
            }
            OutlinedButton(
                onClick = { onFeedback(-0.35) },
                modifier = Modifier.weight(1f).testTag("dissonance_button"),
            ) {
                Icon(Icons.Default.ThumbDown, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Dissonance", maxLines = 1)
            }
        }
        Text(
            text = "Accounting: ${"%.1f".format(snap.intake)} in = ${"%.1f".format(snap.reserve)} reserve + ${"%.1f".format(snap.tissue)} tissue + ${"%.1f".format(snap.spent)} spent + ${"%.1f".format(snap.waste)} excess",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThroatDirectivePanel(
    state: OrganismUiState,
    onSpeak: (String, String) -> Unit,
    onManifest: () -> Unit,
    onUndo: () -> Unit,
    onSceneToneChange: (Float) -> Unit,
    onToggleAutoManifest: () -> Unit,
    onToggleHum: () -> Unit,
    onToggleSpeech: () -> Unit,
) {
    val snap = state.snapshot
    var wordsInput by rememberSaveable { mutableStateOf("") }
    var voiceMode by rememberSaveable { mutableStateOf("build") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            color = Color(0xFF0C1523),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = snap.voice?.let { "${it.source}: ${it.text}" } ?: "No utterance yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = VioletAccent,
                modifier = Modifier.padding(10.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("build" to "Build", "respond" to "Respond", "fix" to "Fix").forEach { (id, label) ->
                FilterChip(
                    selected = voiceMode == id,
                    onClick = { voiceMode = id },
                    label = { Text(label) },
                    modifier = Modifier.testTag("voice_mode_$id"),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = wordsInput,
                onValueChange = { wordsInput = it },
                modifier = Modifier.weight(1f).testTag("throat_input"),
                placeholder = { Text(stringResource(R.string.hint_utterance)) },
                singleLine = true,
            )
            Button(
                onClick = {
                    val payload = wordsInput.trim().ifEmpty { snap.purpose.directiveHint }
                    onSpeak(payload, voiceMode)
                    wordsInput = ""
                },
                modifier = Modifier.testTag("speak_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Speak directive", modifier = Modifier.size(18.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = onManifest, modifier = Modifier.weight(1f).testTag("manifest_button")) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_manifest), maxLines = 1)
            }
            OutlinedButton(onClick = onUndo, modifier = Modifier.weight(1f).testTag("undo_button")) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_undo), maxLines = 1)
            }
        }
        Column {
            Text(
                text = "Scene tone bias: ${"%.2f".format(state.sceneTone)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = state.sceneTone,
                onValueChange = onSceneToneChange,
                valueRange = -1f..1f,
                modifier = Modifier.testTag("scene_tone_slider"),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = state.humOn,
                onClick = onToggleHum,
                label = { Text("Harmonic hum") },
                leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("hum_toggle"),
            )
            FilterChip(
                selected = state.speechOn,
                onClick = onToggleSpeech,
                label = { Text("Device TTS") },
                leadingIcon = { Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("speech_toggle"),
            )
            FilterChip(
                selected = state.autoManifestOnPressure,
                onClick = onToggleAutoManifest,
                label = { Text("Auto-manifest") },
                modifier = Modifier.testTag("auto_manifest_toggle"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnvSensesPanel(
    state: OrganismUiState,
    onToggleAccel: () -> Unit,
    onToggleLight: () -> Unit,
    onChemicalPulse: () -> Unit,
    onCyclePalette: () -> Unit,
) {
    val snap = state.snapshot
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = state.accelOn,
                onClick = onToggleAccel,
                label = { Text(stringResource(R.string.action_imu_toggle)) },
                leadingIcon = { Icon(Icons.Default.Sensors, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("imu_toggle"),
            )
            FilterChip(
                selected = state.lightOn,
                onClick = onToggleLight,
                label = { Text(stringResource(R.string.action_light_toggle)) },
                leadingIcon = { Icon(Icons.Default.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("light_toggle"),
            )
            OutlinedButton(onClick = onChemicalPulse, modifier = Modifier.testTag("chem_pulse_button")) {
                Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_chem_pulse))
            }
            OutlinedButton(onClick = onCyclePalette, modifier = Modifier.testTag("palette_cycle_button")) {
                Text("Palette: ${state.palette.label}")
            }
        }
        Text(
            text = if (snap.senses.isEmpty()) {
                "No active sensor readings. Tap/drag the organism body or toggle IMU/Light."
            } else {
                snap.senses.entries.joinToString(" · ") { (k, v) ->
                    "${k.label}: ${"%.2f".format(v.value)} [${v.source}]"
                }
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FileVaultPanel(
    vaultState: RecipeVaultState,
    onIngestFileClick: () -> Unit,
    onIngestTextArtifact: (String, String) -> Unit,
    onPurgeAllToLowSpace: () -> Unit,
    onPurgeRecipePayload: (String) -> Unit,
    onMaterializeRecipe: (String) -> Unit,
    onDeleteRecipe: (String) -> Unit,
) {
    var showSnippetIngestor by rememberSaveable { mutableStateOf(false) }
    var snippetTitle by rememberSaveable { mutableStateOf("") }
    var snippetBody by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = vaultState.vaultStatus,
            style = MaterialTheme.typography.bodySmall,
            color = if (vaultState.lowSpaceModeActive) AmberAccent else CyanAccent,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = onIngestFileClick, modifier = Modifier.testTag("ingest_file_button")) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ingest File")
            }
            OutlinedButton(
                onClick = { showSnippetIngestor = !showSnippetIngestor },
                modifier = Modifier.testTag("toggle_snippet_ingestor_button"),
            ) {
                Text(if (showSnippetIngestor) "Hide Spec Input" else "Ingest Text/Spec")
            }
            OutlinedButton(
                onClick = onPurgeAllToLowSpace,
                modifier = Modifier.testTag("purge_low_space_button"),
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Purge Until Needed")
            }
        }

        AnimatedVisibility(visible = showSnippetIngestor) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = snippetTitle,
                    onValueChange = { snippetTitle = it },
                    label = { Text("Artifact / Build Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("snippet_title_input"),
                )
                OutlinedTextField(
                    value = snippetBody,
                    onValueChange = { snippetBody = it },
                    label = { Text("Paste source, rules, or component spec") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("snippet_body_input"),
                )
                Button(
                    onClick = {
                        if (snippetBody.isNotBlank()) {
                            onIngestTextArtifact(snippetTitle, snippetBody)
                            snippetTitle = ""
                            snippetBody = ""
                            showSnippetIngestor = false
                        }
                    },
                    modifier = Modifier.testTag("submit_snippet_button"),
                ) {
                    Text("Assign Ontological Address & Save Recipe")
                }
            }
        }

        vaultState.entries.forEach { entry ->
            AddressRecipeCardItem(
                entry = entry,
                isActiveBuild = vaultState.activeBuild?.recipe?.id == entry.recipe.id,
                onMaterialize = { onMaterializeRecipe(entry.recipe.id) },
                onPurgePayload = { onPurgeRecipePayload(entry.recipe.id) },
                onDelete = { onDeleteRecipe(entry.recipe.id) },
            )
        }
    }
}

@Composable
fun AddressRecipeCardItem(
    entry: RecipeEntryUi,
    isActiveBuild: Boolean,
    onMaterialize: () -> Unit,
    onPurgePayload: () -> Unit,
    onDelete: () -> Unit,
) {
    val r = entry.recipe
    val badgeColor = if (entry.isDormant) AmberAccent else MintAccent
    Surface(
        color = if (isActiveBuild) Color(0xFF102432) else Color(0xFF0B111E),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isActiveBuild) CyanAccent else badgeColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${r.title} (${r.sourceKind})", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${r.packedAddressHex} · ${r.compactCode}", style = MaterialTheme.typography.labelSmall, color = CyanAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = badgeColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = if (entry.isDormant) "DORMANT" else "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_recipe_${r.id}")) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete recipe ${r.title}", modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(
                text = "SHA ${r.sha256.take(12)} · Payload ${r.originalBytes}B -> Recipe ${entry.recipeBytes}B · Chain: ${r.primitiveChain.joinToString(">")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Components: ${r.componentSpecs.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = VioletAccent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onMaterialize, modifier = Modifier.weight(1f).testTag("materialize_recipe_${r.id}")) {
                    Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (entry.isDormant) "Materialize via Swarm" else "Rebuild on Swarm", maxLines = 1)
                }
                if (entry.hasCachedPayload) {
                    OutlinedButton(onClick = onPurgePayload, modifier = Modifier.testTag("purge_recipe_${r.id}")) {
                        Text("Purge Payload", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun MaterializedUserBuildPanel(
    build: MaterializedBuild,
    onPurge: () -> Unit,
) {
    val r = build.recipe
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Address ${r.packedAddressHex} (${r.compactCode}) · SHA ${r.sha256.take(12)}",
            style = MaterialTheme.typography.labelMedium,
            color = MintAccent,
        )
        Text(
            text = "Components: ${build.componentSummary}",
            style = MaterialTheme.typography.bodySmall,
            color = CyanAccent,
        )
        Text(
            text = "Connections: ${build.connectionGraphSummary}",
            style = MaterialTheme.typography.labelSmall,
            color = VioletAccent,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Canvas(
                modifier = Modifier
                    .size(72.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .semantics { contentDescription = "Walsh spectral fingerprint for ${r.title}" },
            ) {
                val cw = size.width / 8f
                val ch = size.height / 8f
                for (y in 0 until 8) {
                    for (x in 0 until 8) {
                        val v = (build.reconstructedBlock[y][x] / 255.0).toFloat().coerceIn(0f, 1f)
                        drawRect(
                            color = Color(v * 0.45f, v * 0.9f, v * 0.85f),
                            topLeft = Offset(x * cw, y * ch),
                            size = Size(cw - 0.5f, ch - 0.5f),
                        )
                    }
                }
            }
            Text(
                text = build.synthesizedCodePreview,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedButton(onClick = onPurge, modifier = Modifier.testTag("evict_active_build_button")) {
            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Delete Payload (Keep ${r.estimatedCompactBytes()}B Recipe)")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MorphLabPanel(
    state: MorphLabState,
    onTapCanvas: (Float, Float) -> Unit,
    onStepAutomaton: (String) -> Unit,
    onStepAll: () -> Unit,
    onSeedCluster: () -> Unit,
    onTeachButton: () -> Unit,
    onClear: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.25f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A0C10))
                .semantics {
                    contentDescription = "HexaSwarm morphable canvas. Tap empty space to seed primitive units, or tap a cluster to morph it into a control automaton."
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val nx = (offset.x / size.width).coerceIn(0f, 1f)
                        val ny = (offset.y / size.height).coerceIn(0f, 1f)
                        onTapCanvas(nx, ny)
                    }
                }
                .testTag("morph_canvas"),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                for (i in state.units.indices) {
                    val u = state.units[i]
                    for (j in i + 1 until state.units.size) {
                        val v = state.units[j]
                        if (hypot(u.x - v.x, u.y - v.y) < 0.13f) {
                            drawLine(
                                color = CyanAccent.copy(alpha = 0.22f),
                                start = Offset(u.x * w, u.y * h),
                                end = Offset(v.x * w, v.y * h),
                                strokeWidth = 1.2.dp.toPx(),
                            )
                        }
                    }
                }
                state.automata.forEach { auto ->
                    val ringColor = when (auto.kind) {
                        MorphKind.TOGGLE -> CyanAccent
                        MorphKind.COUNTER -> VioletAccent
                        MorphKind.FSM -> AmberAccent
                    }
                    val center = Offset(auto.cx * w, auto.cy * h)
                    drawCircle(color = ringColor.copy(alpha = 0.14f), radius = 26.dp.toPx(), center = center)
                    drawCircle(color = ringColor, radius = 22.dp.toPx(), center = center, style = Stroke(width = 1.8.dp.toPx()))
                }
                state.units.forEach { u ->
                    drawCircle(
                        color = if (u.isControl) CyanAccent else Color(0xFF6B7FA3),
                        radius = if (u.isControl) 5.dp.toPx() else 3.8.dp.toPx(),
                        center = Offset(u.x * w, u.y * h),
                    )
                }
            }
            Surface(
                color = Color(0xBB070B14),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
            ) {
                Text(
                    text = "units: ${state.units.size} · automata: ${state.automata.size} · ${state.lastEvent}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = onTeachButton, modifier = Modifier.testTag("morph_teach_button")) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Morph Button", maxLines = 1)
            }
            OutlinedButton(onClick = onSeedCluster, modifier = Modifier.testTag("morph_seed_button")) {
                Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Seed", maxLines = 1)
            }
            Button(
                onClick = onStepAll,
                enabled = state.automata.isNotEmpty(),
                modifier = Modifier.testTag("morph_step_all_button"),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Step All", maxLines = 1)
            }
            OutlinedButton(onClick = onClear, modifier = Modifier.testTag("morph_clear_button")) {
                Icon(Icons.Default.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Clear", maxLines = 1)
            }
        }
        state.automata.forEach { auto ->
            val accent = when (auto.kind) {
                MorphKind.TOGGLE -> CyanAccent
                MorphKind.COUNTER -> VioletAccent
                MorphKind.FSM -> AmberAccent
            }
            Card(
                onClick = { onStepAutomaton(auto.id) },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1523)),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth().testTag("automaton_card_${auto.id}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${auto.label} · ${auto.kind.label.uppercase()} (LIVE WIRED)", style = MaterialTheme.typography.titleSmall, color = accent)
                        Text("FOLLOWS:handles-click -> [${auto.primitivesSummary}] · ${auto.unitCount} units", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("STATE ${auto.state}", style = MaterialTheme.typography.titleMedium, color = MintAccent)
                }
            }
        }
    }
}
