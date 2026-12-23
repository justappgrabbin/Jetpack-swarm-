package com.example.core.swarm

import com.example.core.ontology.OntologicalPillar
import com.example.core.semantic.GeneratedChapter
import com.example.core.world.WorldState

/**
 * Port of `forms_from_book.mjs` + `analyze_program.mjs` (Burgess Semantic Spacetime + DISEMINER gap check).
 *
 * Teaches the Swarm the computational distinction between:
 * 1. BUTTON (Interactive Control): FOLLOWS(handles-click -> primitive) + EXPRESSES + CONTAINS(state-effect).
 * 2. SLIDE_DECK (PowerPoint Expression): EXPRESSES(title + bullets + visual) + FOLLOWS(slide sequence).
 *    A slide surface is NOT a button — only navigation/edit triggers attached to it have handles-click.
 * 3. WORLD_3D (Spatial Simulation): CONTAINS(3D geometry & actors) + EXPRESSES(perspective viewport) + FOLLOWS(locomotion).
 */
enum class MorphTargetClass(val label: String) {
    BUTTON("Button · FOLLOWS(handles-click)"),
    SLIDE_DECK("Slide Deck · EXPRESSES(presentation)"),
    WORLD_3D("3D World · CONTAINS(spatial)"),
}

data class ButtonGapReport(
    val id: String,
    val label: String,
    val targetClass: MorphTargetClass = MorphTargetClass.BUTTON,
    val isLiveButton: Boolean,
    val hasFollowsClick: Boolean,
    val hasExpressesLabel: Boolean,
    val hasContainsMutation: Boolean,
    val missingLinks: List<String>,
    val wiringSummary: String,
)

data class ButtonOntologyLesson(
    val roleName: String,
    val followsRule: String,
    val expressesRule: String,
    val containsRule: String,
    val nearRule: String,
    val reports: List<ButtonGapReport>,
    val liveCount: Int,
    val deadCount: Int,
    val classificationSummary: String,
)

data class SwarmSlide(
    val index: Int,
    val title: String,
    val subtitle: String,
    val bullets: List<String>,
    val addressBadge: String,
    val accentHex: Long,
    val isPassiveExpression: Boolean = true,
)

data class SwarmDeckState(
    val title: String,
    val slides: List<SwarmSlide>,
    val currentSlideIndex: Int = 0,
    val classificationNote: String = "Slides are EXPRESSES media (not buttons); Prev/Next/Capture carry FOLLOWS(handles-click).",
) {
    val currentSlide: SwarmSlide? get() = slides.getOrNull(currentSlideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0)))
}

object FormOntologyEngine {

    const val LINK_FOLLOWS_CLICK = "FOLLOWS: handles-click"
    const val LINK_EXPRESSES_LABEL = "EXPRESSES: label/output"
    const val LINK_CONTAINS_MUTATION = "CONTAINS: state-effect"

    fun buildLesson(
        pieces: List<SurfacePiece>,
        automata: List<ControlAutomaton>,
        availablePrimitives: Set<String>,
    ): ButtonOntologyLesson {
        val reports = mutableListOf<ButtonGapReport>()

        pieces.forEach { piece ->
            val tool = piece.toolName
            val hasHandler = !tool.isNullOrBlank() && (
                tool in availablePrimitives ||
                    tool.contains(">") ||
                    piece.kind == PieceKind.BUTTON
                )
            val hasExpress = piece.value != null || !tool.isNullOrBlank()
            val hasContains = piece.members.isNotEmpty() || piece.key.startsWith("rcp_")
            val missing = buildList {
                if (!hasHandler) add(LINK_FOLLOWS_CLICK)
                if (!hasExpress) add(LINK_EXPRESSES_LABEL)
                if (!hasContains) add(LINK_CONTAINS_MUTATION)
            }
            reports += ButtonGapReport(
                id = piece.key,
                label = tool ?: piece.address.pillars.evolutionWhat,
                targetClass = MorphTargetClass.BUTTON,
                isLiveButton = missing.isEmpty(),
                hasFollowsClick = hasHandler,
                hasExpressesLabel = hasExpress,
                hasContainsMutation = hasContains,
                missingLinks = missing,
                wiringSummary = if (missing.isEmpty()) {
                    "FOLLOWS(click) -> $tool -> CONTAINS(${piece.members.size} units)"
                } else {
                    "DEAD/GAP: missing ${missing.joinToString(", ")}"
                },
            )
        }

        automata.forEach { auto ->
            val hasHandler = auto.primitivesSummary.isNotBlank()
            val hasExpress = auto.label.isNotBlank()
            val hasContains = auto.unitCount >= 3
            val missing = buildList {
                if (!hasHandler) add(LINK_FOLLOWS_CLICK)
                if (!hasExpress) add(LINK_EXPRESSES_LABEL)
                if (!hasContains) add(LINK_CONTAINS_MUTATION)
            }
            reports += ButtonGapReport(
                id = auto.id,
                label = "${auto.label} (${auto.kind.label})",
                targetClass = MorphTargetClass.BUTTON,
                isLiveButton = missing.isEmpty(),
                hasFollowsClick = hasHandler,
                hasExpressesLabel = hasExpress,
                hasContainsMutation = hasContains,
                missingLinks = missing,
                wiringSummary = if (missing.isEmpty()) {
                    "FOLLOWS(click) -> [${auto.primitivesSummary}] -> state=${auto.state}"
                } else {
                    "DEAD/GAP: missing ${missing.joinToString(", ")}"
                },
            )
        }

        return ButtonOntologyLesson(
            roleName = "Button vs Slide vs 3D World Ontology",
            followsRule = "Movement · FOLLOWS: tap must trigger an executable Swarm primitive or automaton transition",
            expressesRule = "Design · EXPRESSES: renders readable label, slide narrative, or 3D perspective frame",
            containsRule = "Being · CONTAINS: holds mutated cells, deck slides, or 3D spatial entities",
            nearRule = "Evolution · NEAR: bonded to neighbor units (${OntologicalPillar.EVOLUTION.label})",
            reports = reports,
            liveCount = reports.count { it.isLiveButton },
            deadCount = reports.count { !it.isLiveButton },
            classificationSummary = "Understands 3 forms: Button (handles-click), Slide Deck (EXPRESSES sequence), 3D World (CONTAINS space)",
        )
    }

