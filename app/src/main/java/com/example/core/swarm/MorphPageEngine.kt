package com.example.core.swarm

import com.example.core.ontology.HumanDesignChart
import com.example.core.ontology.OntologicalAddress
import com.example.core.ontology.OntologicalPillar
import com.example.core.ontology.PlanetaryBody
import com.example.ui.RecipeVaultState
import kotlin.math.abs

/**
 * Catalog of all former fixed UI components converted into swappable Ontological Interface Recipes.
 * Instead of permanently occupying screen layout, the Swarm decides whether, where, when, and why
 * each recipe materializes (or stays dormant to save memory/space).
 */
enum class InterfaceRecipeId(
    val title: String,
    val pillar: OntologicalPillar,
    val planetary: PlanetaryBody,
    val preferredGate: Int,
    val compactBytes: Int,
    val summary: String,
) {
    ORGANISM_BODY(
        title = "Swarm Body & Bonds",
        pillar = OntologicalPillar.BEING,
        planetary = PlanetaryBody.EARTH,
        preferredGate = 2,
        compactBytes = 420,
        summary = "Live interactive particle-filament projection & tactile sensory field",
    ),
    SURFACE_PIECES(
        title = "Morphed Surface Pieces",
        pillar = OntologicalPillar.DESIGN,
        planetary = PlanetaryBody.MARS,
        preferredGate = 34,
        compactBytes = 310,
        summary = "Bonded clusters compiled into clickable UI buttons, cards & sparklines",
    ),
    PURPOSE_DIRECTIVE(
        title = "Purpose & Telemetry",
        pillar = OntologicalPillar.SPACE,
        planetary = PlanetaryBody.SUN,
        preferredGate = 1,
        compactBytes = 240,
        summary = "Active goal alignment, energy reserve, tissue & dimensional balance",
    ),
    NUTRIENT_METABOLISM(
        title = "Nutrient Metabolism",
        pillar = OntologicalPillar.BEING,
        planetary = PlanetaryBody.MOON,
        preferredGate = 27,
        compactBytes = 280,
        summary = "Feed nutrient packets & tune Hebbian resonance/dissonance weights",
    ),
    THROAT_UTTERANCE(
        title = "Throat · Directives",
        pillar = OntologicalPillar.EVOLUTION,
        planetary = PlanetaryBody.MERCURY,
        preferredGate = 23,
        compactBytes = 290,
        summary = "Speak words/commands as build/respond/fix material for the swarm",
    ),
    ENV_SENSES(
        title = "Environmental Senses",
        pillar = OntologicalPillar.BEING,
        planetary = PlanetaryBody.VENUS,
        preferredGate = 46,
        compactBytes = 260,
        summary = "Live IMU accelerometer, ambient light, chemical pulse & color palette",
    ),
    FILE_VAULT(
        title = "Address Recipe Vault",
        pillar = OntologicalPillar.EVOLUTION,
        planetary = PlanetaryBody.SATURN,
        preferredGate = 41,
        compactBytes = 350,
        summary = "Ingest local files -> 36-bit Ontological Addresses -> purge/materialize on demand",
    ),
    MORPH_LAB(
        title = "HexaSwarm Morph Field",
        pillar = OntologicalPillar.MOVEMENT,
        planetary = PlanetaryBody.URANUS,
        preferredGate = 51,
        compactBytes = 380,
        summary = "Tap-to-seed clusters & morph physical TOGGLE/COUNTER/FSM automata",
    ),
    HEX_ADDRESS_EXPLORER(
        title = "36-Bit HexAddress",
        pillar = OntologicalPillar.SPACE,
        planetary = PlanetaryBody.JUPITER,
        preferredGate = 11,
        compactBytes = 300,
        summary = "5-radix 13-tier ontological coordinate navigator across 60.65B states",
    ),
    WALSH_BLOCK_CODEC(
        title = "Walsh Spectral Codec",
        pillar = OntologicalPillar.DESIGN,
        planetary = PlanetaryBody.NEPTUNE,
        preferredGate = 48,
        compactBytes = 340,
        summary = "Editable 8×8 pixel transform, hexagram spectral terms & PSNR readout",
    ),
    TERNARY_TEMPORAL_ALU(
        title = "Ternary & TemporalGate",
        pillar = OntologicalPillar.MOVEMENT,
        planetary = PlanetaryBody.PLUTO,
        preferredGate = 60,
        compactBytes = 295,
        summary = "Balanced ternary (-1/0/+1) ALU & order-sensitive attA/attB excision gate",
    ),
    HUMAN_DESIGN_GRAPH(
        title = "Natal BodyGraph",
        pillar = OntologicalPillar.DESIGN,
        planetary = PlanetaryBody.NORTH_NODE,
        preferredGate = 13,
        compactBytes = 390,
        summary = "9-center chart, active channels, Incarnation Cross & Variables",
    ),
    RESONANCE_ATO_NET(
        title = "ATO & Hebbian Net",
        pillar = OntologicalPillar.EVOLUTION,
        planetary = PlanetaryBody.SOUTH_NODE,
        preferredGate = 44,
        compactBytes = 320,
        summary = "Selective atomic capability weaving & online Hebbian weights",
    ),
    AUTOCODE_VM_GATES(
        title = "AutoCode VM & STL Gates",
        pillar = OntologicalPillar.DESIGN,
        planetary = PlanetaryBody.SATURN,
        preferredGate = 63,
        compactBytes = 410,
        summary = "Semantic rule compiler, sandbox registers & formal acceptance invariants",
    ),
    WORLD_AUTONOVEL_MAP(
        title = "3D World & Klein Map",
        pillar = OntologicalPillar.SPACE,
        planetary = PlanetaryBody.JUPITER,
        preferredGate = 56,
        compactBytes = 450,
        summary = "Interactive 3D perspective world, articulated avatar, chunks & Klein chapters",
    ),
    PRESENTATION_DECK(
        title = "Swarm Slide Deck",
        pillar = OntologicalPillar.DESIGN,
        planetary = PlanetaryBody.MERCURY,
        preferredGate = 62,
        compactBytes = 310,
        summary = "Simple PowerPoint-style expressive slide sequence compiled from recipes & world state",
    );

    fun ontologicalAddress(tick: Int): OntologicalAddress = OntologicalAddress.addressEntity(
        seed = 104729L + ordinal * 97L,
        entityId = "iface_${name.lowercase()}",
        dimension = pillar,
        whoLabel = title,
        whatLabel = summary.take(28),
        whereLabel = "${pillar.label}Zone",
        whenLabel = "T$tick",
        whyLabel = "Recipe_${name}",
        planetary = planetary,
    )
}

