package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.autocode.MechanicRule
import com.example.core.swarm.HexCodecEngine
import com.example.core.swarm.InterfaceRecipeId
import com.example.core.swarm.MaterializedPageNode
import com.example.core.swarm.MorphLabState
import com.example.core.swarm.MorphLayoutTopology
import com.example.core.swarm.MorphPageState
import com.example.core.swarm.NodeForm
import com.example.core.swarm.OrganismPurpose
import com.example.core.swarm.PageZone
import com.example.core.swarm.SwarmDeckState
import com.example.data.CodexEvaluationEntity
import com.example.ui.CodexUiState
import com.example.ui.HexCodecUiState
import com.example.ui.OrganismUiState
import com.example.ui.RecipeVaultState
import com.example.ui.components.AtoHebbianPanel
import com.example.ui.components.AutoCodeVmPanel
import com.example.ui.components.BodyGraphPanel
import com.example.ui.components.EnvSensesPanel
import com.example.ui.components.FileVaultPanel
import com.example.ui.components.HexAddressPanel
import com.example.ui.components.KleinWorldPanel
import com.example.ui.components.MaterializedUserBuildPanel
import com.example.ui.components.MorphLabPanel
import com.example.ui.components.NutrientMetabolismPanel
import com.example.ui.components.OrganismBodyPanel
import com.example.ui.components.PurposeDirectivePanel
import com.example.ui.components.SlideDeckPanel
import com.example.ui.components.SurfacePiecesPanel
import com.example.ui.components.TernaryTemporalPanel
import com.example.ui.components.ThroatDirectivePanel
import com.example.ui.components.WalshCodecPanel
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.MintAccent
import com.example.ui.theme.VioletAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MorphCanvasPage(
    morphPageState: MorphPageState,
    organismState: OrganismUiState,
    vaultState: RecipeVaultState,
    morphState: MorphLabState,
    hexState: HexCodecUiState,
    codexState: CodexUiState,
    evaluationHistory: List<CodexEvaluationEntity>,
    onOpenDevRecovery: () -> Unit,
    onToggleNodeForm: (String) -> Unit,
    onDismissNodeToDormant: (InterfaceRecipeId) -> Unit,
    onWakeFromMinimalSeed: () -> Unit,
    onToggleDevPin: (InterfaceRecipeId) -> Unit,
    onIngestFileClick: () -> Unit,
    onIngestTextArtifact: (String, String) -> Unit,
    onPurgeAllToLowSpace: () -> Unit,
    onPurgeRecipePayload: (String) -> Unit,
    onMaterializeRecipe: (String) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onSetPurpose: (OrganismPurpose, String) -> Unit,
    onTouchBody: (Double) -> Unit,
    onClearTouch: () -> Unit,
    onFeed: (String) -> Unit,
    onRest: () -> Unit,
    onFeedback: (Double) -> Unit,
    onSpeak: (String, String) -> Unit,
    onManifest: () -> Unit,
    onUndo: () -> Unit,
    onPressPiece: (String) -> Unit,
    onTeachButtons: () -> Unit,
    onSceneToneChange: (Float) -> Unit,
    onToggleAutoManifest: () -> Unit,
    onToggleHum: () -> Unit,
    onToggleSpeech: () -> Unit,
    onToggleAccel: () -> Unit,
    onToggleLight: () -> Unit,
    onChemicalPulse: () -> Unit,
    onCyclePalette: () -> Unit,
    onTapMorphCanvas: (Float, Float) -> Unit,
    onStepAutomaton: (String) -> Unit,
    onStepAllMorph: () -> Unit,
    onSeedMorphCluster: () -> Unit,
    onClearMorph: () -> Unit,
    onUpdateAddress: (Int, Int, Int, Int, Int) -> Unit,
    onStepAddress: (Long) -> Unit,
    onSelectPreset: (String) -> Unit,
    onToggleBlockCell: (Int, Int) -> Unit,
    onSelectTier: (HexCodecEngine.CodecTier) -> Unit,
    onSetTrits: (Int, Int) -> Unit,
    onFireTemporalGate: (String) -> Unit,
    onResetTemporalGate: () -> Unit,
    onUpdateBirthData: (Int, Int, Int, Int) -> Unit,
    onSelectCodexPreset: (Int) -> Unit,
    onAlignOrganismPurpose: () -> Unit,
    onReinforceNetwork: (Int, Float) -> Unit,
    onExecuteRule: (MechanicRule) -> Unit,
    onCompileCustomRule: (String) -> Unit,
    onEvaluateAndSave: () -> Unit,
    onStepWorld: (Float, Float) -> Unit,
    deckState: SwarmDeckState,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onSelectSlide: (Int) -> Unit,
    onCaptureSlide: () -> Unit,
    onMorphIntoTarget: (InterfaceRecipeId) -> Unit,
) {
    val crownNodes = morphPageState.nodes.filter { it.zone == PageZone.CROWN }
    val primaryNodes = morphPageState.nodes.filter { it.zone == PageZone.PRIMARY_FIELD }
    val leftWeaveNodes = morphPageState.nodes.filter { it.zone == PageZone.WEAVE_LEFT }
    val rightWeaveNodes = morphPageState.nodes.filter { it.zone == PageZone.WEAVE_RIGHT }
    val basalNodes = morphPageState.nodes.filter { it.zone == PageZone.BASAL_DOCK }

    val renderNode: @Composable (MaterializedPageNode) -> Unit = { node ->
        MorphNodeContainer(
            node = node,
            onToggleForm = { onToggleNodeForm(node.id) },
            onSleep = {
                if (node.recipeId != null) {
                    onDismissNodeToDormant(node.recipeId)
                } else if (node.userRecipe != null) {
                    onPurgeRecipePayload(node.userRecipe.id)
                }
            },
        ) {
            val activeBuild = vaultState.activeBuild
            if (node.userRecipe != null && activeBuild != null && activeBuild.recipe.id == node.userRecipe.id) {
                MaterializedUserBuildPanel(
                    build = activeBuild,
                    onPurge = { onPurgeRecipePayload(node.userRecipe.id) },
                )
            } else {
                when (node.recipeId) {
                    InterfaceRecipeId.ORGANISM_BODY -> OrganismBodyPanel(organismState, onTouchBody = onTouchBody, onClearTouch = onClearTouch)
                    InterfaceRecipeId.SURFACE_PIECES -> SurfacePiecesPanel(organismState, onPressPiece = onPressPiece, onTeachButtons = onTeachButtons)
                    InterfaceRecipeId.PURPOSE_DIRECTIVE -> PurposeDirectivePanel(organismState, onSetPurpose = onSetPurpose)
                    InterfaceRecipeId.NUTRIENT_METABOLISM -> NutrientMetabolismPanel(organismState, onFeed = onFeed, onRest = onRest, onFeedback = onFeedback)
                    InterfaceRecipeId.THROAT_UTTERANCE -> ThroatDirectivePanel(
                        state = organismState,
                        onSpeak = onSpeak,
                        onManifest = onManifest,
                        onUndo = onUndo,
                        onSceneToneChange = onSceneToneChange,
                        onToggleAutoManifest = onToggleAutoManifest,
                        onToggleHum = onToggleHum,
                        onToggleSpeech = onToggleSpeech,
                    )
                    InterfaceRecipeId.ENV_SENSES -> EnvSensesPanel(organismState, onToggleAccel = onToggleAccel, onToggleLight = onToggleLight, onChemicalPulse = onChemicalPulse, onCyclePalette = onCyclePalette)
                    InterfaceRecipeId.FILE_VAULT -> FileVaultPanel(
                        vaultState = vaultState,
                        onIngestFileClick = onIngestFileClick,
                        onIngestTextArtifact = onIngestTextArtifact,
                        onPurgeAllToLowSpace = onPurgeAllToLowSpace,
                        onPurgeRecipePayload = onPurgeRecipePayload,
                        onMaterializeRecipe = onMaterializeRecipe,
                        onDeleteRecipe = onDeleteRecipe,
                    )
                    InterfaceRecipeId.MORPH_LAB -> MorphLabPanel(morphState, onTapCanvas = onTapMorphCanvas, onStepAutomaton = onStepAutomaton, onStepAll = onStepAllMorph, onSeedCluster = onSeedMorphCluster, onTeachButton = onTeachButtons, onClear = onClearMorph)
                    InterfaceRecipeId.HEX_ADDRESS_EXPLORER -> HexAddressPanel(hexState, onUpdateAddress = onUpdateAddress, onStepAddress = onStepAddress)
                    InterfaceRecipeId.WALSH_BLOCK_CODEC -> WalshCodecPanel(hexState, onSelectPreset = onSelectPreset, onToggleBlockCell = onToggleBlockCell, onSelectTier = onSelectTier)
                    InterfaceRecipeId.TERNARY_TEMPORAL_ALU -> TernaryTemporalPanel(hexState, onSetTrits = onSetTrits, onFireTemporalGate = onFireTemporalGate, onResetTemporalGate = onResetTemporalGate)
                    InterfaceRecipeId.HUMAN_DESIGN_GRAPH -> BodyGraphPanel(codexState, onUpdateBirthData = onUpdateBirthData, onAlignOrganismPurpose = onAlignOrganismPurpose)
                    InterfaceRecipeId.RESONANCE_ATO_NET -> AtoHebbianPanel(codexState, onReinforceNetwork = onReinforceNetwork)
                    InterfaceRecipeId.AUTOCODE_VM_GATES -> AutoCodeVmPanel(codexState, evaluationHistory = evaluationHistory, onExecuteRule = onExecuteRule, onCompileCustomRule = onCompileCustomRule, onEvaluateAndSave = onEvaluateAndSave)
                    InterfaceRecipeId.WORLD_AUTONOVEL_MAP -> KleinWorldPanel(codexState, onSelectPreset = onSelectCodexPreset, onStepWorld = onStepWorld)
                    InterfaceRecipeId.PRESENTATION_DECK -> SlideDeckPanel(
                        deckState = deckState,
                        onPrevSlide = onPrevSlide,
                        onNextSlide = onNextSlide,
                        onSelectSlide = onSelectSlide,
                        onCaptureSlide = onCaptureSlide,
                    )
                    null -> Unit
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "ambient_header") {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (organismState.running) MintAccent else AmberAccent)
                                )
                                Text(
                                    text = morphPageState.topology.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyanAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(
                                    color = Color(0xFF102033),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "${morphPageState.activeMemoryEstimateBytes}B active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintAccent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = morphPageState.summaryLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (organismState.lastPieceOutput.isNotBlank()) {
                                Text(
                                    text = "Last piece signal: ${organismState.lastPieceOutput}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            FlowRow(
                                modifier = Modifier.padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    color = Color(0xFF0E1B2B),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onTeachButtons() }
                                        .testTag("header_teach_buttons"),
                                ) {
                                    Text(
                                        text = "Teach Buttons (${organismState.buttonLesson?.liveCount ?: 0})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                                Surface(
                                    color = Color(0xFF0E1B2B),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onMorphIntoTarget(InterfaceRecipeId.WORLD_AUTONOVEL_MAP) }
                                        .testTag("header_morph_3d_world"),
                                ) {
                                    Text(
                                        text = "Become 3D World",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                                Surface(
                                    color = Color(0xFF0E1B2B),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onMorphIntoTarget(InterfaceRecipeId.PRESENTATION_DECK) }
                                        .testTag("header_morph_slide_deck"),
                                ) {
                                    Text(
                                        text = "Become Slide Deck",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VioletAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onOpenDevRecovery,
                            modifier = Modifier.testTag("dev_recovery_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Open Recovery and Developer controls",
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Dev / Recovery", maxLines = 1)
                        }
                    }
                }
            }

            if (morphPageState.topology == MorphLayoutTopology.MINIMAL_SEED) {
                item(key = "minimal_seed_surface") {
                    MinimalSeedWorkspace(
                        organismState = organismState,
                        vaultState = vaultState,
                        dormantUiCount = morphPageState.dormantCatalog.size,
                        onTouchBody = onTouchBody,
                        onClearTouch = onClearTouch,
                        onWakeFromMinimalSeed = onWakeFromMinimalSeed,
                        onIngestFileClick = onIngestFileClick,
                        onOpenDevRecovery = onOpenDevRecovery,
                        onMaterializeRecipe = onMaterializeRecipe,
                        onMorphIntoTarget = onMorphIntoTarget,
                    )
                }
            } else {
                crownNodes.forEach { node ->
                    item(key = node.id) { renderNode(node) }
                }
                primaryNodes.forEach { node ->
                    item(key = node.id) { renderNode(node) }
                }

                if (leftWeaveNodes.isNotEmpty() || rightWeaveNodes.isNotEmpty()) {
                    item(key = "bilateral_weave_zone") {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (maxWidth >= 600.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        leftWeaveNodes.forEach { node -> renderNode(node) }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        rightWeaveNodes.forEach { node -> renderNode(node) }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    val maxCount = maxOf(leftWeaveNodes.size, rightWeaveNodes.size)
                                    for (i in 0 until maxCount) {
                                        leftWeaveNodes.getOrNull(i)?.let { renderNode(it) }
                                        rightWeaveNodes.getOrNull(i)?.let { renderNode(it) }
                                    }
                                }
                            }
                        }
                    }
                }

                if (basalNodes.isNotEmpty()) {
                    val chipNodes = basalNodes.filter { it.form == NodeForm.COLLAPSED_CHIP }
                    if (chipNodes.isNotEmpty()) {
                        item(key = "basal_dock_chips") {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                chipNodes.forEach { renderNode(it) }
                            }
                        }
                    }
                    basalNodes.filter { it.form != NodeForm.COLLAPSED_CHIP }.forEach { node ->
                        item(key = node.id) { renderNode(node) }
                    }
                }

                if (morphPageState.dormantCatalog.isNotEmpty()) {
                    item(key = "dormant_recipe_strip") {
                        Surface(
                            color = Color(0xFF0A0F1A),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "DORMANT INTERFACE RECIPES (${morphPageState.dormantCatalog.size} sleeping · tap to summon)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    morphPageState.dormantCatalog.forEach { recipe ->
                                        Surface(
                                            color = Color(0xFF10192B),
                                            shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { onToggleDevPin(recipe) }
                                                .testTag("summon_dormant_${recipe.name}"),
                                        ) {
                                            Text(
                                                text = "+ ${recipe.title} (${recipe.compactBytes}B)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VioletAccent,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "bottom_pad") {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MinimalSeedWorkspace(
    organismState: OrganismUiState,
    vaultState: RecipeVaultState,
    dormantUiCount: Int,
    onTouchBody: (Double) -> Unit,
    onClearTouch: () -> Unit,
    onWakeFromMinimalSeed: () -> Unit,
    onIngestFileClick: () -> Unit,
    onOpenDevRecovery: () -> Unit,
    onMaterializeRecipe: (String) -> Unit,
    onMorphIntoTarget: (InterfaceRecipeId) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("minimal_seed_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Low-Space Dormant Seed",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberAccent,
                    )
                    Text(
                        text = "${vaultState.reclaimedBytes}B payload reclaimed · $dormantUiCount UI recipes sleeping until needed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    color = AmberAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = "180B SEED",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            OrganismBodyPanel(
                state = organismState,
                compactHeight = true,
                onTouchBody = onTouchBody,
                onClearTouch = onClearTouch,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onWakeFromMinimalSeed,
                    modifier = Modifier.testTag("wake_swarm_button"),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Wake Swarm")
                }
                OutlinedButton(
                    onClick = onIngestFileClick,
                    modifier = Modifier.testTag("seed_ingest_file_button"),
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ingest File")
                }
                OutlinedButton(
                    onClick = onOpenDevRecovery,
                    modifier = Modifier.testTag("seed_open_dev_button"),
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Recovery & Recipes")
                }
                OutlinedButton(
                    onClick = { onMorphIntoTarget(InterfaceRecipeId.WORLD_AUTONOVEL_MAP) },
                    modifier = Modifier.testTag("seed_morph_3d_button"),
                ) {
                    Text("-> 3D World")
                }
                OutlinedButton(
                    onClick = { onMorphIntoTarget(InterfaceRecipeId.PRESENTATION_DECK) },
                    modifier = Modifier.testTag("seed_morph_deck_button"),
                ) {
                    Text("-> Slide Deck")
                }
            }

            if (vaultState.entries.isNotEmpty()) {
                Text(
                    text = "Summon dormant file recipe into build:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MintAccent,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    vaultState.entries.forEach { entry ->
                        Surface(
                            color = Color(0xFF0E1D2A),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onMaterializeRecipe(entry.recipe.id) }
                                .testTag("seed_materialize_${entry.recipe.id}"),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Materialize ${entry.recipe.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MintAccent,
                                )
                                Text(
                                    text = "${entry.recipe.packedAddressHex} · ${entry.recipeBytes}B",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphNodeContainer(
    node: MaterializedPageNode,
    onToggleForm: () -> Unit,
    onSleep: () -> Unit,
    content: @Composable () -> Unit,
) {
    val accent = Color(node.accentHex)
    when (node.form) {
        NodeForm.COLLAPSED_CHIP -> {
            Surface(
                color = Color(0xFF10192B),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleForm)
                    .testTag("morph_chip_${node.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = "${node.title} · G${node.address.gate}.${node.address.line}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Default.OpenInFull,
                        contentDescription = "Expand ${node.title}",
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        NodeForm.COMPACT_TILE -> {
            Card(
                onClick = onToggleForm,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .testTag("morph_tile_${node.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = node.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = node.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleForm,
                                modifier = Modifier.testTag("expand_node_${node.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInFull,
                                    contentDescription = "Expand ${node.title}",
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            IconButton(
                                onClick = onSleep,
                                modifier = Modifier.testTag("sleep_node_${node.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = "Return ${node.title} to dormant recipe",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    ProvenanceStrip(node = node, accent = accent)
                }
            }
        }

        NodeForm.EXPANDED_PANEL -> {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .testTag("morph_panel_${node.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = node.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (node.pinnedByDev) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = "Pinned by Developer control",
                                        tint = AmberAccent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            Text(
                                text = node.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleForm,
                                modifier = Modifier.testTag("collapse_node_${node.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloseFullscreen,
                                    contentDescription = "Collapse ${node.title} to chip",
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            IconButton(
                                onClick = onSleep,
                                modifier = Modifier.testTag("evict_node_${node.id}"),
                            ) {
                                Icon(
                                    imageVector = if (node.userRecipe != null) Icons.Default.DeleteSweep else Icons.Default.Bedtime,
                                    contentDescription = "Return ${node.title} to dormant recipe",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    ProvenanceStrip(node = node, accent = accent)
                    content()
                }
            }
        }
    }
}

@Composable
private fun ProvenanceStrip(
    node: MaterializedPageNode,
    accent: Color,
) {
    Surface(
        color = Color(0xFF0A101C),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "WHERE: ${node.wherePlacement} · WHEN: ${node.whenTrigger}",
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "WHY: ${node.whyReason}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
