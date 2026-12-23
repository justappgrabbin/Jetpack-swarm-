package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.autocode.AutonomousEvaluator
import com.example.core.autocode.LocalResonanceNetwork
import com.example.core.autocode.MechanicRule
import com.example.core.autocode.MechanicSandbox
import com.example.core.autocode.MechanicTestResult
import com.example.core.autocode.MorphologySwarmEngine
import com.example.core.autocode.PipelineEvaluationReport
import com.example.core.autocode.SandboxState
import com.example.core.autocode.SwarmInfrastructureState
import com.example.core.ontology.HumanDesignChart
import com.example.core.ontology.HumanDesignEngine
import com.example.core.semantic.AdaptationMode
import com.example.core.semantic.AdventureGenre
import com.example.core.semantic.AutoNovelPipeline
import com.example.core.semantic.DocumentIngestor
import com.example.core.semantic.GeneratedChapter
import com.example.core.semantic.KleinGrammarEngine
import com.example.core.semantic.NovelCharacterBrief
import com.example.core.semantic.SemanticInferenceResult
import com.example.core.swarm.AddressRecipe
import com.example.core.swarm.AddressRecipeEngine
import com.example.core.swarm.ButtonOntologyLesson
import com.example.core.swarm.DynamicSwarmEngine
import com.example.core.swarm.FormOntologyEngine
import com.example.core.swarm.HexCodecEngine
import com.example.core.swarm.HexTernary
import com.example.core.swarm.HexaMorphEngine
import com.example.core.swarm.InterfaceRecipeId
import com.example.core.swarm.MaterializedBuild
import com.example.core.swarm.MorphLabState
import com.example.core.swarm.MorphPageEngine
import com.example.core.swarm.MorphPageState
import com.example.core.swarm.OrganismEngine
import com.example.core.swarm.OrganismEvent
import com.example.core.swarm.OrganismJournalExport
import com.example.core.swarm.OrganismPurpose
import com.example.core.swarm.OrganismSnapshot
import com.example.core.swarm.SenseChannel
import com.example.core.swarm.SensorAndAudioBridge
import com.example.core.swarm.SwarmDeckState
import com.example.core.swarm.SwarmSlide
import com.example.core.swarm.SwarmUnit
import com.example.core.swarm.TemporalGate
import com.example.core.world.HumanoidPose
import com.example.core.world.ProceduralMeshBuilder
import com.example.core.world.SkeletonAnimator
import com.example.core.world.TzolskinVisualEncoder
import com.example.core.world.WeatherMode
import com.example.core.world.WorldGenerator
import com.example.core.world.WorldState
import com.example.data.AddressRecipeEntity
import com.example.data.CodexEvaluationEntity
import com.example.data.JournalRecordEntity
import com.example.data.SwarmDatabase
import com.example.data.SwarmRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.abs

enum class PaletteVariant(val label: String) {
    CORAL("Coral"),
    NEBULA("Nebula"),
    FOREST("Forest"),
}

data class HexCodecUiState(
    val dimensionIdx: Int = 0,
    val planetIdx: Int = 0,
    val house: Int = 1,
    val second: Int = 0,
    val positionArcSec: Int = 1087200, // ~302° Gate 41
    val selectedPreset: String = "Ramp",
    val tier: HexCodecEngine.CodecTier = HexCodecEngine.CodecTier.TONE,
    val keepTerms: Int = 4,
    val originalBlock: Array<DoubleArray> = HexCodecEngine.presetBlock("Ramp"),
    val encoded: HexCodecEngine.EncodedBlockState = HexCodecEngine.encodeBlock(HexCodecEngine.presetBlock("Ramp")),
    val decodedBlock: Array<DoubleArray> = HexCodecEngine.decodeBlock(
        HexCodecEngine.encodeBlock(HexCodecEngine.presetBlock("Ramp"))
    ),
    val psnrDb: Double = HexCodecEngine.psnr(
        HexCodecEngine.presetBlock("Ramp"),
        HexCodecEngine.decodeBlock(HexCodecEngine.encodeBlock(HexCodecEngine.presetBlock("Ramp")))
    ),
    val tritA: Int = 1,
    val tritB: Int = -1,
    val temporalOutput: String? = null,
    val temporalState: String = "So",
    val temporalSites: Set<String> = setOf("attA", "attB"),
    val temporalHistory: List<String> = emptyList(),
)

data class CodexUiState(
    val birthYear: Int = 1994,
    val birthMonth: Int = 6,
    val birthDay: Int = 15,
    val birthHour: Int = 14,
    val presetIndex: Int = 0,
    val customRulePrompt: String = "parry duel and open door",
    val chart: HumanDesignChart,
    val swarmInfra: SwarmInfrastructureState,
    val rules: List<MechanicRule>,
    val sandboxState: SandboxState,
    val testResults: List<MechanicTestResult>,
    val inference: SemanticInferenceResult,
    val chapters: List<GeneratedChapter>,
    val worldState: WorldState,
    val evaluationReport: PipelineEvaluationReport,
    val selectedPoseTag: String = "idle",
    val posePreview: HumanoidPose = SkeletonAnimator.solvePose("idle", 0f, 0f),
    val lastRuleMessage: String = "Ready — tap any mechanic rule or test suite",
)

data class OrganismUiState(
    val snapshot: OrganismSnapshot,
    val units: List<SwarmUnit>,
    val bonds: List<Pair<Int, Int>>,
    val unitTissue: Map<Int, Double>,
    val running: Boolean = true,
    val autoManifestOnPressure: Boolean = false,
    val palette: PaletteVariant = PaletteVariant.CORAL,
    val humOn: Boolean = false,
    val speechOn: Boolean = false,
    val accelOn: Boolean = false,
    val lightOn: Boolean = false,
    val statusBanner: String = "Initializing computational swarm",
    val lastPieceOutput: String = "",
    val storageStatus: String = "Loading local Room journal…",
    val sceneTone: Float = 0f,
    val buttonLesson: ButtonOntologyLesson? = null,
)

data class RecipeEntryUi(
    val recipe: AddressRecipe,
    val isDormant: Boolean,
    val hasCachedPayload: Boolean,
    val recipeBytes: Int,
)

data class RecipeVaultState(
    val entries: List<RecipeEntryUi> = emptyList(),
    val activeBuild: MaterializedBuild? = null,
    val lowSpaceModeActive: Boolean = false,
    val reclaimedBytes: Long = 0L,
    val vaultStatus: String = "Local Ontological Vault ready (zero backend)",
)

