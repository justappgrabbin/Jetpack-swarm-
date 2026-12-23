package com.example

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.swarm.OrganismEvent
import com.example.ui.SynthiaViewModel
import com.example.ui.components.DevRecoverySheet
import com.example.ui.screens.MorphCanvasPage
import com.example.ui.theme.SynthiaSwarmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SynthiaSwarmTheme {
                SynthiaAppShell()
            }
        }
    }
}

@Composable
private fun SynthiaAppShell(viewModel: SynthiaViewModel = viewModel()) {
    val context = LocalContext.current
    var showDevRecoverySheet by rememberSaveable { mutableStateOf(false) }

    val morphPageState by viewModel.morphPageState.collectAsStateWithLifecycle()
    val organismState by viewModel.organismState.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val morphState by viewModel.morphState.collectAsStateWithLifecycle()
    val hexState by viewModel.hexState.collectAsStateWithLifecycle()
    val codexState by viewModel.codexState.collectAsStateWithLifecycle()
    val deckState by viewModel.deckState.collectAsStateWithLifecycle()
    val evalHistory by viewModel.evaluationHistory.collectAsStateWithLifecycle(initialValue = emptyList())

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) {
            val payload = viewModel.buildExportJournalJson()
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(payload.toByteArray(Charsets.UTF_8))
            }
        }
    }

    val ingestFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "imported_file"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) displayName = name
                    }
                }
            }
            viewModel.ingestDocumentUri(uri, displayName)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MorphCanvasPage(
                morphPageState = morphPageState,
                organismState = organismState,
                vaultState = vaultState,
                morphState = morphState,
                hexState = hexState,
                codexState = codexState,
                evaluationHistory = evalHistory,
                onOpenDevRecovery = { showDevRecoverySheet = true },
                onToggleNodeForm = viewModel::toggleNodeForm,
                onDismissNodeToDormant = viewModel::dismissNodeToDormant,
                onWakeFromMinimalSeed = viewModel::wakeFromMinimalSeed,
                onToggleDevPin = viewModel::toggleDevPin,
                onIngestFileClick = { ingestFileLauncher.launch(arrayOf("*/*")) },
                onIngestTextArtifact = viewModel::ingestTextArtifact,
                onPurgeAllToLowSpace = viewModel::purgeAllToLowSpace,
                onPurgeRecipePayload = viewModel::purgeRecipePayload,
                onMaterializeRecipe = viewModel::materializeRecipeViaSwarm,
                onDeleteRecipe = viewModel::deleteRecipe,
                onSetPurpose = { p, note ->
                    viewModel.dispatchOrganism(OrganismEvent.SetPurpose(p.name, note))
                },
                onTouchBody = { intensity ->
                    viewModel.dispatchOrganism(OrganismEvent.Sense("touch", intensity, "touch"), persist = false)
                },
                onClearTouch = {
                    viewModel.dispatchOrganism(OrganismEvent.ClearSense("touch"), persist = false)
                },
                onFeed = viewModel::feedOrganism,
                onRest = { viewModel.dispatchOrganism(OrganismEvent.Rest) },
                onFeedback = { delta -> viewModel.dispatchOrganism(OrganismEvent.Feedback(delta)) },
                onSpeak = viewModel::speakToOrganism,
                onManifest = viewModel::manifestDeterministicState,
                onUndo = viewModel::undoLastOrganismAction,
                onPressPiece = viewModel::pressSurfacePiece,
                onTeachButtons = viewModel::teachSwarmButtons,
                onSceneToneChange = { tone ->
                    viewModel.dispatchOrganism(OrganismEvent.SetSceneTone(tone.toDouble()), persist = false)
                },
                onToggleAutoManifest = viewModel::toggleAutoManifest,
                onToggleHum = viewModel::toggleHum,
                onToggleSpeech = viewModel::toggleSpeech,
                onToggleAccel = viewModel::toggleAccelSensor,
                onToggleLight = viewModel::toggleLightSensor,
                onChemicalPulse = viewModel::triggerVirtualChemicalPulse,
                onCyclePalette = viewModel::cyclePalette,
                onTapMorphCanvas = viewModel::tapMorphCanvas,
                onStepAutomaton = viewModel::stepMorphAutomaton,
                onStepAllMorph = viewModel::stepAllMorphAutomata,
                onSeedMorphCluster = viewModel::seedMorphCluster,
                onClearMorph = viewModel::clearMorphCanvas,
                onUpdateAddress = viewModel::updateHexAddress,
                onStepAddress = viewModel::stepHexAddress,
                onSelectPreset = viewModel::selectBlockPreset,
                onToggleBlockCell = viewModel::toggleBlockCell,
                onSelectTier = viewModel::selectCodecTier,
                onSetTrits = viewModel::setTrits,
                onFireTemporalGate = viewModel::fireTemporalGate,
                onResetTemporalGate = viewModel::resetTemporalGate,
                onUpdateBirthData = viewModel::updateBirthData,
                onSelectCodexPreset = viewModel::selectCodexPreset,
                onAlignOrganismPurpose = viewModel::alignOrganismWithNatalChart,
                onReinforceNetwork = viewModel::reinforceNetwork,
                onExecuteRule = viewModel::executeSandboxRule,
                onCompileCustomRule = viewModel::compileCustomRule,
                onEvaluateAndSave = viewModel::runEvaluatorAndSave,
                onStepWorld = viewModel::stepCodexWorld,
                deckState = deckState,
                onPrevSlide = viewModel::prevSlide,
                onNextSlide = viewModel::nextSlide,
                onSelectSlide = viewModel::selectSlide,
                onCaptureSlide = viewModel::captureCurrentSlide,
                onMorphIntoTarget = viewModel::morphIntoTargetForm,
            )

            if (showDevRecoverySheet) {
                DevRecoverySheet(
                    organismState = organismState,
                    vaultState = vaultState,
                    morphPageState = morphPageState,
                    onDismissRequest = { showDevRecoverySheet = false },
                    onToggleRunning = viewModel::toggleRunning,
                    onStep = { viewModel.dispatchOrganism(OrganismEvent.Step) },
                    onUndo = viewModel::undoLastOrganismAction,
                    onPurgeAllToLowSpace = viewModel::purgeAllToLowSpace,
                    onReset = viewModel::resetOrganism,
                    onExportJournal = { exportLauncher.launch("synthia_journal.json") },
                    onToggleAutoMorph = viewModel::toggleAutoMorph,
                    onTriggerSwarmReorganize = viewModel::triggerSwarmReorganize,
                    onIngestFileClick = { ingestFileLauncher.launch(arrayOf("*/*")) },
                    onIngestTextArtifact = viewModel::ingestTextArtifact,
                    onMaterializeRecipe = viewModel::materializeRecipeViaSwarm,
                    onPurgeRecipePayload = viewModel::purgeRecipePayload,
                    onDeleteRecipe = viewModel::deleteRecipe,
                    onToggleDevPin = viewModel::toggleDevPin,
                    onToggleAccel = viewModel::toggleAccelSensor,
                    onToggleLight = viewModel::toggleLightSensor,
                    onToggleHum = viewModel::toggleHum,
                    onToggleSpeech = viewModel::toggleSpeech,
                    onCyclePalette = viewModel::cyclePalette,
                    onTeachButtons = viewModel::teachSwarmButtons,
                    onMorphIntoTarget = viewModel::morphIntoTargetForm,
                )
            }
        }
    }
}
