package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Explore
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import com.example.core.autocode.MechanicRule
import com.example.core.ontology.HdCenter
import com.example.core.semantic.DocumentIngestor
import com.example.core.swarm.HexCodecEngine
import com.example.core.swarm.HexTernary
import com.example.core.swarm.SwarmDeckState
import com.example.core.world.PropKind
import kotlin.math.cos
import kotlin.math.sin
import com.example.data.CodexEvaluationEntity
import com.example.ui.CodexUiState
import com.example.ui.HexCodecUiState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MintAccent
import com.example.ui.theme.VioletAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HexAddressPanel(
    state: HexCodecUiState,
    onUpdateAddress: (Int, Int, Int, Int, Int) -> Unit,
    onStepAddress: (Long) -> Unit,
) {
    val addr = HexCodecEngine.HexAddress(
        dimension = state.dimensionIdx,
        planet = state.planetIdx,
        house = state.house,
        second = state.second,
        position = state.positionArcSec,
    )
    val packed = addr.pack()
    val readings = addr.readings()
    val hexagrams = addr.asHexagrams()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "0x" + packed.toString(16).uppercase().padStart(9, '0') + " ($packed)",
                style = MaterialTheme.typography.labelMedium,
                color = CyanAccent,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onStepAddress(1L) }, modifier = Modifier.testTag("step_address_1_button")) { Text("+1") }
                Button(onClick = { onStepAddress(1080L) }, modifier = Modifier.testTag("step_address_gate_button")) { Text("+1080") }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HexCodecEngine.DIMENSIONS.forEachIndexed { idx, dim ->
                FilterChip(
                    selected = state.dimensionIdx == idx,
                    onClick = { onUpdateAddress(idx, state.planetIdx, state.house, state.second, state.positionArcSec) },
                    label = { Text(dim, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("hex_dim_$idx"),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepperTile(
                label = "Planet",
                value = readings.planet,
                onMinus = { onUpdateAddress(state.dimensionIdx, (state.planetIdx + 12) % 13, state.house, state.second, state.positionArcSec) },
                onPlus = { onUpdateAddress(state.dimensionIdx, (state.planetIdx + 1) % 13, state.house, state.second, state.positionArcSec) },
                tag = "hex_planet",
                modifier = Modifier.weight(1f),
            )
            StepperTile(
                label = "House",
                value = "H${readings.house}",
                onMinus = { onUpdateAddress(state.dimensionIdx, state.planetIdx, if (state.house <= 1) 12 else state.house - 1, state.second, state.positionArcSec) },
                onPlus = { onUpdateAddress(state.dimensionIdx, state.planetIdx, (state.house % 12) + 1, state.second, state.positionArcSec) },
                tag = "hex_house",
                modifier = Modifier.weight(1f),
            )
        }
        Surface(color = Color(0xFF0C1523), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${readings.dimension} · ${readings.planet} · ${readings.zodiac} ${readings.degree}°${readings.minute}'${readings.arcSecond}\" · H${readings.house} · Gate ${readings.wheelSlot}.${readings.line}.${readings.color}.${readings.tone}.${readings.base}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintAccent,
                )
                Text("Hexagram Lanes: ${hexagrams.joinToString(" | ") { h -> "H$h" }}", style = MaterialTheme.typography.labelSmall, color = VioletAccent)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalshCodecPanel(
    state: HexCodecUiState,
    onSelectPreset: (String) -> Unit,
    onToggleBlockCell: (Int, Int) -> Unit,
    onSelectTier: (HexCodecEngine.CodecTier) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (state.psnrDb.isInfinite()) "PSNR ∞ dB · ${state.selectedPreset}" else "PSNR ${"%.1f".format(state.psnrDb)} dB · ${state.selectedPreset}",
            style = MaterialTheme.typography.labelMedium,
            color = MintAccent,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Ramp", "Bars", "Checker", "Diagonal", "Spiral").forEach { preset ->
                FilterChip(
                    selected = state.selectedPreset == preset,
                    onClick = { onSelectPreset(preset) },
                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("block_preset_${preset.lowercase()}"),
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HexCodecEngine.CodecTier.entries.forEach { t ->
                FilterChip(
                    selected = state.tier == t,
                    onClick = { onSelectTier(t) },
                    label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("codec_tier_${t.name.lowercase()}"),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Original (tap cells)", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    for (y in 0 until 8) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            for (x in 0 until 8) {
                                val v = (state.originalBlock[y][x] / 255.0).toFloat().coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(Color(v * 0.45f, v * 0.85f, v * 0.98f))
                                        .minimumInteractiveComponentSize()
                                        .clickable { onToggleBlockCell(y, x) }
                                        .testTag("block_cell_${y}_$x"),
                                )
                            }
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Decoded (${state.encoded.terms.size} terms)", style = MaterialTheme.typography.labelSmall, color = VioletAccent)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                        .semantics { contentDescription = "Decoded 8 by 8 Walsh Hadamard spectral reconstruction" },
                ) {
                    val cw = size.width / 8f
                    val ch = size.height / 8f
                    for (y in 0 until 8) {
                        for (x in 0 until 8) {
                            val v = (state.decodedBlock[y][x] / 255.0).toFloat().coerceIn(0f, 1f)
                            drawRect(
                                color = Color(v * 0.82f, v * 0.62f, v * 0.98f),
                                topLeft = Offset(x * cw, y * ch),
                                size = Size(cw - 1f, ch - 1f),
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = "DC Fill=${"%.0f".format(state.encoded.fill)} · Terms: ${
                state.encoded.terms.joinToString(", ") { (h, lv) -> "H$h($lv)" }.ifEmpty { "DC only" }
            }",
            style = MaterialTheme.typography.labelSmall,
            color = AmberAccent,
        )
    }
}

@Composable
fun TernaryTemporalPanel(
    state: HexCodecUiState,
    onSetTrits: (Int, Int) -> Unit,
    onFireTemporalGate: (String) -> Unit,
    onResetTemporalGate: () -> Unit,
) {
    val negA = HexTernary.neg(state.tritA)
    val andV = HexTernary.and(state.tritA, state.tritB)
    val orV = HexTernary.or(state.tritA, state.tritB)
    val impV = HexTernary.imp(state.tritA, state.tritB)
    val mulV = HexTernary.mul(state.tritA, state.tritB)
    val ha = HexTernary.halfAdd(state.tritA, state.tritB)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Trit A = ${tritText(state.tritA)}", style = MaterialTheme.typography.labelMedium, color = CyanAccent)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(-1, 0, 1).forEach { v ->
                        FilterChip(selected = state.tritA == v, onClick = { onSetTrits(v, state.tritB) }, label = { Text(tritText(v)) }, modifier = Modifier.testTag("trit_a_$v"))
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Trit B = ${tritText(state.tritB)}", style = MaterialTheme.typography.labelMedium, color = VioletAccent)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(-1, 0, 1).forEach { v ->
                        FilterChip(selected = state.tritB == v, onClick = { onSetTrits(state.tritA, v) }, label = { Text(tritText(v)) }, modifier = Modifier.testTag("trit_b_$v"))
                    }
                }
            }
        }
        Surface(color = Color(0xFF0C1523), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "neg=${tritText(negA)} · AND=${tritText(andV)} · OR=${tritText(orV)} · IMP=${tritText(impV)} · MUL=${tritText(mulV)} · halfAdd=(${tritText(ha.sum)}, ${tritText(ha.carry)})",
                style = MaterialTheme.typography.labelSmall,
                color = MintAccent,
                modifier = Modifier.padding(10.dp),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = "TemporalGate: ${state.temporalState} → ${state.temporalOutput ?: "null"} (sites: ${state.temporalSites.joinToString(", ").ifEmpty { "none" }})",
            style = MaterialTheme.typography.labelMedium,
            color = AmberAccent,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onFireTemporalGate("a") }, modifier = Modifier.weight(1f).testTag("temporal_fire_a")) { Text("Fire 'a'") }
            Button(onClick = { onFireTemporalGate("b") }, modifier = Modifier.weight(1f).testTag("temporal_fire_b")) { Text("Fire 'b'") }
            OutlinedButton(onClick = onResetTemporalGate, modifier = Modifier.testTag("temporal_reset")) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset temporal gate", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun BodyGraphPanel(
    state: CodexUiState,
    onUpdateBirthData: (Int, Int, Int, Int) -> Unit,
    onAlignOrganismPurpose: () -> Unit,
) {
    val chart = state.chart
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${chart.type.title} · ${chart.profile} · ${chart.authority.title}",
                style = MaterialTheme.typography.labelMedium,
                color = AmberAccent,
                modifier = Modifier.weight(1f),
            )
            Button(onClick = onAlignOrganismPurpose, modifier = Modifier.testTag("align_organism_button")) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Align")
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StepperTile("Year", "${state.birthYear}", { onUpdateBirthData(state.birthYear - 1, state.birthMonth, state.birthDay, state.birthHour) }, { onUpdateBirthData(state.birthYear + 1, state.birthMonth, state.birthDay, state.birthHour) }, "codex_year", Modifier.weight(1f))
            StepperTile("Month", "${state.birthMonth}", { onUpdateBirthData(state.birthYear, state.birthMonth - 1, state.birthDay, state.birthHour) }, { onUpdateBirthData(state.birthYear, state.birthMonth + 1, state.birthDay, state.birthHour) }, "codex_month", Modifier.weight(1f))
            StepperTile("Day", "${state.birthDay}", { onUpdateBirthData(state.birthYear, state.birthMonth, state.birthDay - 1, state.birthHour) }, { onUpdateBirthData(state.birthYear, state.birthMonth, state.birthDay + 1, state.birthHour) }, "codex_day", Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val coords = mapOf(
                HdCenter.HEAD to Offset(0.50f, 0.08f),
                HdCenter.AJNA to Offset(0.50f, 0.22f),
                HdCenter.THROAT to Offset(0.50f, 0.37f),
                HdCenter.G_CENTER to Offset(0.50f, 0.54f),
                HdCenter.HEART to Offset(0.75f, 0.57f),
                HdCenter.SPLENIC to Offset(0.18f, 0.72f),
                HdCenter.SOLAR_PLEXUS to Offset(0.82f, 0.72f),
                HdCenter.SACRAL to Offset(0.50f, 0.76f),
                HdCenter.ROOT to Offset(0.50f, 0.91f),
            )
            Canvas(
                modifier = Modifier
                    .size(125.dp, 175.dp)
                    .background(Color(0xFF090E1A), RoundedCornerShape(12.dp))
                    .semantics { contentDescription = "Human Design 9-center BodyGraph showing defined centers and active channels." },
            ) {
                val w = size.width
                val h = size.height
                chart.activeChannels.forEach { ch ->
                    val p1 = coords[ch.centerA] ?: return@forEach
                    val p2 = coords[ch.centerB] ?: return@forEach
                    drawLine(CyanAccent.copy(alpha = 0.75f), Offset(p1.x * w, p1.y * h), Offset(p2.x * w, p2.y * h), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                coords.forEach { (center, pt) ->
                    val isDef = center in chart.definedCenters
                    val pos = Offset(pt.x * w, pt.y * h)
                    drawCircle(color = if (isDef) AmberAccent else Color(0xFF1F2B42), radius = 8.dp.toPx(), center = pos)
                    drawCircle(color = if (isDef) CyanAccent else Color(0xFF4F6285), radius = 8.dp.toPx(), center = pos, style = Stroke(width = 1.2.dp.toPx()))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Strategy: ${chart.type.strategy}", style = MaterialTheme.typography.bodySmall)
                Text("Cross: ${chart.incarnationCross}", style = MaterialTheme.typography.labelSmall, color = VioletAccent)
                Text("Definition: ${chart.definition.label}", style = MaterialTheme.typography.labelSmall, color = MintAccent)
                Text("Address: ${chart.primaryAddress.compactCode}", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                Text("Variables: ${chart.variables.arrowNotation}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AtoHebbianPanel(
    state: CodexUiState,
    onReinforceNetwork: (Int, Float) -> Unit,
) {
    val infra = state.swarmInfra
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(infra.resonanceWeightsSummary, style = MaterialTheme.typography.labelMedium, color = MintAccent)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Humor", "Diplomacy", "Boldness", "Inquiry").forEachIndexed { idx, label ->
                OutlinedButton(onClick = { onReinforceNetwork(idx, 0.25f) }, modifier = Modifier.testTag("reinforce_${label.lowercase()}_plus")) {
                    Text("+ $label", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        infra.synthesizedTools.forEach { tool ->
            Surface(color = Color(0xFF0C1523), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("${tool.name} · ${tool.address.compactCode}", style = MaterialTheme.typography.labelMedium, color = AmberAccent)
                    Text(tool.effectSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun AutoCodeVmPanel(
    state: CodexUiState,
    evaluationHistory: List<CodexEvaluationEntity>,
    onExecuteRule: (MechanicRule) -> Unit,
    onCompileCustomRule: (String) -> Unit,
    onEvaluateAndSave: () -> Unit,
) {
    val vm = state.sandboxState
    var rulePrompt by rememberSaveable { mutableStateOf(state.customRulePrompt) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = rulePrompt,
                onValueChange = { rulePrompt = it },
                label = { Text("Semantic rule intent") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("custom_rule_input"),
            )
            Button(onClick = { onCompileCustomRule(rulePrompt) }, modifier = Modifier.testTag("compile_rule_button")) { Text("Compile") }
        }
        Surface(color = Color(0xFF0C1523), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "door=${if (vm.doorOpen) "OPEN(${vm.doorAngleDeg.toInt()}°)" else "CLOSED"} · seated=${vm.actorSeated} · lantern=${vm.lanternLit} · pose=${vm.activeMotionTag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent,
                )
                Text(
                    text = "registers: ${vm.registers.entries.joinToString(", ") { "${it.key}=${"%.2f".format(it.value)}" }} · steps=${vm.executionSteps}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintAccent,
                )
            }
        }
        state.rules.forEach { rule ->
            Surface(
                onClick = { onExecuteRule(rule) },
                color = Color(0xFF121C30),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().testTag("mechanic_rule_${rule.id}"),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${rule.name} [${rule.trigger.name}]", style = MaterialTheme.typography.titleSmall, color = AmberAccent)
                    Text(rule.address.compactCode, style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                }
            }
        }
        Button(onClick = onEvaluateAndSave, modifier = Modifier.fillMaxWidth().testTag("evaluate_save_button")) {
            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Evaluate STL Gates (${(state.evaluationReport.overallScore * 100).toInt()}%) & Save to Room")
        }
        state.evaluationReport.mandatoryGates.forEach { g ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(if (g.passed) Icons.Default.CheckCircle else Icons.Default.Warning, contentDescription = null, tint = if (g.passed) MintAccent else ErrorCoral, modifier = Modifier.size(16.dp))
                Text("${g.name}: ${g.detail}", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (evaluationHistory.isNotEmpty()) {
            evaluationHistory.take(3).forEach { entry ->
                Text("Saved: ${entry.universeTitle} ${(entry.overallScore * 100).toInt()}% (${entry.summary})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KleinWorldPanel(
    state: CodexUiState,
    onSelectPreset: (Int) -> Unit,
    onStepWorld: (Float, Float) -> Unit,
) {
    val world = state.worldState
    var cameraYawRad by remember { mutableFloatStateOf(0.45f) }
    var cameraPitchRad by remember { mutableFloatStateOf(0.32f) }
    var showTopDownOverlay by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DocumentIngestor.CURATED_PRESETS.forEachIndexed { idx, (title, _) ->
                FilterChip(
                    selected = state.presetIndex == idx,
                    onClick = { onSelectPreset(idx) },
                    label = { Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    modifier = Modifier.testTag("codex_preset_$idx"),
                )
            }
            FilterChip(
                selected = showTopDownOverlay,
                onClick = { showTopDownOverlay = !showTopDownOverlay },
                label = { Text(if (showTopDownOverlay) "2D Map View" else "3D Perspective", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = { Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("world_view_mode_chip"),
            )
        }

        // Interactive 3D Perspective / Map Canvas driven by WorldGenerator & SkeletonAnimator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.45f)
                .background(Color(0xFF070B15), RoundedCornerShape(12.dp))
                .border(1.dp, CyanAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->
                        cameraYawRad += dragAmount.x * 0.008f
                        cameraPitchRad = (cameraPitchRad + dragAmount.y * 0.005f).coerceIn(0.12f, 0.95f)
                    }
                }
                .testTag("world_3d_viewport"),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = "Interactive 3D perspective projection of Swarm procedural world buildings, props, trees, and articulated characters. Drag to orbit camera." },
            ) {
                val w = size.width
                val h = size.height

                if (showTopDownOverlay) {
                    val px = world.player.x
                    val pz = world.player.z
                    val scale = size.minDimension / 26f
                    val cx = w * 0.5f
                    val cy = h * 0.5f
                    world.buildings.forEach { b ->
                        val bx = cx + (b.x - px) * scale
                        val bz = cy + (b.z - pz) * scale
                        val bw = b.width * scale
                        val bd = b.depth * scale
                        drawRect(color = Color(0xFF283755), topLeft = Offset(bx - bw * 0.5f, bz - bd * 0.5f), size = Size(bw, bd))
                    }
                    world.props.forEach { p ->
                        val rx = cx + (p.x - px) * scale
                        val rz = cy + (p.z - pz) * scale
                        val col = when (p.kind) {
                            PropKind.ASTROLABE_OBELISK -> AmberAccent
                            PropKind.LANTERN_POST -> Color(0xFFFFE082)
                            PropKind.HINGED_DOOR -> CyanAccent
                            PropKind.SITTABLE_CHAIR -> VioletAccent
                        }
                        drawCircle(color = col, radius = 4.dp.toPx(), center = Offset(rx, rz))
                    }
                    world.characters.forEach { ch ->
                        val rx = cx + (ch.x - px) * scale
                        val rz = cy + (ch.z - pz) * scale
                        drawCircle(color = if (ch.isPlayer) MintAccent else ErrorCoral, radius = if (ch.isPlayer) 6.dp.toPx() else 4.5.dp.toPx(), center = Offset(rx, rz))
                    }
                    return@Canvas
                }

                // True 3D perspective projection centered on player!
                val px = world.player.x
                val pz = world.player.z
                val cosYaw = cos(cameraYawRad)
                val sinYaw = sin(cameraYawRad)
                val cosPitch = cos(cameraPitchRad)
                val sinPitch = sin(cameraPitchRad)
                val camDist = 14f
                val camHeight = 3.2f
                val fov = w * 0.85f

                fun project(wx: Float, wy: Float, wz: Float): Offset? {
                    val dx = wx - px
                    val dy = wy - camHeight
                    val dz = wz - pz
                    val rx = dx * cosYaw - dz * sinYaw
                    val rz = dx * sinYaw + dz * cosYaw
                    val py = dy * cosPitch - rz * sinPitch
                    val pzRot = dy * sinPitch + rz * cosPitch + camDist
                    if (pzRot <= 0.6f) return null
                    val sx = w * 0.5f + (rx / pzRot) * fov
                    val sy = h * 0.56f - (py / pzRot) * fov
                    return Offset(sx, sy)
                }

                // Horizon & Perspective Ground Grid
                val horizonY = h * (0.34f + cameraPitchRad * 0.22f)
                drawRect(
                    color = Color(0xFF0E172A),
                    topLeft = Offset.Zero,
                    size = Size(w, horizonY.coerceIn(0f, h)),
                )
                for (gx in -16..16 step 4) {
                    val p0 = project(px + gx, 0f, pz - 16f)
                    val p1 = project(px + gx, 0f, pz + 16f)
                    if (p0 != null && p1 != null) {
                        drawLine(Color(0xFF1A2842), p0, p1, strokeWidth = 1.dp.toPx())
                    }
                    val q0 = project(px - 16f, 0f, pz + gx)
                    val q1 = project(px + 16f, 0f, pz + gx)
                    if (q0 != null && q1 != null) {
                        drawLine(Color(0xFF1A2842), q0, q1, strokeWidth = 1.dp.toPx())
                    }
                }

                // Draw 3D Wireframe + Gable Buildings
                world.buildings.forEach { b ->
                    val hw = b.width * 0.5f
                    val hd = b.depth * 0.5f
                    val bh = 2.8f
                    val roofTop = 4.1f
                    val c = listOf(
                        project(b.x - hw, 0f, b.z - hd),
                        project(b.x + hw, 0f, b.z - hd),
                        project(b.x + hw, 0f, b.z + hd),
                        project(b.x - hw, 0f, b.z + hd),
                        project(b.x - hw, bh, b.z - hd),
                        project(b.x + hw, bh, b.z - hd),
                        project(b.x + hw, bh, b.z + hd),
                        project(b.x - hw, bh, b.z + hd),
                    )
                    val ridge0 = project(b.x, roofTop, b.z - hd)
                    val ridge1 = project(b.x, roofTop, b.z + hd)
                    val wallCol = CyanAccent.copy(alpha = 0.55f)
                    for (i in 0..3) {
                        val ni = (i + 1) % 4
                        val b0 = c[i]; val b1 = c[ni]; val t0 = c[i + 4]; val t1 = c[ni + 4]
                        if (b0 != null && b1 != null) drawLine(wallCol, b0, b1, strokeWidth = 1.4.dp.toPx())
                        if (t0 != null && t1 != null) drawLine(AmberAccent.copy(alpha = 0.65f), t0, t1, strokeWidth = 1.5.dp.toPx())
                        if (b0 != null && t0 != null) drawLine(wallCol, b0, t0, strokeWidth = 1.3.dp.toPx())
                    }
                    if (ridge0 != null && ridge1 != null) {
                        drawLine(AmberAccent, ridge0, ridge1, strokeWidth = 1.8.dp.toPx())
                        c[4]?.let { drawLine(AmberAccent.copy(alpha = 0.6f), it, ridge0, strokeWidth = 1.2.dp.toPx()) }
                        c[5]?.let { drawLine(AmberAccent.copy(alpha = 0.6f), it, ridge0, strokeWidth = 1.2.dp.toPx()) }
                        c[6]?.let { drawLine(AmberAccent.copy(alpha = 0.6f), it, ridge1, strokeWidth = 1.2.dp.toPx()) }
                        c[7]?.let { drawLine(AmberAccent.copy(alpha = 0.6f), it, ridge1, strokeWidth = 1.2.dp.toPx()) }
                    }
                }

                // Draw 3D Trees
                world.trees.forEach { t ->
                    val base = project(t.x, t.y, t.z)
                    val top = project(t.x, t.y + 2.3f * t.scale, t.z)
                    if (base != null && top != null) {
                        drawLine(Color(0xFF8C6B4F), base, top, strokeWidth = 2.dp.toPx())
                        drawCircle(MintAccent.copy(alpha = 0.45f), radius = (11f * t.scale).dp.toPx(), center = top)
                    }
                }

                // Draw 3D Interactive Props (Obelisks, Doors, Lanterns, Chairs)
                world.props.forEach { p ->
                    val base = project(p.x, p.y, p.z)
                    val heightProp = when (p.kind) {
                        PropKind.ASTROLABE_OBELISK -> 3.0f
                        PropKind.LANTERN_POST -> 2.1f
                        PropKind.HINGED_DOOR -> 2.0f
                        PropKind.SITTABLE_CHAIR -> 0.85f
                    }
                    val tip = project(p.x, p.y + heightProp, p.z)
                    val col = when (p.kind) {
                        PropKind.ASTROLABE_OBELISK -> AmberAccent
                        PropKind.LANTERN_POST -> Color(0xFFFFE082)
                        PropKind.HINGED_DOOR -> CyanAccent
                        PropKind.SITTABLE_CHAIR -> VioletAccent
                    }
                    if (base != null && tip != null) {
                        drawLine(col, base, tip, strokeWidth = 2.2.dp.toPx())
                        drawCircle(col, radius = 4.5.dp.toPx(), center = tip)
                    }
                }

                // Draw Articulated 3D Characters (pelvis -> torso -> head + arms/legs from pose!)
                world.characters.forEach { ch ->
                    val col = if (ch.isPlayer) MintAccent else ErrorCoral
                    val feet = project(ch.x, ch.y, ch.z)
                    val hip = project(ch.x, ch.y + 0.9f, ch.z)
                    val chest = project(ch.x, ch.y + 1.48f, ch.z)
                    val head = project(ch.x, ch.y + 1.82f, ch.z)
                    val lFoot = project(ch.x - 0.18f, ch.y, ch.z + sin(world.simTimeSec * 4f) * 0.15f)
                    val rFoot = project(ch.x + 0.18f, ch.y, ch.z - sin(world.simTimeSec * 4f) * 0.15f)
                    val lHand = project(ch.x - 0.34f, ch.y + 1.15f, ch.z)
                    val rHand = project(ch.x + 0.34f, ch.y + 1.15f, ch.z)
                    if (hip != null && chest != null) drawLine(col, hip, chest, strokeWidth = 2.4.dp.toPx())
                    if (hip != null && lFoot != null) drawLine(col, hip, lFoot, strokeWidth = 1.8.dp.toPx())
                    if (hip != null && rFoot != null) drawLine(col, hip, rFoot, strokeWidth = 1.8.dp.toPx())
                    if (chest != null && lHand != null) drawLine(col, chest, lHand, strokeWidth = 1.8.dp.toPx())
                    if (chest != null && rHand != null) drawLine(col, chest, rHand, strokeWidth = 1.8.dp.toPx())
                    if (head != null) drawCircle(col, radius = 5.5.dp.toPx(), center = head)
                    if (feet != null) drawCircle(col.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = feet)
                }
            }
            Surface(
                color = Color(0xBB070B14),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
            ) {
                Text(
                    text = if (showTopDownOverlay) "2D Chunks (${world.generatedChunks.size})" else "3D World Viewport · Drag to orbit",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onStepWorld(0f, -1f) }, modifier = Modifier.weight(1f).testTag("world_step_n")) { Text("N") }
            OutlinedButton(onClick = { onStepWorld(0f, 1f) }, modifier = Modifier.weight(1f).testTag("world_step_s")) { Text("S") }
            OutlinedButton(onClick = { onStepWorld(-1f, 0f) }, modifier = Modifier.weight(1f).testTag("world_step_w")) { Text("W") }
            OutlinedButton(onClick = { onStepWorld(1f, 0f) }, modifier = Modifier.weight(1f).testTag("world_step_e")) { Text("E") }
        }
        Text(
            text = "CONTAINS(space): ${world.buildings.size} buildings, ${world.props.size} props, ${world.generatedChunks.size} chunks · Pose=${state.selectedPoseTag}",
            style = MaterialTheme.typography.labelSmall,
            color = MintAccent,
        )
        state.chapters.firstOrNull()?.let { ch ->
            Surface(color = Color(0xFF0C1523), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ch ${ch.chapterNumber}: ${ch.title}", style = MaterialTheme.typography.titleSmall, color = AmberAccent)
                    Text(ch.prose, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlideDeckPanel(
    deckState: SwarmDeckState,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onSelectSlide: (Int) -> Unit,
    onCaptureSlide: () -> Unit,
) {
    val slide = deckState.currentSlide
    val accent = slide?.let { Color(it.accentHex) } ?: CyanAccent

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = deckState.classificationNote,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Widescreen 16:9 PowerPoint-style expressive slide canvas
        Surface(
            color = Color(0xFF090F1E),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("powerpoint_slide_canvas"),
        ) {
            if (slide != null) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "SLIDE ${slide.index + 1} / ${deckState.slides.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = slide.addressBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MintAccent,
                        )
                    }
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = accent,
                    )
                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = VioletAccent,
                    )
                    HorizontalDivider(color = accent.copy(alpha = 0.3f))
                    slide.bullets.forEach { bullet ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", style = MaterialTheme.typography.bodyMedium, color = accent)
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Real FOLLOWS(handles-click) navigation buttons governing the passive slides
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onPrevSlide,
                modifier = Modifier.weight(1f).testTag("deck_prev_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Prev")
            }
            Button(
                onClick = onNextSlide,
                modifier = Modifier.weight(1f).testTag("deck_next_button"),
            ) {
                Text("Next")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            OutlinedButton(
                onClick = onCaptureSlide,
                modifier = Modifier.testTag("deck_capture_slide_button"),
            ) {
                Icon(Icons.Default.AddBox, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("+ Slide")
            }
        }

        // Slide index chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            deckState.slides.forEach { s ->
                FilterChip(
                    selected = s.index == deckState.currentSlideIndex,
                    onClick = { onSelectSlide(s.index) },
                    label = { Text("${s.index + 1}. ${s.title.take(14)}", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("deck_slide_chip_${s.index}"),
                )
            }
        }
    }
}

private fun tritText(t: Int): String = when {
    t > 0 -> "+1"
    t < 0 -> "-1"
    else -> "0"
}

@Composable
private fun StepperTile(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = Color(0xFF0C1523),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onMinus, modifier = Modifier.testTag("${tag}_minus")) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.labelMedium, color = CyanAccent, maxLines = 1)
            }
            IconButton(onClick = onPlus, modifier = Modifier.testTag("${tag}_plus")) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label")
            }
        }
    }
}