enum class PageZone(val label: String) {
    CROWN("Crown"),
    PRIMARY_FIELD("Primary Field"),
    WEAVE_LEFT("Left Weave"),
    WEAVE_RIGHT("Right Weave"),
    BASAL_DOCK("Basal Dock"),
}

enum class NodeForm(val label: String) {
    COLLAPSED_CHIP("Chip"),
    COMPACT_TILE("Tile"),
    EXPANDED_PANEL("Panel"),
}

enum class MorphLayoutTopology(val label: String, val description: String) {
    MINIMAL_SEED("Minimal Seed", "Low-space dormant state · only essential swarm core kept alive"),
    LINEAR_STREAM("Kinetic Stream", "Movement-dominant ordered sequence"),
    DUAL_WEAVE("Dual Weave", "Evolution/Design bilateral pairing across the page"),
    HEX_MATRIX("Hexagonal Matrix", "Being/Space compact multi-tile grid"),
    FULL_MANIFEST("Full Manifest", "High-pressure expanded surface across all active pillars"),
}

data class MaterializedPageNode(
    val id: String,
    val recipeId: InterfaceRecipeId?,
    val userRecipe: AddressRecipe?,
    val title: String,
    val subtitle: String,
    val address: OntologicalAddress,
    val zone: PageZone,
    val form: NodeForm,
    val resonanceScore: Float,
    val whenTrigger: String,
    val wherePlacement: String,
    val whyReason: String,
    val pinnedByDev: Boolean,
    val accentHex: Long,
)

data class MorphDecisionEntry(
    val tick: Int,
    val verb: String,
    val targetTitle: String,
    val detail: String,
)

data class MorphPageState(
    val topology: MorphLayoutTopology,
    val dominantPillar: OntologicalPillar,
    val nodes: List<MaterializedPageNode>,
    val dormantCatalog: List<InterfaceRecipeId>,
    val decisionLog: List<MorphDecisionEntry>,
    val activeMemoryEstimateBytes: Int,
    val totalCatalogBytes: Int,
    val autoMorphEnabled: Boolean,
    val summaryLine: String,
)