class SynthiaViewModel(application: Application) : AndroidViewModel(application) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val db = SwarmDatabase.getInstance(application)
    private val repository = SwarmRepository(db.swarmDao())

    private var organism = OrganismEngine()
    private val temporalGate = TemporalGate.figureGate()
    private var resonanceNet: LocalResonanceNetwork? = null
    private var saveJob: Job? = null

    private val hardwareBridge = SensorAndAudioBridge(application) { channel, value ->
        viewModelScope.launch {
            dispatchOrganism(OrganismEvent.Sense(channel.id, value, "device"), persist = false)
        }
    }

    private val _organismState = MutableStateFlow(buildOrganismUiState("Booting Synthia organism"))
    val organismState: StateFlow<OrganismUiState> = _organismState.asStateFlow()

    private val _morphState = MutableStateFlow(HexaMorphEngine.createInitialState())
    val morphState: StateFlow<MorphLabState> = _morphState.asStateFlow()

    private val _hexState = MutableStateFlow(HexCodecUiState())
    val hexState: StateFlow<HexCodecUiState> = _hexState.asStateFlow()

    private val _codexState = MutableStateFlow(buildInitialCodexState())
    val codexState: StateFlow<CodexUiState> = _codexState.asStateFlow()

    private val _vaultState = MutableStateFlow(RecipeVaultState())
    val vaultState: StateFlow<RecipeVaultState> = _vaultState.asStateFlow()

    private val expandedNodeIds = mutableSetOf<String>()
    private val collapsedNodeIds = mutableSetOf<String>()
    private val pinnedRecipes = mutableSetOf<InterfaceRecipeId>()
    private val suppressedRecipes = mutableSetOf<InterfaceRecipeId>()
    private var autoMorphEnabled: Boolean = true

    private val _morphPageState = MutableStateFlow(
        MorphPageEngine.evaluatePage(
            snap = _organismState.value.snapshot,
            morphState = _morphState.value,
            chart = _codexState.value.chart,
            vaultState = _vaultState.value,
            expandedNodeIds = emptySet(),
            collapsedNodeIds = emptySet(),
            pinnedRecipes = emptySet(),
            suppressedRecipes = emptySet(),
            autoMorphEnabled = true,
        )
    )
    val morphPageState: StateFlow<MorphPageState> = _morphPageState.asStateFlow()

    private val customCapturedSlides = mutableListOf<SwarmSlide>()
    private val _deckState = MutableStateFlow(
        FormOntologyEngine.compileDeck(
            snap = _organismState.value.snapshot,
            worldState = _codexState.value.worldState,
            activeRecipe = _vaultState.value.activeBuild?.recipe,
            chapters = _codexState.value.chapters,
            customCapturedSlides = emptyList(),
        )
    )
    val deckState: StateFlow<SwarmDeckState> = _deckState.asStateFlow()

    val evaluationHistory = repository.evaluations

    init {
        restoreSavedJournal()
        observeRecipeVault()
        startLoops()
    }

    private fun refreshDeck() {
        val currentIdx = _deckState.value.currentSlideIndex
        val compiled = FormOntologyEngine.compileDeck(
            snap = _organismState.value.snapshot,
            worldState = _codexState.value.worldState,
            activeRecipe = _vaultState.value.activeBuild?.recipe,
            chapters = _codexState.value.chapters,
            customCapturedSlides = customCapturedSlides.toList(),
        )
        _deckState.value = compiled.copy(
            currentSlideIndex = currentIdx.coerceIn(0, (compiled.slides.size - 1).coerceAtLeast(0))
        )
    }

    private fun recomputeMorphPage(allowLayoutShift: Boolean = true) {
        refreshDeck()
        val prev = _morphPageState.value
        _morphPageState.value = MorphPageEngine.evaluatePage(
            snap = _organismState.value.snapshot,
            morphState = _morphState.value,
            chart = _codexState.value.chart,
            vaultState = _vaultState.value,
            expandedNodeIds = expandedNodeIds.toSet(),
            collapsedNodeIds = collapsedNodeIds.toSet(),
            pinnedRecipes = pinnedRecipes.toSet(),
            suppressedRecipes = suppressedRecipes.toSet(),
            autoMorphEnabled = autoMorphEnabled,
            previousNodes = prev.nodes,
            previousLog = prev.decisionLog,
            allowLayoutShift = allowLayoutShift,
        )
    }

    private fun restoreSavedJournal() {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) { repository.loadCurrentJournal() }
            if (saved != null) {
                runCatching {
                    val decoded = json.decodeFromString<OrganismJournalExport>(saved.journalJson)
                    val restored = withContext(Dispatchers.Default) {
                        OrganismEngine.restoreFromJournal(decoded)
                    }
                    organism = restored
                    // Clear stale live device sensor readings from previous session
                    SenseChannel.entries.forEach { ch ->
                        if (organism.senses[ch]?.source in listOf("device", "touch")) {
                            organism.dispatch(OrganismEvent.ClearSense(ch.id), record = false)
                        }
                    }
                    if (organism.body.pieces.isEmpty()) {
                        organism.teachButtons()
                    }
                    _organismState.update {
                        buildOrganismUiState(
                            status = "Restored ${saved.eventCount} journal events from Room",
                            prev = it,
                        ).copy(storageStatus = "Room SQLite · ${saved.eventCount} events persisted")
                    }
                    recomputeMorphPage(allowLayoutShift = true)
                }.onFailure {
                    organism.teachButtons()
                    _organismState.update {
                        it.copy(storageStatus = "Room ready · fresh session")
                    }
                    recomputeMorphPage(allowLayoutShift = true)
                }
            } else {
                // Run initial ticks & teach initial interactive button links so buttons are live immediately
                repeat(4) { organism.dispatch(OrganismEvent.Step, record = true) }
                organism.teachButtons()
                _organismState.update {
                    buildOrganismUiState("Swarm alive · buttons taught & wired (${organism.body.pieces.size} active)", it)
                        .copy(storageStatus = "Room SQLite · ready")
                }
                recomputeMorphPage(allowLayoutShift = true)
                schedulePersist()
            }
        }
    }

    private fun startLoops() {
        viewModelScope.launch {
            while (true) {
                delay(650L)
                val current = _organismState.value
                if (current.running) {
                    // Heartbeat tick updates values without moving/collapsing cards underneath the user's finger
                    val msg = organism.dispatch(OrganismEvent.Step, record = true)
                    _organismState.update { prev -> buildOrganismUiState(msg, prev) }
                    recomputeMorphPage(allowLayoutShift = false)
                    val snap = _organismState.value.snapshot
                    if (current.autoManifestOnPressure && snap.pressure >= 0.99) {
                        manifestDeterministicState()
                    }
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(45L)
                _morphState.update { HexaMorphEngine.stepPhysics(it) }
            }
        }
    }

    private fun buildOrganismUiState(
        status: String = _organismState.valueOrNull()?.statusBanner ?: "Live",
        prev: OrganismUiState? = null,
    ): OrganismUiState {
        val snap = organism.snapshot()
        val edges = organism.body.units.flatMap { u ->
            u.bonds.filter { it.a == u.id }.map { it.a to it.b }
        }
        val tissueMap = organism.cells.mapValues { it.value.tissue }
        val lesson = FormOntologyEngine.buildLesson(
            pieces = snap.surfacePieces,
            automata = _morphState.valueOrNull()?.automata.orEmpty(),
            availablePrimitives = organism.body.basePrimitives.keys + organism.body.localPrimitives.keys,
        )
        hardwareBridge.updateHumParams(snap.dimActivation["Being"] ?: 0.3f, snap.bins)
        return OrganismUiState(
            snapshot = snap,
            units = organism.body.units.toList(),
            bonds = edges,
            unitTissue = tissueMap,
            running = prev?.running ?: true,
            autoManifestOnPressure = prev?.autoManifestOnPressure ?: false,
            palette = prev?.palette ?: PaletteVariant.CORAL,
            humOn = prev?.humOn ?: false,
            speechOn = prev?.speechOn ?: false,
            accelOn = prev?.accelOn ?: false,
            lightOn = prev?.lightOn ?: false,
            statusBanner = status,
            lastPieceOutput = prev?.lastPieceOutput ?: "",
            storageStatus = prev?.storageStatus ?: "Room SQLite",
            sceneTone = organism.body.sceneTone.toFloat(),
            buttonLesson = lesson,
        )
    }

    private fun MutableStateFlow<OrganismUiState>.valueOrNull(): OrganismUiState? =
        runCatching { value }.getOrNull()

    private fun MutableStateFlow<MorphLabState>.valueOrNull(): MorphLabState? =
        runCatching { value }.getOrNull()

    fun dispatchOrganism(event: OrganismEvent, persist: Boolean = true) {
        val msg = organism.dispatch(event, record = true)
        _organismState.update { prev -> buildOrganismUiState(msg, prev) }
        val shouldShift = event is OrganismEvent.Feed || event is OrganismEvent.Utter || event is OrganismEvent.SetPurpose
        if (shouldShift) {
            _vaultState.update { it.copy(lowSpaceModeActive = false) }
        }
        if (event is OrganismEvent.Utter && _organismState.value.speechOn) {
            val snap = _organismState.value.snapshot
            hardwareBridge.speak(
                text = event.text,
                movementRate = snap.dimActivation["Movement"] ?: 0.4f,
                evolutionPitch = snap.dimActivation["Evolution"] ?: 0.4f,
            )
        }
        recomputeMorphPage(allowLayoutShift = shouldShift)
        if (persist) schedulePersist()
    }

    fun toggleRunning() {
        _organismState.update { prev ->
            val next = !prev.running
            prev.copy(
                running = next,
                statusBanner = if (next) "Swarm resumed" else "Swarm paused",
            )
        }
    }

    fun toggleAutoManifest() {
        _organismState.update { prev ->
            prev.copy(autoManifestOnPressure = !prev.autoManifestOnPressure)
        }
    }

    fun cyclePalette() {
        _organismState.update { prev ->
            val vals = PaletteVariant.entries
            val next = vals[(prev.palette.ordinal + 1) % vals.size]
            prev.copy(palette = next)
        }
    }

    fun toggleHum() {
        val next = !_organismState.value.humOn
        hardwareBridge.setHumEnabled(next)
        _organismState.update { it.copy(humOn = next) }
    }

    fun toggleSpeech() {
        val next = !_organismState.value.speechOn
        hardwareBridge.setSpeechEnabled(next)
        _organismState.update { it.copy(speechOn = next) }
    }

    fun toggleAccelSensor() {
        val want = !_organismState.value.accelOn
        val ok = hardwareBridge.setAccelEnabled(want)
        if (!want) dispatchOrganism(OrganismEvent.ClearSense(SenseChannel.ACCELERATION.id))
        _organismState.update {
            it.copy(
                accelOn = if (ok) want else false,
                statusBanner = if (ok) {
                    if (want) "Accelerometer sensor live" else "Accelerometer off"
                } else "No accelerometer hardware on device",
            )
        }
    }

    fun toggleLightSensor() {
        val want = !_organismState.value.lightOn
        val ok = hardwareBridge.setLightEnabled(want)
        if (!want) dispatchOrganism(OrganismEvent.ClearSense(SenseChannel.LIGHT.id))
        _organismState.update {
            it.copy(
                lightOn = if (ok) want else false,
                statusBanner = if (ok) {
                    if (want) "Ambient light sensor live" else "Ambient light sensor off"
                } else "No light sensor hardware on device",
            )
        }
    }

    fun triggerVirtualChemicalPulse() {
        val value = (0.35 + abs((organism.body.t * 37) % 65) / 100.0).coerceIn(0.1, 1.0)
        dispatchOrganism(OrganismEvent.Sense(SenseChannel.CHEMICAL.id, value, "virtual"))
    }

    fun feedOrganism(foodId: String) {
        dispatchOrganism(OrganismEvent.Feed(foodId))
        dispatchOrganism(OrganismEvent.Step)
    }

    fun speakToOrganism(text: String, mode: String = "build") {
        val clean = text.trim()
        if (clean.isEmpty()) return
        dispatchOrganism(OrganismEvent.Utter(clean, "human", mode))
        dispatchOrganism(OrganismEvent.Step)
    }

    fun manifestDeterministicState() {
        val s = _organismState.value.snapshot
        val report = "Purpose ${s.purpose.title}: ${s.unitCount} units, ${s.bondCount} bonds, " +
            "${s.surfacePieces.size} morphed pieces, reserve ${"%.1f".format(s.reserve)}, " +
            "feeling ${s.feeling.name}."
        dispatchOrganism(OrganismEvent.Utter(report, "deterministic", "build"))
        dispatchOrganism(OrganismEvent.Step)
    }

    fun pressSurfacePiece(key: String) {
        val result = organism.pressSurfacePiece(key)
        _organismState.update { prev ->
            buildOrganismUiState(result, prev).copy(lastPieceOutput = result)
        }
        recomputeMorphPage(allowLayoutShift = false)
        schedulePersist()
    }

    fun teachSwarmButtons() {
        val wiredPieces = organism.teachButtons()
        _morphState.update { HexaMorphEngine.teachControlButton(it) }
        val lessonSummary = "Taught Swarm Button Ontology ($wiredPieces wired pieces + ${ _morphState.value.automata.size } automata · FOLLOWS:handles-click)"
        _organismState.update { prev ->
            buildOrganismUiState(lessonSummary, prev).copy(lastPieceOutput = lessonSummary)
        }
        recomputeMorphPage(allowLayoutShift = true)
        schedulePersist()
    }

    fun undoLastOrganismAction() {
        val undone = organism.undo(1)
        _organismState.update { prev ->
            buildOrganismUiState(
                if (undone > 0) "Reverted last swarm mutation" else "Nothing to undo",
                prev,
            )
        }
        recomputeMorphPage(allowLayoutShift = true)
        schedulePersist()
    }

    fun resetOrganism() {
        viewModelScope.launch {
            organism = OrganismEngine()
            repeat(3) { organism.dispatch(OrganismEvent.Step, record = true) }
            organism.teachButtons()
            withContext(Dispatchers.IO) { repository.clearJournals() }
            expandedNodeIds.clear()
            collapsedNodeIds.clear()
            suppressedRecipes.clear()
            _organismState.update { prev ->
                buildOrganismUiState("Fresh organism initialized", prev)
                    .copy(lastPieceOutput = "", storageStatus = "Room SQLite · cleared & reset")
            }
            recomputeMorphPage(allowLayoutShift = true)
            schedulePersist()
        }
    }

    fun buildExportJournalJson(): String = json.encodeToString(organism.exportJournal())

    private fun schedulePersist() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(300L)
            val export = organism.exportJournal()
            val encoded = json.encodeToString(export)
            val record = JournalRecordEntity(
                id = "current",
                purposeName = export.purpose,
                customPurpose = export.customPurposeNote,
                journalJson = encoded,
                eventCount = export.events.size,
                updatedAtMs = System.currentTimeMillis(),
            )
            withContext(Dispatchers.IO) {
                repository.saveJournal(record)
            }
            _organismState.update {
                it.copy(storageStatus = "Room SQLite · ${export.events.size} events saved")
            }
        }
    }

    // ---- Morph Lab actions
    fun tapMorphCanvas(nx: Float, ny: Float) {
        val nextMorph = HexaMorphEngine.handleTap(_morphState.value, nx, ny)
        _morphState.value = nextMorph
        val intensity = (0.35 + (nx + ny) * 0.3).coerceIn(0.1, 1.0)
        organism.dispatch(OrganismEvent.Sense(SenseChannel.MOTION.id, intensity, "morph"), record = false)
        _organismState.update { prev ->
            buildOrganismUiState(nextMorph.lastEvent, prev).copy(lastPieceOutput = nextMorph.lastEvent)
        }
        recomputeMorphPage(allowLayoutShift = false)
    }

    fun stepMorphAutomaton(id: String) {
        val nextMorph = HexaMorphEngine.stepAutomaton(_morphState.value, id)
        _morphState.value = nextMorph
        val hit = nextMorph.automata.find { it.id == id }
        val delta = if (hit != null && hit.state % 2 == 1) 0.25 else -0.1
        organism.dispatch(OrganismEvent.Feedback(delta), record = false)
        organism.dispatch(OrganismEvent.Step, record = false)
        _organismState.update { prev ->
            buildOrganismUiState(nextMorph.lastEvent, prev).copy(lastPieceOutput = nextMorph.lastEvent)
        }
        recomputeMorphPage(allowLayoutShift = false)
    }

    fun stepAllMorphAutomata() {
        val nextMorph = HexaMorphEngine.stepAllAutomata(_morphState.value)
        _morphState.value = nextMorph
        organism.dispatch(OrganismEvent.Step, record = false)
        _organismState.update { prev ->
            buildOrganismUiState(nextMorph.lastEvent, prev).copy(lastPieceOutput = nextMorph.lastEvent)
        }
        recomputeMorphPage(allowLayoutShift = false)
    }

    fun seedMorphCluster() {
        _morphState.update { cur ->
            val nextUnits = HexaMorphEngine.spawnUnits(cur.units, 0.5f, 0.5f, 10)
            cur.copy(
                units = nextUnits,
                lastEvent = "Seeded 10 primitive units (${nextUnits.size} total)",
            )
        }
    }

    fun clearMorphCanvas() {
        _morphState.update {
            MorphLabState(lastEvent = "Cleared canvas · Tap to seed primitive units")
        }
        recomputeMorphPage(allowLayoutShift = false)
    }

    // ---- HexCodec, Ternary & Temporal actions
    fun updateHexAddress(
        dimensionIdx: Int = _hexState.value.dimensionIdx,
        planetIdx: Int = _hexState.value.planetIdx,
        house: Int = _hexState.value.house,
        second: Int = _hexState.value.second,
        positionArcSec: Int = _hexState.value.positionArcSec,
    ) {
        _hexState.update {
            it.copy(
                dimensionIdx = dimensionIdx.coerceIn(0, 4),
                planetIdx = planetIdx.coerceIn(0, 12),
                house = house.coerceIn(1, 12),
                second = second.coerceIn(0, 59),
                positionArcSec = ((positionArcSec % HexCodecEngine.ARCSEC_PER_CIRCLE) + HexCodecEngine.ARCSEC_PER_CIRCLE) % HexCodecEngine.ARCSEC_PER_CIRCLE,
            )
        }
    }

    fun stepHexAddress(delta: Long) {
        val cur = _hexState.value
        val addr = HexCodecEngine.HexAddress(cur.dimensionIdx, cur.planetIdx, cur.house, cur.second, cur.positionArcSec)
        val next = addr.step(delta)
        updateHexAddress(next.dimension, next.planet, next.house, next.second, next.position)
    }

    fun selectBlockPreset(name: String) {
        val block = HexCodecEngine.presetBlock(name)
        recomputeBlockCodec(_hexState.value.copy(selectedPreset = name, originalBlock = block))
    }

    fun toggleBlockCell(y: Int, x: Int) {
        val cur = _hexState.value.originalBlock.map { it.copyOf() }.toTypedArray()
        cur[y][x] = if (cur[y][x] > 128.0) 15.0 else 245.0
        recomputeBlockCodec(_hexState.value.copy(selectedPreset = "Custom", originalBlock = cur))
    }

    fun selectCodecTier(tier: HexCodecEngine.CodecTier) {
        recomputeBlockCodec(_hexState.value.copy(tier = tier))
    }

    private fun recomputeBlockCodec(next: HexCodecUiState) {
        val enc = HexCodecEngine.encodeBlock(next.originalBlock, next.tier, next.keepTerms)
        val dec = HexCodecEngine.decodeBlock(enc, next.tier)
        val p = HexCodecEngine.psnr(next.originalBlock, dec)
        _hexState.value = next.copy(encoded = enc, decodedBlock = dec, psnrDb = p)
    }

    fun setTrits(a: Int, b: Int) {
        _hexState.update { it.copy(tritA = a.coerceIn(-1, 1), tritB = b.coerceIn(-1, 1)) }
    }

    fun fireTemporalGate(event: String) {
        val out = temporalGate.fire(event)
        _hexState.update {
            it.copy(
                temporalOutput = out,
                temporalState = temporalGate.stateLabel,
                temporalSites = temporalGate.sites.toSet(),
                temporalHistory = temporalGate.history.toList(),
            )
        }
    }

    fun resetTemporalGate() {
        temporalGate.reset()
        _hexState.update {
            it.copy(
                temporalOutput = null,
                temporalState = temporalGate.stateLabel,
                temporalSites = temporalGate.sites.toSet(),
                temporalHistory = emptyList(),
            )
        }
    }

    // ---- Codex (Human Design + Morphology + AutoCode VM + Klein + World)
    private fun buildInitialCodexState(): CodexUiState {
        return computeCodexState(1994, 6, 15, 14, 0, "parry duel and open door")
    }

    private fun computeCodexState(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        presetIdx: Int,
        customPrompt: String,
    ): CodexUiState {
        val epoch = HumanDesignEngine.birthDateToEpochDays(year, month, day, hour, 0)
        val playerChart = HumanDesignEngine.generateChart("player", "Wayfarer", "Navigator", "Meridian Plaza", epoch)
        val companionChart = HumanDesignEngine.generateChart(
            "companion",
            "Orin",
            "Chronicler",
            "Astrolabe Lodge",
            HumanDesignEngine.npcSeedToEpochDays("Orin:$year:$month"),
        )
        val presetPair = DocumentIngestor.CURATED_PRESETS[presetIdx.coerceIn(0, DocumentIngestor.CURATED_PRESETS.lastIndex)]
        val source = presetPair.second
        val inference = KleinGrammarEngine.inferFromSources(
            seed = year.toLong() * 31L + month * 7L + day,
            sources = listOf(source),
            genres = setOf(AdventureGenre.COMEDY, AdventureGenre.MYSTERY, AdventureGenre.SCI_FI),
        )
        val seed = year.toLong() * 100L + day
        val (infra, net) = MorphologySwarmEngine.buildInfrastructure(seed, playerChart, source.extractedKeywords)
        resonanceNet = net
        val rules = MechanicSandbox.compileSemanticMechanics(seed, playerChart, inference.deepRules.map { it.id })
        val tests = MechanicSandbox.runFormalTests(rules, playerChart)
        val sandbox = SandboxState(actorChart = playerChart, targetResonance = 0.72f)
        val world = WorldGenerator.generateWorld(
            seed = seed,
            universeTitle = presetPair.first,
            characterSeeds = listOf(
                Triple("Wayfarer", "Protagonist", playerChart),
                Triple("Orin", "Companion", companionChart),
            ),
            inspirationPalette = emptyList(),
            weather = WeatherMode.CLEAR_TWILIGHT,
        )
        val chapters = AutoNovelPipeline.generateOpeningChapters(
            seed = seed,
            universeTitle = presetPair.first,
            sources = listOf(source),
            genres = setOf(AdventureGenre.COMEDY, AdventureGenre.MYSTERY),
            adaptationMode = AdaptationMode.INSPIRED,
            characters = listOf(
                NovelCharacterBrief("player", "Wayfarer", "Navigator", playerChart),
                NovelCharacterBrief("companion", "Orin", "Chronicler", companionChart),
            ),
            inference = inference,
            worldLocationNames = world.locationNames,
        )
        val visual = TzolskinVisualEncoder.encode("player", playerChart, playerChart.primaryAddress)
        val meshBundle = ProceduralMeshBuilder.buildHumanoidBundle(visual)
        val eval = AutonomousEvaluator.evaluateUniverse(
            chapters = chapters,
            testResults = tests,
            pathConnected = world.pathConnected,
            interactivePropCount = world.props.size,
            allMeshesFinite = meshBundle.torsoAndPelvis.isFiniteAndValid() && meshBundle.headAndHair.isFiniteAndValid(),
            allAddressesValid = true,
            movementBoundsValid = SkeletonAnimator.solvePose("idle", 0f, 0f).isWithinAnatomicalBounds(),
        )
        return CodexUiState(
            birthYear = year,
            birthMonth = month,
            birthDay = day,
            birthHour = hour,
            presetIndex = presetIdx,
            customRulePrompt = customPrompt,
            chart = playerChart,
            swarmInfra = infra,
            rules = rules,
            sandboxState = sandbox,
            testResults = tests,
            inference = inference,
            chapters = chapters,
            worldState = world,
            evaluationReport = eval,
        )
    }

    fun updateBirthData(year: Int, month: Int, day: Int, hour: Int) {
        val cur = _codexState.value
        val next = computeCodexState(
            year.coerceIn(1920, 2030),
            month.coerceIn(1, 12),
            day.coerceIn(1, 28),
            hour.coerceIn(0, 23),
            cur.presetIndex,
            cur.customRulePrompt,
        )
        _codexState.value = next
    }

    fun selectCodexPreset(index: Int) {
        val cur = _codexState.value
        _codexState.value = computeCodexState(
            cur.birthYear,
            cur.birthMonth,
            cur.birthDay,
            cur.birthHour,
            index,
            cur.customRulePrompt,
        )
    }

    fun alignOrganismWithNatalChart() {
        val chart = _codexState.value.chart
        val gateName = HumanDesignEngine.GATE_NAMES[chart.primaryAddress.gate] ?: "Gate ${chart.primaryAddress.gate}"
        val directive = "${chart.type.title} Gate ${chart.primaryAddress.gate} $gateName ${chart.profile}"
        dispatchOrganism(OrganismEvent.SetPurpose(OrganismPurpose.ONTOLOGY_ALIGN.name, directive))
        dispatchOrganism(OrganismEvent.Step)
    }

    fun reinforceNetwork(outcomeIndex: Int, reward: Float) {
        val net = resonanceNet ?: return
        val cur = _codexState.value
        net.reinforce(cur.chart, outcomeIndex, reward)
        val out = net.forward(cur.chart)
        val summary = "Humor=${"%.2f".format(out[0])} · Diplomacy=${"%.2f".format(out[1])} · Boldness=${"%.2f".format(out[2])} · Inquiry=${"%.2f".format(out[3])}"
        _codexState.update {
            it.copy(
                swarmInfra = it.swarmInfra.copy(resonanceWeightsSummary = summary),
                lastRuleMessage = "Hebbian weights updated (${if (reward > 0) "+" else "−"})",
            )
        }
    }

    fun executeSandboxRule(rule: MechanicRule) {
        val cur = _codexState.value
        val nextSandbox = MechanicSandbox.executeRule(rule, cur.sandboxState)
        val nextPose = SkeletonAnimator.solvePose(nextSandbox.activeMotionTag, cur.worldState.simTimeSec + 0.8f, 1.2f)
        _codexState.update {
            it.copy(
                sandboxState = nextSandbox,
                selectedPoseTag = nextSandbox.activeMotionTag,
                posePreview = nextPose,
                lastRuleMessage = "Executed ${rule.name}: steps=${nextSandbox.executionSteps}, pose=${nextSandbox.activeMotionTag}",
            )
        }
    }

    fun compileCustomRule(description: String) {
        val clean = description.trim()
        if (clean.isEmpty()) return
        val cur = _codexState.value
        val newRule = MechanicSandbox.compileFromSemanticDescription(cur.birthYear.toLong(), clean, cur.rules.size)
        val updatedRules = cur.rules + newRule
        val tests = MechanicSandbox.runFormalTests(updatedRules, cur.chart)
        val nextEval = AutonomousEvaluator.evaluateUniverse(
            chapters = cur.chapters,
            testResults = tests,
            pathConnected = cur.worldState.pathConnected,
            interactivePropCount = cur.worldState.props.size,
            allMeshesFinite = true,
            allAddressesValid = true,
            movementBoundsValid = cur.posePreview.isWithinAnatomicalBounds(),
        )
        _codexState.update {
            it.copy(
                customRulePrompt = clean,
                rules = updatedRules,
                testResults = tests,
                evaluationReport = nextEval,
                lastRuleMessage = "Compiled '${newRule.name}' (${newRule.trigger.name})",
            )
        }
    }

    fun runEvaluatorAndSave() {
        val cur = _codexState.value
        val tests = MechanicSandbox.runFormalTests(cur.rules, cur.chart)
        val report = AutonomousEvaluator.evaluateUniverse(
            chapters = cur.chapters,
            testResults = tests,
            pathConnected = cur.worldState.pathConnected,
            interactivePropCount = cur.worldState.props.size,
            allMeshesFinite = true,
            allAddressesValid = true,
            movementBoundsValid = cur.posePreview.isWithinAnatomicalBounds(),
        )
        _codexState.update {
            it.copy(
                testResults = tests,
                evaluationReport = report,
                lastRuleMessage = if (report.accepted) {
                    "ACCEPTED · Overall ${(report.overallScore * 100).toInt()}% · STL ${(report.stlRobustness * 100).toInt()}%"
                } else {
                    "BLOCKED · Failed mandatory gate"
                },
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordEvaluation(
                CodexEvaluationEntity(
                    timestampMs = System.currentTimeMillis(),
                    universeTitle = cur.worldState.universeTitle,
                    accepted = report.accepted,
                    overallScore = report.overallScore,
                    stlRobustness = report.stlRobustness,
                    summary = "${tests.count { it.passed }}/${tests.size} VM tests · ${cur.worldState.generatedChunks.size} chunks",
                )
            )
        }
    }

    fun stepCodexWorld(moveX: Float, moveZ: Float) {
        _codexState.update { cur ->
            var w = cur.worldState
            repeat(6) {
                w = WorldGenerator.stepSimulation(w, 0.045f, moveX, moveZ)
            }
            val pose = SkeletonAnimator.solvePose(w.player.actionTag, w.simTimeSec, w.player.speed)
            cur.copy(
                worldState = w,
                selectedPoseTag = w.player.actionTag,
                posePreview = pose,
                lastRuleMessage = "Streamed ${w.generatedChunks.size} chunks · player=(${"%.1f".format(w.player.x)}, ${"%.1f".format(w.player.z)})",
            )
        }
        refreshDeck()
    }

    fun prevSlide() {
        _deckState.update { cur ->
            val maxIdx = (cur.slides.size - 1).coerceAtLeast(0)
            val next = if (cur.currentSlideIndex <= 0) maxIdx else cur.currentSlideIndex - 1
            cur.copy(currentSlideIndex = next)
        }
    }

    fun nextSlide() {
        _deckState.update { cur ->
            val maxIdx = (cur.slides.size - 1).coerceAtLeast(0)
            val next = if (cur.currentSlideIndex >= maxIdx) 0 else cur.currentSlideIndex + 1
            cur.copy(currentSlideIndex = next)
        }
    }

    fun selectSlide(index: Int) {
        _deckState.update { cur ->
            cur.copy(currentSlideIndex = index.coerceIn(0, (cur.slides.size - 1).coerceAtLeast(0)))
        }
    }

    fun captureCurrentSlide() {
        val snap = _organismState.value.snapshot
        val world = _codexState.value.worldState
        customCapturedSlides += SwarmSlide(
            index = 0,
            title = "Snapshot T${snap.tick}: ${snap.purpose.title}",
            subtitle = "Captured from live Swarm · Feeling ${snap.feeling.name}",
            bullets = listOf(
                "${snap.unitCount} units · ${snap.bondCount} bonds · ${snap.surfacePieces.size} morphed UI pieces",
                "World Pos: (${"%.1f".format(world.player.x)}, ${"%.1f".format(world.player.z)}) · Chunks=${world.generatedChunks.size}",
                "Latest signal: ${_organismState.value.lastPieceOutput.ifBlank { snap.purposeStatus }}",
            ),
            addressBadge = "T${snap.tick}_SNAP",
            accentHex = 0xFFE59AFCL,
        )
        refreshDeck()
        _deckState.update { it.copy(currentSlideIndex = (it.slides.size - 1).coerceAtLeast(0)) }
    }

    fun morphIntoTargetForm(target: InterfaceRecipeId) {
        suppressedRecipes.remove(target)
        pinnedRecipes.add(target)
        val targetNodeId = "iface_${target.name}"
        collapsedNodeIds.remove(targetNodeId)
        expandedNodeIds.add(targetNodeId)
        _vaultState.update { it.copy(lowSpaceModeActive = false) }
        recomputeMorphPage(allowLayoutShift = true)
    }

    // ---- Zero-Backend File Ingestion, Ontological Addressing & Low-Space Vault ----

    private fun observeRecipeVault() {
        viewModelScope.launch {
            repository.recipes.collectLatest { entities ->
                if (entities.isEmpty()) {
                    // Seed one local starter dormant recipe from the curated seed so users see how Swarm reconstitution works
                    val starter = DocumentIngestor.CURATED_PRESETS.first()
                    val src = starter.second
                    val recipe = AddressRecipeEngine.ingestAndAddress(
                        title = src.title,
                        sourceKind = "Preset",
                        rawText = src.extractedText,
                        rawBytes = src.extractedText.toByteArray(Charsets.UTF_8),
                        keywords = src.extractedKeywords,
                        entities = src.extractedEntities,
                    )
                    val encoded = json.encodeToString(recipe)
                    withContext(Dispatchers.IO) {
                        repository.saveRecipe(
                            AddressRecipeEntity(
                                id = recipe.id,
                                title = recipe.title,
                                sourceKind = recipe.sourceKind,
                                sha256 = recipe.sha256,
                                packedAddressHex = recipe.packedAddressHex,
                                compactCode = recipe.compactCode,
                                originalBytes = recipe.originalBytes,
                                recipeBytes = encoded.length,
                                recipeJson = encoded,
                                cachedPayload = null, // stored dormant right away to demonstrate space savings
                                isDormant = true,
                                updatedAtMs = System.currentTimeMillis(),
                            )
                        )
                    }
                    return@collectLatest
                }
                val parsed = entities.mapNotNull { e ->
                    runCatching {
                        val r = json.decodeFromString<AddressRecipe>(e.recipeJson)
                        RecipeEntryUi(
                            recipe = r,
                            isDormant = e.isDormant,
                            hasCachedPayload = e.cachedPayload != null,
                            recipeBytes = e.recipeBytes,
                        )
                    }.getOrNull()
                }
                val reclaimed = entities.filter { it.cachedPayload == null }.sumOf { (it.originalBytes - it.recipeBytes).coerceAtLeast(0).toLong() }
                _vaultState.update {
                    it.copy(
                        entries = parsed,
                        reclaimedBytes = reclaimed,
                    )
                }
                recomputeMorphPage()
            }
        }
    }

    fun ingestDocumentUri(uri: Uri, displayName: String) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val rawBytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes().take(1_500_000).toByteArray() } ?: ByteArray(0)
                    val parsed = DocumentIngestor.ingestDocumentUri(app, uri, displayName)
                    val recipe = AddressRecipeEngine.ingestAndAddress(
                        title = displayName,
                        sourceKind = parsed.kind,
                        rawText = parsed.extractedText,
                        rawBytes = rawBytes,
                        keywords = parsed.extractedKeywords,
                        entities = parsed.extractedEntities,
                    )
                    val encoded = json.encodeToString(recipe)
                    val entity = AddressRecipeEntity(
                        id = recipe.id,
                        title = recipe.title,
                        sourceKind = recipe.sourceKind,
                        sha256 = recipe.sha256,
                        packedAddressHex = recipe.packedAddressHex,
                        compactCode = recipe.compactCode,
                        originalBytes = recipe.originalBytes,
                        recipeBytes = encoded.length,
                        recipeJson = encoded,
                        cachedPayload = parsed.extractedText.take(24_000),
                        isDormant = false,
                        updatedAtMs = System.currentTimeMillis(),
                    )
                    repository.saveRecipe(entity)
                    recipe
                }
            }
            result.onSuccess { recipe ->
                materializeRecipeInternal(recipe, markDb = false)
                _vaultState.update {
                    it.copy(
                        lowSpaceModeActive = false,
                        vaultStatus = "Ingested '${recipe.title}' -> ${recipe.packedAddressHex} (${recipe.compactCode})",
                    )
                }
            }.onFailure { err ->
                _vaultState.update {
                    it.copy(vaultStatus = "Ingestion failed: ${err.message ?: "unreadable file"}")
                }
            }
        }
    }

    fun ingestTextArtifact(title: String, rawText: String) {
        val cleanText = rawText.trim()
        if (cleanText.isEmpty()) return
        val cleanTitle = title.trim().ifBlank { "Snippet_${System.currentTimeMillis() % 10000}" }
        viewModelScope.launch {
            val recipe = withContext(Dispatchers.Default) {
                val parsed = DocumentIngestor.fromTextPrompt(cleanTitle, cleanText)
                AddressRecipeEngine.ingestAndAddress(
                    title = cleanTitle,
                    sourceKind = "Snippet",
                    rawText = cleanText,
                    rawBytes = cleanText.toByteArray(Charsets.UTF_8),
                    keywords = parsed.extractedKeywords,
                    entities = parsed.extractedEntities,
                )
            }
            val encoded = json.encodeToString(recipe)
            withContext(Dispatchers.IO) {
                repository.saveRecipe(
                    AddressRecipeEntity(
                        id = recipe.id,
                        title = recipe.title,
                        sourceKind = recipe.sourceKind,
                        sha256 = recipe.sha256,
                        packedAddressHex = recipe.packedAddressHex,
                        compactCode = recipe.compactCode,
                        originalBytes = recipe.originalBytes,
                        recipeBytes = encoded.length,
                        recipeJson = encoded,
                        cachedPayload = cleanText.take(24_000),
                        isDormant = false,
                        updatedAtMs = System.currentTimeMillis(),
                    )
                )
            }
            materializeRecipeInternal(recipe, markDb = false)
            _vaultState.update {
                it.copy(
                    lowSpaceModeActive = false,
                    vaultStatus = "Addressed '$cleanTitle' -> ${recipe.packedAddressHex} (${recipe.componentSpecs.size} components)",
                )
            }
        }
    }

    fun purgeRecipePayload(recipeId: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.evictRecipePayload(recipeId) }
            val cleared = organism.purgeToDormantMode()
            _morphState.value = HexaMorphEngine.purgeToDormant()
            expandedNodeIds.clear()
            suppressedRecipes.clear()
            _organismState.update {
                buildOrganismUiState(
                    "Deleted payload · remembered Ontological Address Recipe in Room",
                    it,
                )
            }
            _vaultState.update {
                it.copy(
                    activeBuild = null,
                    lowSpaceModeActive = true,
                    vaultStatus = "Payload purged ($cleared active pieces evicted). Compact Address Recipe kept in Room.",
                )
            }
            recomputeMorphPage()
            schedulePersist()
        }
    }

    fun purgeAllToLowSpace() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.evictAllPayloads() }
            val cleared = organism.purgeToDormantMode()
            _morphState.value = HexaMorphEngine.purgeToDormant()
            expandedNodeIds.clear()
            suppressedRecipes.clear()
            _organismState.update {
                buildOrganismUiState(
                    "Low-space purge complete · Whole page collapsed to Minimal Seed",
                    it,
                )
            }
            _vaultState.update {
                it.copy(
                    activeBuild = null,
                    lowSpaceModeActive = true,
                    vaultStatus = "All payloads & non-pinned UI evicted ($cleared pieces cleared). Compact recipes saved in Room.",
                )
            }
            recomputeMorphPage()
            schedulePersist()
        }
    }

    fun materializeRecipeViaSwarm(recipeId: String) {
        viewModelScope.launch {
            val entity = withContext(Dispatchers.IO) { repository.getRecipeById(recipeId) } ?: return@launch
            val recipe = runCatching { json.decodeFromString<AddressRecipe>(entity.recipeJson) }.getOrNull() ?: return@launch
            withContext(Dispatchers.IO) { repository.markMaterialized(recipeId) }
            materializeRecipeInternal(recipe, markDb = false)
        }
    }

    private fun materializeRecipeInternal(recipe: AddressRecipe, markDb: Boolean) {
        val build = AddressRecipeEngine.materializeFromRecipe(recipe)
        val count = organism.materializeFromRecipe(recipe)
        organism.dispatch(OrganismEvent.Step, record = true)

        // Synchronize MorphLab -> spawn/morph the recipe's components & connections
        _morphState.update { HexaMorphEngine.materializeFromRecipe(it, recipe) }

        // Synchronize HexCodec -> jump 36-bit coordinate & Walsh block to the recipe's address
        val u = build.unpackedAddress
        val dec = build.reconstructedBlock
        val enc = HexCodecEngine.EncodedBlockState(
            fill = recipe.walshFill,
            terms = AddressRecipeEngine.decodeTerms(recipe.walshTermsEncoded),
        )
        _hexState.update {
            it.copy(
                dimensionIdx = u.dimension,
                planetIdx = u.planet,
                house = u.house,
                second = u.second,
                positionArcSec = u.position,
                selectedPreset = "Recipe ${recipe.packedAddressHex}",
                originalBlock = dec,
                encoded = enc,
                decodedBlock = dec,
                psnrDb = Double.POSITIVE_INFINITY,
            )
        }

        // Synchronize Codex -> compile mechanic rules representing the recipe's connections
        val ruleDesc = "${recipe.title.take(24)} ${recipe.componentSpecs.firstOrNull().orEmpty()}"
        compileCustomRule(ruleDesc)

        _organismState.update {
            buildOrganismUiState(
                "Swarm materialized '${recipe.title}' (${count} components/connections) @ ${recipe.packedAddressHex}",
                it,
            )
        }
        _vaultState.update {
            it.copy(
                activeBuild = build,
                lowSpaceModeActive = false,
                vaultStatus = "Materialized '${recipe.title}' from ${recipe.packedAddressHex} (${build.recipe.componentSpecs.size} components, ${build.recipe.connectionSpecs.size} connections)",
            )
        }
        if (markDb) {
            viewModelScope.launch(Dispatchers.IO) { repository.markMaterialized(recipe.id) }
        }
        recomputeMorphPage()
        schedulePersist()
    }

    fun deleteRecipe(recipeId: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.deleteRecipe(recipeId) }
            _vaultState.update { cur ->
                val clearActive = if (cur.activeBuild?.recipe?.id == recipeId) null else cur.activeBuild
                cur.copy(activeBuild = clearActive, vaultStatus = "Removed recipe from Room Vault")
            }
            recomputeMorphPage()
        }
    }

    // ---- Whole-Page Morphology & Separate Developer / Recovery Controls ----

    fun toggleNodeForm(nodeId: String) {
        if (nodeId in expandedNodeIds) {
            expandedNodeIds.remove(nodeId)
            collapsedNodeIds.add(nodeId)
        } else {
            collapsedNodeIds.remove(nodeId)
            expandedNodeIds.add(nodeId)
        }
        recomputeMorphPage()
    }

    fun dismissNodeToDormant(recipeId: InterfaceRecipeId) {
        val id = "iface_${recipeId.name}"
        expandedNodeIds.remove(id)
        collapsedNodeIds.remove(id)
        pinnedRecipes.remove(recipeId)
        suppressedRecipes.add(recipeId)
        recomputeMorphPage()
    }

    fun toggleDevPin(recipeId: InterfaceRecipeId) {
        suppressedRecipes.remove(recipeId)
        if (recipeId in pinnedRecipes) {
            pinnedRecipes.remove(recipeId)
        } else {
            pinnedRecipes.add(recipeId)
        }
        recomputeMorphPage()
    }

    fun toggleAutoMorph(enabled: Boolean) {
        autoMorphEnabled = enabled
        recomputeMorphPage()
    }

    fun wakeFromMinimalSeed() {
        _vaultState.update {
            it.copy(
                lowSpaceModeActive = false,
                vaultStatus = "Swarm awakened · re-evaluating Ontological Interface Recipes",
            )
        }
        suppressedRecipes.clear()
        dispatchOrganism(OrganismEvent.Step, persist = true)
    }

    fun triggerSwarmReorganize() {
        suppressedRecipes.clear()
        _vaultState.update { it.copy(lowSpaceModeActive = false) }
        dispatchOrganism(OrganismEvent.Step, persist = true)
    }

    override fun onCleared() {
        super.onCleared()
        hardwareBridge.release()
    }
}