    fun compileDeck(
        snap: OrganismSnapshot,
        worldState: WorldState,
        activeRecipe: AddressRecipe?,
        chapters: List<GeneratedChapter>,
        customCapturedSlides: List<SwarmSlide> = emptyList(),
    ): SwarmDeckState {
        val slides = mutableListOf<SwarmSlide>()

        // Slide 1: Thesis / Swarm Purpose
        slides += SwarmSlide(
            index = 0,
            title = activeRecipe?.title ?: "Synthia Swarm Architecture",
            subtitle = "Whole-Page Ontological Synthesis · T${snap.tick}",
            bullets = listOf(
                "Purpose: ${snap.purpose.title} (${snap.unitCount} active units, ${snap.bondCount} bonds)",
                "Ontological Address: ${activeRecipe?.packedAddressHex ?: "Tzolk'in ${snap.dayTone}:${snap.daySign}"} (${activeRecipe?.compactCode ?: snap.feeling.name})",
                "Computational Rule: Buttons require FOLLOWS(handles-click); slides express passive content",
            ),
            addressBadge = activeRecipe?.packedAddressHex ?: "T${snap.tick} · ${snap.bits.joinToString("")}",
            accentHex = 0xFF78DCF4L,
        )

        // Slide 2: Low-Space Memory & Recipe Synthesis (if recipe exists) or Grown Tools
        if (activeRecipe != null) {
            slides += SwarmSlide(
                index = slides.size,
                title = "Materialized Build: ${activeRecipe.title}",
                subtitle = "${activeRecipe.originalBytes}B payload -> ${activeRecipe.estimatedCompactBytes()}B Address Recipe",
                bullets = activeRecipe.componentSpecs.take(3).ifEmpty { listOf("Modular Swarm Assembly") } +
                    listOf("Connections: ${activeRecipe.connectionSpecs.firstOrNull() ?: activeRecipe.primitiveChain.joinToString(" -> ")}"),
                addressBadge = activeRecipe.compactCode,
                accentHex = 0xFF7CF2B8L,
            )
        } else {
            slides += SwarmSlide(
                index = slides.size,
                title = "Developmental Mechanism & Surface",
                subtitle = "${snap.grownTools.size} grown composite tools · ${snap.surfacePieces.size} morphed pieces",
                bullets = listOf(
                    "Reserve ${"%.1f".format(snap.reserve)} · Tissue ${"%.1f".format(snap.tissue)} · Pressure ${(snap.pressure * 100).toInt()}%",
                    "Active tools: ${snap.grownTools.take(3).joinToString(", ").ifEmpty { "Awaiting cross-dim bond" }}",
                    "Feeling valence: ${snap.feeling.name} (${"%.2f".format(snap.feeling.valence)})",
                ),
                addressBadge = "GROW_AND_MORPH",
                accentHex = 0xFFE59AFCL,
            )
        }

        // Slide 3: 3D Spatial World Embodiment
        slides += SwarmSlide(
            index = slides.size,
            title = "3D World: ${worldState.universeTitle}",
            subtitle = "${worldState.buildings.size} buildings · ${worldState.props.size} props · ${worldState.characters.size} actors",
            bullets = listOf(
                "Weather & Sky: ${worldState.weather.label}",
                "Active Chunks: ${worldState.generatedChunks.size} streamed around (${"%.1f".format(worldState.player.x)}, ${"%.1f".format(worldState.player.z)})",
                "Locations: ${worldState.locationNames.take(3).joinToString(" · ")}",
            ),
            addressBadge = "3D_SPATIAL_FORM",
            accentHex = 0xFFFFD28CL,
        )

        // Slide 4: AutoNovel / Klein Grammar Narrative
        chapters.firstOrNull()?.let { ch ->
            slides += SwarmSlide(
                index = slides.size,
                title = "Narrative: ${ch.title}",
                subtitle = "Klein Grammar Inference · Chapter ${ch.chapterNumber}",
                bullets = ch.prose.split(Regex("(?<=[.!?])\\s+"))
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .take(3)
                    .ifEmpty { listOf(ch.prose.take(140)) },
                addressBadge = "KLEIN_CH_${ch.chapterNumber}",
                accentHex = 0xFF8FB8FFL,
            )
        }

        customCapturedSlides.forEach { custom ->
            slides += custom.copy(index = slides.size)
        }

        return SwarmDeckState(
            title = activeRecipe?.title?.let { "$it · Deck" } ?: "Swarm Briefing Deck",
            slides = slides,
        )
    }
}