/**
 * Pure deterministic Whole-Page Morphology Engine.
 * Decides WHAT interface recipes materialize, WHERE they sit on the page (zone + form),
 * WHEN they appear/evict, and documents WHY based on Swarm ticks, dimensions, sensory material,
 * natal chart geometry, and active user AddressRecipes.
 */
object MorphPageEngine {

    private val PILLAR_COLORS = mapOf(
        OntologicalPillar.MOVEMENT to 0xFF78DCF4L,
        OntologicalPillar.EVOLUTION to 0xFFE59AFCL,
        OntologicalPillar.BEING to 0xFF7CF2B8L,
        OntologicalPillar.DESIGN to 0xFFFFD28CL,
        OntologicalPillar.SPACE to 0xFF8FB8FFL,
    )

    fun evaluatePage(
        snap: OrganismSnapshot,
        morphState: MorphLabState,
        chart: HumanDesignChart,
        vaultState: RecipeVaultState,
        expandedNodeIds: Set<String>,
        collapsedNodeIds: Set<String>,
        pinnedRecipes: Set<InterfaceRecipeId>,
        suppressedRecipes: Set<InterfaceRecipeId>,
        autoMorphEnabled: Boolean,
        previousNodes: List<MaterializedPageNode> = emptyList(),
        previousLog: List<MorphDecisionEntry> = emptyList(),
        allowLayoutShift: Boolean = true,
    ): MorphPageState {
        val totalCatalogBytes = InterfaceRecipeId.entries.sumOf { it.compactBytes } +
            vaultState.entries.sumOf { it.recipe.originalBytes }

        // Determine dominant ontological pillar from live swarm activations
        val dimEntries = snap.dimActivation
        val dominantLabel = dimEntries.maxByOrNull { it.value }?.key ?: "Design"
        val dominantPillar = OntologicalPillar.entries.find { it.label == dominantLabel }
            ?: OntologicalPillar.DESIGN

        // Check low-space / dormant state
        val isLowSpaceDormant = vaultState.lowSpaceModeActive && pinnedRecipes.isEmpty()

        // If layout shifting is locked (background 650ms heartbeat) and we already have stable nodes,
        // preserve existing topology, zones, and forms so clickable buttons never jump under the user's finger!
        val prevById = previousNodes.associateBy { it.id }

        // Decide whole-page topology
        val topology = when {
            isLowSpaceDormant -> MorphLayoutTopology.MINIMAL_SEED
            !allowLayoutShift && previousNodes.isNotEmpty() -> when {
                snap.pressure >= 0.78 || expandedNodeIds.size >= 3 -> MorphLayoutTopology.FULL_MANIFEST
                previousNodes.any { it.zone == PageZone.WEAVE_LEFT } -> MorphLayoutTopology.DUAL_WEAVE
                dominantPillar == OntologicalPillar.MOVEMENT -> MorphLayoutTopology.LINEAR_STREAM
                else -> MorphLayoutTopology.HEX_MATRIX
            }
            snap.pressure >= 0.78 || expandedNodeIds.size >= 3 -> MorphLayoutTopology.FULL_MANIFEST
            dominantPillar == OntologicalPillar.MOVEMENT -> MorphLayoutTopology.LINEAR_STREAM
            dominantPillar == OntologicalPillar.EVOLUTION || dominantPillar == OntologicalPillar.DESIGN -> MorphLayoutTopology.DUAL_WEAVE
            else -> MorphLayoutTopology.HEX_MATRIX
        }

        val chosen = mutableListOf<MaterializedPageNode>()
        val dormant = mutableListOf<InterfaceRecipeId>()

        if (!isLowSpaceDormant) {
            InterfaceRecipeId.entries.forEach { recipe ->
                val id = "iface_${recipe.name}"
                val prevNode = prevById[id]
                val isPinned = recipe in pinnedRecipes
                val isSuppressed = recipe in suppressedRecipes && !isPinned

                if (isSuppressed) {
                    dormant += recipe
                    return@forEach
                }

                val eval = scoreRecipe(recipe, snap, morphState, chart, vaultState)
                val shouldMaterialize = if (!allowLayoutShift && previousNodes.isNotEmpty()) {
                    prevNode != null || isPinned || (id in expandedNodeIds)
                } else {
                    isPinned || (autoMorphEnabled && eval.score >= eval.threshold) || (id in expandedNodeIds)
                }

                if (!shouldMaterialize) {
                    dormant += recipe
                    return@forEach
                }

                val addr = recipe.ontologicalAddress(snap.tick)
                val zone = if (!allowLayoutShift && prevNode != null) {
                    prevNode.zone
                } else {
                    assignZone(recipe.pillar, eval.score, topology, addr.house)
                }
                val form = when {
                    id in expandedNodeIds -> NodeForm.EXPANDED_PANEL
                    id in collapsedNodeIds -> NodeForm.COLLAPSED_CHIP
                    !allowLayoutShift && prevNode != null -> prevNode.form
                    eval.score >= 0.66f || isPinned -> NodeForm.EXPANDED_PANEL
                    eval.score >= 0.45f -> NodeForm.COMPACT_TILE
                    else -> NodeForm.COLLAPSED_CHIP
                }
                chosen += MaterializedPageNode(
                    id = id,
                    recipeId = recipe,
                    userRecipe = null,
                    title = recipe.title,
                    subtitle = "${recipe.pillar.label} (${recipe.pillar.interrogative}) · G${addr.gate}.${addr.line}",
                    address = addr,
                    zone = zone,
                    form = form,
                    resonanceScore = eval.score,
                    whenTrigger = eval.whenTrigger,
                    wherePlacement = "${zone.label} · ${form.label} (H${addr.house})",
                    whyReason = if (isPinned && eval.score < eval.threshold) {
                        "Pinned by Developer control · ${eval.whyReason}"
                    } else {
                        eval.whyReason
                    },
                    pinnedByDev = isPinned,
                    accentHex = PILLAR_COLORS[recipe.pillar] ?: 0xFF78DCF4L,
                )
            }
        } else {
            dormant.addAll(InterfaceRecipeId.entries)
        }

        // Also materialize any active user-ingested AddressRecipe build directly into the page morphology!
        vaultState.activeBuild?.let { activeBuild ->
            val r = activeBuild.recipe
            val uId = "user_${r.id}"
            val unpacked = activeBuild.unpackedAddress
            val pillar = OntologicalPillar.entries[unpacked.dimension % OntologicalPillar.entries.size]
            val addr = OntologicalAddress.fromLongitude(
                longitudeDeg = (unpacked.position.toDouble() / HexCodecEngine.ARCSEC_PER_CIRCLE) * 360.0,
                planetary = PlanetaryBody.entries[unpacked.planet % PlanetaryBody.entries.size],
                dimension = pillar,
                entityId = r.id,
                whenLabel = "T${snap.tick}",
                whatLabel = r.title,
                whereLabel = "PrimaryField",
                whyLabel = r.packedAddressHex,
                whoLabel = r.sourceKind,
            )
            val form = when {
                uId in collapsedNodeIds -> NodeForm.COLLAPSED_CHIP
                else -> NodeForm.EXPANDED_PANEL
            }
            chosen += MaterializedPageNode(
                id = uId,
                recipeId = null,
                userRecipe = r,
                title = "Swarmed Build: ${r.title}",
                subtitle = "${r.packedAddressHex} · ${r.componentSpecs.size} components",
                address = addr,
                zone = PageZone.PRIMARY_FIELD,
                form = form,
                resonanceScore = 0.99f,
                whenTrigger = "Reconstituted on demand at T${snap.tick}",
                wherePlacement = "Primary Field · ${form.label} (${r.compactCode})",
                whyReason = "User summoned dormant AddressRecipe ${r.packedAddressHex} (${r.primitiveChain.joinToString(">")})",
                pinnedByDev = false,
                accentHex = 0xFF7CF2B8L,
            )
        }

        val prevIndexById = previousNodes.mapIndexed { idx, node -> node.id to idx }.toMap()
        // Sort nodes deterministically within zones; lock previous order during background heartbeats
        val sortedNodes = chosen.sortedWith(
            compareBy<MaterializedPageNode> { it.zone.ordinal }
                .thenBy {
                    if (!allowLayoutShift && prevIndexById.containsKey(it.id)) prevIndexById.getValue(it.id)
                    else Int.MAX_VALUE
                }
                .thenByDescending { it.resonanceScore }
                .thenBy { it.title }
        )

        // Update decision log whenever set of materialized node IDs or topology changes
        val prevIds = previousNodes.map { it.id }.toSet()
        val nextIds = sortedNodes.map { it.id }.toSet()
        val newEntries = mutableListOf<MorphDecisionEntry>()
        (nextIds - prevIds).forEach { addedId ->
            val node = sortedNodes.find { it.id == addedId } ?: return@forEach
            newEntries += MorphDecisionEntry(
                tick = snap.tick,
                verb = "MATERIALIZED",
                targetTitle = node.title,
                detail = "${node.wherePlacement} — ${node.whyReason}",
            )
        }
        (prevIds - nextIds).forEach { removedId ->
            val old = previousNodes.find { it.id == removedId } ?: return@forEach
            newEntries += MorphDecisionEntry(
                tick = snap.tick,
                verb = "DEMATERIALIZED",
                targetTitle = old.title,
                detail = "Returned to compact recipe (${old.recipeId?.compactBytes ?: 320}B) when no longer stimulated",
            )
        }
        val combinedLog = (newEntries + previousLog).take(32)

        val activeBytes = if (isLowSpaceDormant) {
            180 // minimal Swarm seed only
        } else {
            sortedNodes.sumOf { it.recipeId?.compactBytes ?: (it.userRecipe?.estimatedCompactBytes() ?: 320) }
        }

        val summaryLine = if (isLowSpaceDormant) {
            "Low-Space Dormant Seed · ${dormant.size} UI recipes + ${vaultState.entries.size} file recipes sleeping"
        } else {
            "${topology.label} · ${sortedNodes.size} materialized / ${dormant.size} dormant · Dominant: ${dominantPillar.label}"
        }

        return MorphPageState(
            topology = topology,
            dominantPillar = dominantPillar,
            nodes = sortedNodes,
            dormantCatalog = dormant,
            decisionLog = combinedLog,
            activeMemoryEstimateBytes = activeBytes,
            totalCatalogBytes = totalCatalogBytes,
            autoMorphEnabled = autoMorphEnabled,
            summaryLine = summaryLine,
        )
    }

    private data class ScoredEval(
        val score: Float,
        val threshold: Float,
        val whenTrigger: String,
        val whyReason: String,
    )

    private fun scoreRecipe(
        recipe: InterfaceRecipeId,
        snap: OrganismSnapshot,
        morphState: MorphLabState,
        chart: HumanDesignChart,
        vaultState: RecipeVaultState,
    ): ScoredEval {
        val dimAct = snap.dimActivation[recipe.pillar.label] ?: 0.25f
        val dayMatch = if ((snap.dayTone + recipe.preferredGate) % 5 == 0 || (snap.daySign % 5) == recipe.pillar.ordinal) 0.14f else 0f
        val gateMatch = if (recipe.preferredGate in chart.activeGates) 0.15f else 0f

        return when (recipe) {
            InterfaceRecipeId.ORGANISM_BODY -> ScoredEval(
                score = (0.76f + dimAct * 0.2f).coerceIn(0f, 1f),
                threshold = 0.25f,
                whenTrigger = "Continuous living core (T${snap.tick})",
                whyReason = "Primary Swarm embodiment & tactile touch sensor surface (${snap.unitCount} units)",
            )
            InterfaceRecipeId.SURFACE_PIECES -> {
                val hasPieces = snap.surfacePieces.isNotEmpty() || snap.grownTools.isNotEmpty()
                val s = if (hasPieces) 0.78f + (snap.surfacePieces.size.coerceAtMost(4) * 0.05f) else 0.36f
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.44f,
                    whenTrigger = if (hasPieces) "${snap.surfacePieces.size} bonded pieces active" else "Awaiting bond formation",
                    whyReason = if (hasPieces) "Swarm bonded units into ${snap.surfacePieces.size} live UI pieces" else "Quiet until clusters finish bonding",
                )
            }
            InterfaceRecipeId.PURPOSE_DIRECTIVE -> {
                val s = 0.56f + (if (snap.purpose == OrganismPurpose.ONTOLOGY_ALIGN) 0.25f else 0.08f) + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.48f,
                    whenTrigger = "Tzolk'in ${snap.dayTone}:${snap.daySign}",
                    whyReason = "Anchor directive (${snap.purpose.title}) & reserve=${"%.1f".format(snap.reserve)}",
                )
            }
            InterfaceRecipeId.NUTRIENT_METABOLISM -> {
                val hungry = snap.reserve < 1.8 || snap.activeFood != null
                val s = (if (hungry) 0.74f else 0.38f) + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.50f,
                    whenTrigger = if (snap.reserve < 1.8) "Low reserve (${"%.1f".format(snap.reserve)})" else "Active meal resonance",
                    whyReason = if (snap.reserve < 1.8) "Low energy reserve demanded nutrient intake controls" else "Digesting ${snap.activeFood?.label ?: "idle"}",
                )
            }
            InterfaceRecipeId.THROAT_UTTERANCE -> {
                val vocal = snap.purpose == OrganismPurpose.VOICE_MANIFEST || snap.voice != null || snap.pressure >= 0.45
                val s = (if (vocal) 0.74f else 0.42f) + dayMatch + gateMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.52f,
                    whenTrigger = if (snap.voice != null) "Recent utterance at T${snap.voice.tick}" else "Pressure ${(snap.pressure * 100).toInt()}%",
                    whyReason = "Throat channel turns human language into build/fix tokens (${snap.purpose.title})",
                )
            }
            InterfaceRecipeId.ENV_SENSES -> {
                val sensing = snap.senses.isNotEmpty() || snap.purpose == OrganismPurpose.SENSE_AND_ADAPT
                val s = (if (sensing) 0.73f else 0.34f) + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.52f,
                    whenTrigger = "${snap.senses.size} hardware/touch channels live",
                    whyReason = if (sensing) "Sensory inputs (${snap.senses.keys.joinToString { it.label }}) drove embodiment" else "Standby until sensor/purpose activation",
                )
            }
            InterfaceRecipeId.FILE_VAULT -> {
                val s = (0.58f + (vaultState.entries.size.coerceAtMost(3) * 0.08f)).coerceIn(0f, 1f)
                ScoredEval(
                    score = s,
                    threshold = 0.45f,
                    whenTrigger = "${vaultState.entries.size} addressed recipes stored",
                    whyReason = "Ontological File Ingestion & Low-Space Vault ready to store/evict/materialize builds",
                )
            }
            InterfaceRecipeId.MORPH_LAB -> {
                val activeMorph = morphState.automata.isNotEmpty() || snap.purpose == OrganismPurpose.GROW_AND_MORPH || dimAct > 0.4f
                val s = (if (activeMorph) 0.68f else 0.35f) + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.50f,
                    whenTrigger = "${morphState.automata.size} morphed automata active",
                    whyReason = "Movement/Morph clusters self-organizing into TOGGLE/COUNTER/FSM controls",
                )
            }
            InterfaceRecipeId.HEX_ADDRESS_EXPLORER -> {
                val s = 0.35f + dimAct * 0.35f + gateMatch + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.56f,
                    whenTrigger = "Space/Address harmonic (T${snap.tick})",
                    whyReason = "36-bit 5-radix address space aligned with current Tzolk'in tick & natal Gate ${chart.primaryAddress.gate}",
                )
            }
            InterfaceRecipeId.WALSH_BLOCK_CODEC -> {
                val activeSpectral = vaultState.activeBuild != null || snap.purpose == OrganismPurpose.GROW_AND_MORPH
                val s = (if (activeSpectral) 0.54f else 0.28f) + dimAct * 0.25f + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.56f,
                    whenTrigger = if (vaultState.activeBuild != null) "Spectral reconstruction active" else "Design dim ${(dimAct * 100).toInt()}%",
                    whyReason = "Walsh-Hadamard 8×8 spectral compression matches active Design/Recipe reconstruction",
                )
            }
            InterfaceRecipeId.TERNARY_TEMPORAL_ALU -> {
                val s = 0.32f + abs(snap.feeling.valence).toFloat() * 0.35f + dimAct * 0.25f + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.58f,
                    whenTrigger = "Feeling=${snap.feeling.name} (order-as-state)",
                    whyReason = "Balanced ternary & TemporalGate triggered by valence shift (${"%.2f".format(snap.feeling.valence)})",
                )
            }
            InterfaceRecipeId.HUMAN_DESIGN_GRAPH -> {
                val aligned = snap.purpose == OrganismPurpose.ONTOLOGY_ALIGN
                val s = (if (aligned) 0.80f else 0.34f) + gateMatch + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.56f,
                    whenTrigger = "${chart.type.title} · G${chart.primaryAddress.gate}",
                    whyReason = if (aligned) "Ontological Alignment purpose summoned Natal BodyGraph" else "Natal chart resonance (${chart.activeChannels.size} channels)",
                )
            }
            InterfaceRecipeId.RESONANCE_ATO_NET -> {
                val s = 0.30f + dimAct * 0.35f + (if (snap.grownTools.isNotEmpty()) 0.25f else 0f) + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.58f,
                    whenTrigger = "${snap.grownTools.size} grown composite tools",
                    whyReason = "ATO Weaving & Hebbian resonance responds to Evolution & newly grown primitives",
                )
            }
            InterfaceRecipeId.AUTOCODE_VM_GATES -> {
                val hasUserBuild = vaultState.activeBuild != null
                val s = (if (hasUserBuild) 0.62f else 0.30f) + dimAct * 0.30f + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.58f,
                    whenTrigger = "Design/Verification cycle (T${snap.tick})",
                    whyReason = "AutoCode VM materialized to verify rules & STL formal acceptance gates",
                )
            }
            InterfaceRecipeId.WORLD_AUTONOVEL_MAP -> {
                val s = 0.42f + (if (snap.purpose == OrganismPurpose.VOICE_MANIFEST || snap.purpose == OrganismPurpose.GROW_AND_MORPH) 0.22f else 0f) + dimAct * 0.28f + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.54f,
                    whenTrigger = "3D Space expansion (T${snap.tick})",
                    whyReason = "Interactive 3D perspective world & Klein AutoNovel expanded from Space pillar",
                )
            }
            InterfaceRecipeId.PRESENTATION_DECK -> {
                val hasContent = vaultState.activeBuild != null || snap.surfacePieces.isNotEmpty()
                val s = (if (hasContent) 0.58f else 0.36f) + dimAct * 0.22f + dayMatch
                ScoredEval(
                    score = s.coerceIn(0f, 1f),
                    threshold = 0.54f,
                    whenTrigger = "Slide sequence compiled (${vaultState.entries.size} sources)",
                    whyReason = "PowerPoint EXPRESSES form compiled from Swarm telemetry, 3D world & active recipe",
                )
            }
        }
    }

    private fun assignZone(
        pillar: OntologicalPillar,
        score: Float,
        topology: MorphLayoutTopology,
        house: Int,
    ): PageZone {
        if (score >= 0.78f && pillar == OntologicalPillar.BEING) return PageZone.CROWN
        return when (topology) {
            MorphLayoutTopology.MINIMAL_SEED -> PageZone.PRIMARY_FIELD
            MorphLayoutTopology.LINEAR_STREAM -> {
                if (score >= 0.72f) PageZone.PRIMARY_FIELD else PageZone.BASAL_DOCK
            }
            MorphLayoutTopology.DUAL_WEAVE -> when {
                score >= 0.76f -> PageZone.PRIMARY_FIELD
                house % 2 == 1 -> PageZone.WEAVE_LEFT
                else -> PageZone.WEAVE_RIGHT
            }
            MorphLayoutTopology.HEX_MATRIX -> when (pillar) {
                OntologicalPillar.BEING -> PageZone.PRIMARY_FIELD
                OntologicalPillar.MOVEMENT, OntologicalPillar.DESIGN -> PageZone.WEAVE_LEFT
                OntologicalPillar.EVOLUTION -> PageZone.WEAVE_RIGHT
                OntologicalPillar.SPACE -> PageZone.BASAL_DOCK
            }
            MorphLayoutTopology.FULL_MANIFEST -> when {
                score >= 0.76f -> PageZone.PRIMARY_FIELD
                pillar == OntologicalPillar.EVOLUTION || pillar == OntologicalPillar.MOVEMENT -> PageZone.WEAVE_LEFT
                pillar == OntologicalPillar.DESIGN || pillar == OntologicalPillar.SPACE -> PageZone.WEAVE_RIGHT
                else -> PageZone.BASAL_DOCK
            }
        }
    }

}
