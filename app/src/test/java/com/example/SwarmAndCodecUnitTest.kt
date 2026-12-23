package com.example

import com.example.core.swarm.AddressRecipeEngine
import com.example.core.swarm.HexCodecEngine
import com.example.core.swarm.HexTernary
import com.example.core.swarm.HexaMorphEngine
import com.example.core.swarm.MorphKind
import com.example.core.swarm.OrganismEngine
import com.example.core.swarm.OrganismEvent
import com.example.core.swarm.OrganismPurpose
import com.example.core.swarm.TemporalGate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SwarmAndCodecUnitTest {

    @Test
    fun `organism conserves energy and builds bonded surface pieces`() {
        val engine = OrganismEngine()
        engine.dispatch(OrganismEvent.SetPurpose(OrganismPurpose.GROW_AND_MORPH.name, "Gate 41 synthesis"))
        engine.dispatch(OrganismEvent.Feed("fruit"))
        repeat(16) {
            engine.dispatch(OrganismEvent.Step)
        }
        val snap = engine.snapshot()
        val accounted = snap.reserve + snap.tissue + snap.spent + snap.waste
        assertEquals(snap.intake, accounted, 1e-6)
        assertTrue(snap.unitCount >= 12)
        assertTrue(snap.bondCount > 0 || snap.lastStep != null)
    }

    @Test
    fun `journal export and restore produces identical state`() {
        val json = Json { encodeDefaults = true }
        val orig = OrganismEngine()
        orig.dispatch(OrganismEvent.Feed("protein"))
        orig.dispatch(OrganismEvent.Utter("astrolabe doorway harmony", "human", "build"))
        repeat(6) { orig.dispatch(OrganismEvent.Step) }

        val encoded = json.encodeToString(orig.exportJournal())
        val decoded = json.decodeFromString<com.example.core.swarm.OrganismJournalExport>(encoded)
        val restored = OrganismEngine.restoreFromJournal(decoded)

        val s1 = orig.snapshot()
        val s2 = restored.snapshot()
        assertEquals(s1.tick, s2.tick)
        assertEquals(s1.unitCount, s2.unitCount)
        assertEquals(s1.intake, s2.intake, 1e-6)
        assertEquals(s1.reserve, s2.reserve, 1e-6)
    }

    @Test
    fun `address recipe compresses file payload and swarm materializes components after purge`() {
        val payloadText = """
            Clockwork Observatory Module handles DoorLatch threshold signals,
            Navigator Orin telemetry calibration, and Resonance Astrolabe synthesis.
        """.trimIndent().repeat(6)
        val recipe = AddressRecipeEngine.ingestAndAddress(
            title = "ObservatoryModule.kt",
            sourceKind = "Text",
            rawText = payloadText,
            rawBytes = payloadText.toByteArray(Charsets.UTF_8),
            keywords = listOf("doorlatch", "telemetry", "astrolabe", "synthesis"),
            entities = listOf("Observatory", "Orin"),
        )
        assertTrue(recipe.estimatedCompactBytes() < payloadText.length)
        assertTrue(recipe.packedAddressHex.startsWith("0x"))
        assertTrue(recipe.componentSpecs.isNotEmpty())
        assertTrue(recipe.connectionSpecs.isNotEmpty())

        // Purge everything to dormant mode then reconstitute via Swarm from recipe alone
        val engine = OrganismEngine()
        engine.purgeToDormantMode()
        assertTrue(engine.snapshot().surfacePieces.isEmpty())

        val materializedCount = engine.materializeFromRecipe(recipe)
        assertTrue(materializedCount >= recipe.componentSpecs.size)
        val afterSnap = engine.snapshot()
        assertTrue(afterSnap.surfacePieces.size >= recipe.componentSpecs.size)

        val morphState = HexaMorphEngine.materializeFromRecipe(HexaMorphEngine.purgeToDormant(), recipe)
        assertTrue(morphState.automata.isNotEmpty())
    }

    @Test
    fun `hex codec 36-bit pack unpack round-trips cleanly and walsh delta reverses`() {
        val addr = HexCodecEngine.HexAddress(dimension = 3, planet = 7, house = 11, second = 42, position = 987654)
        val packed = addr.pack()
        assertTrue(packed in 0 until HexCodecEngine.TOTAL_STATES)
        val unpacked = HexCodecEngine.HexAddress.unpack(packed)
        assertEquals(addr, unpacked)

        val a = HexCodecEngine.encodeBlock(HexCodecEngine.presetBlock("Ramp"), HexCodecEngine.CodecTier.TONE, keep = 4)
        val b = HexCodecEngine.encodeBlock(HexCodecEngine.presetBlock("Diagonal"), HexCodecEngine.CodecTier.TONE, keep = 4)
        val delta = HexCodecEngine.deltaBetween(a, b, 4)
        val bRecovered = HexCodecEngine.applyDelta(a, delta, 4, reverse = false)
        val aRecovered = HexCodecEngine.applyDelta(bRecovered, delta, 4, reverse = true)
        assertEquals(a.fill, aRecovered.fill, 1e-6)
        assertTrue(abs(HexCodecEngine.psnr(HexCodecEngine.presetBlock("Ramp"), HexCodecEngine.decodeBlock(a))) > 15.0)
    }

    @Test
    fun `temporal gate respects order-as-state and ternary arithmetic agrees with integer sums`() {
        val g1 = TemporalGate.figureGate()
        assertEquals("RFP", g1.fire("a"))
        assertEquals("GFP", g1.fire("b"))

        val g2 = TemporalGate.figureGate()
        assertNull(g2.fire("b"))
        // attA was excised by firing 'b' first
        assertNull(g2.fire("a"))

        val t5 = HexTernary.toTrits(5, 4)
        val tNeg3 = HexTernary.toTrits(-3, 4)
        val sum = HexTernary.addTrits(t5, tNeg3)
        assertEquals(2, HexTernary.fromTrits(sum))
    }

    @Test
    fun `hexamorph spawns units and morphs cluster into steppable automaton`() {
        val s0 = HexaMorphEngine.createInitialState(seed = 7L)
        assertTrue(s0.units.size >= 20)
        // Tap right on center where cluster was seeded
        val s1 = HexaMorphEngine.handleTap(s0, 0.5f, 0.5f)
        assertEquals(1, s1.automata.size)
        assertEquals(MorphKind.TOGGLE, s1.automata.first().kind)
        val stepped = HexaMorphEngine.stepAutomaton(s1, s1.automata.first().id)
        assertEquals(1, stepped.automata.first().state)
    }

    @Test
    fun `whole page morphology collapses to minimal seed in low space and materializes user recipe on demand`() {
        val engine = OrganismEngine()
        repeat(4) { engine.dispatch(OrganismEvent.Step) }
        val chart = com.example.core.ontology.HumanDesignEngine.generateChart(
            entityId = "test_user",
            whoName = "Wayfarer",
            roleWhat = "Navigator",
            whereScene = "Meridian",
            daysSinceJ2000 = com.example.core.ontology.HumanDesignEngine.birthDateToEpochDays(1994, 6, 15, 14, 0),
        )
        val morph = HexaMorphEngine.createInitialState(seed = 9L)

        // 1. Low-space dormant state collapses the entire page to MINIMAL_SEED with all 15 recipes dormant
        val dormantVault = com.example.ui.RecipeVaultState(lowSpaceModeActive = true)
        val seedPage = com.example.core.swarm.MorphPageEngine.evaluatePage(
            snap = engine.snapshot(),
            morphState = morph,
            chart = chart,
            vaultState = dormantVault,
            expandedNodeIds = emptySet(),
            collapsedNodeIds = emptySet(),
            pinnedRecipes = emptySet(),
            suppressedRecipes = emptySet(),
            autoMorphEnabled = true,
        )
        assertEquals(com.example.core.swarm.MorphLayoutTopology.MINIMAL_SEED, seedPage.topology)
        assertEquals(com.example.core.swarm.InterfaceRecipeId.entries.size, seedPage.dormantCatalog.size)
        assertTrue(seedPage.nodes.isEmpty())

        // 2. Developer pin overrides dormancy cleanly
        val pinnedPage = com.example.core.swarm.MorphPageEngine.evaluatePage(
            snap = engine.snapshot(),
            morphState = morph,
            chart = chart,
            vaultState = dormantVault,
            expandedNodeIds = emptySet(),
            collapsedNodeIds = emptySet(),
            pinnedRecipes = setOf(com.example.core.swarm.InterfaceRecipeId.FILE_VAULT),
            suppressedRecipes = emptySet(),
            autoMorphEnabled = true,
        )
        assertTrue(pinnedPage.nodes.any { it.recipeId == com.example.core.swarm.InterfaceRecipeId.FILE_VAULT && it.pinnedByDev })

        // 3. Active materialized user recipe renders into PRIMARY_FIELD and records decision log
        val recipe = AddressRecipeEngine.ingestAndAddress(
            title = "GatewayModule.kt",
            sourceKind = "Snippet",
            rawText = "Sensor latch router with telemetry feedback",
            rawBytes = "Sensor latch router with telemetry feedback".toByteArray(),
            keywords = listOf("sensor", "latch", "telemetry"),
            entities = listOf("Gateway"),
        )
        val build = AddressRecipeEngine.materializeFromRecipe(recipe)
        val activeVault = com.example.ui.RecipeVaultState(
            entries = listOf(com.example.ui.RecipeEntryUi(recipe, isDormant = false, hasCachedPayload = true, recipeBytes = 320)),
            activeBuild = build,
            lowSpaceModeActive = false,
        )
        val activePage = com.example.core.swarm.MorphPageEngine.evaluatePage(
            snap = engine.snapshot(),
            morphState = morph,
            chart = chart,
            vaultState = activeVault,
            expandedNodeIds = emptySet(),
            collapsedNodeIds = emptySet(),
            pinnedRecipes = emptySet(),
            suppressedRecipes = emptySet(),
            autoMorphEnabled = true,
            previousNodes = seedPage.nodes,
        )
        assertTrue(activePage.nodes.any { it.userRecipe?.id == recipe.id })
        assertTrue(activePage.decisionLog.any { it.verb == "MATERIALIZED" })
    }

    @Test
    fun `swarm learns button ontology keeps materialized buttons across steps and compiles slide deck`() {
        val engine = OrganismEngine()
        val wired = engine.teachButtons()
        assertTrue(wired > 0)

        // Teach HexaMorph control button too
        val morph0 = HexaMorphEngine.createInitialState(seed = 17L)
        val morph1 = HexaMorphEngine.teachControlButton(morph0)
        assertTrue(morph1.automata.isNotEmpty())

        val primitives = engine.body.basePrimitives.keys + engine.body.localPrimitives.keys
        val lesson = com.example.core.swarm.FormOntologyEngine.buildLesson(
            pieces = engine.snapshot().surfacePieces,
            automata = morph1.automata,
            availablePrimitives = primitives,
        )
        assertTrue(lesson.liveCount > 0)
        assertEquals(0, lesson.deadCount)

        // Materialized btn_* and rcp_* controls survive subsequent organism step ticks and respond to presses
        val firstKey = engine.snapshot().surfacePieces.first().key
        val pressResult = engine.pressSurfacePiece(firstKey)
        assertTrue(pressResult.isNotBlank() && !pressResult.contains("missing"))
        repeat(8) { engine.dispatch(OrganismEvent.Step) }
        assertTrue(engine.snapshot().surfacePieces.any { it.key == firstKey })

        // PowerPoint-style slide deck compiles passive EXPRESSES slides cleanly from live swarm + world state
        val chart = com.example.core.ontology.HumanDesignEngine.generateChart(
            entityId = "deck_user",
            whoName = "Presenter",
            roleWhat = "Synthesizer",
            whereScene = "Observatory",
            daysSinceJ2000 = com.example.core.ontology.HumanDesignEngine.birthDateToEpochDays(1994, 6, 15, 14, 0),
        )
        val world = com.example.core.world.WorldGenerator.generateWorld(
            seed = 42L,
            universeTitle = "Astrolabe Meridian",
            characterSeeds = listOf(Triple("Orin", "Navigator", chart)),
            inspirationPalette = emptyList(),
            weather = com.example.core.world.WeatherMode.CLEAR_TWILIGHT,
        )
        val deck = com.example.core.swarm.FormOntologyEngine.compileDeck(
            snap = engine.snapshot(),
            worldState = world,
            activeRecipe = null,
            chapters = emptyList(),
        )
        assertTrue(deck.slides.size >= 3)
        assertTrue(deck.slides.all { it.isPassiveExpression })

        // Background heartbeats (allowLayoutShift = false) preserve materialized zones & forms
        val page0 = com.example.core.swarm.MorphPageEngine.evaluatePage(
            snap = engine.snapshot(),
            morphState = morph1,
            chart = chart,
            vaultState = com.example.ui.RecipeVaultState(),
            expandedNodeIds = emptySet(),
            collapsedNodeIds = emptySet(),
            pinnedRecipes = setOf(com.example.core.swarm.InterfaceRecipeId.PRESENTATION_DECK),
            suppressedRecipes = emptySet(),
            autoMorphEnabled = true,
        )
        repeat(5) { engine.dispatch(OrganismEvent.Step) }
        val page1 = com.example.core.swarm.MorphPageEngine.evaluatePage(
            snap = engine.snapshot(),
            morphState = morph1,
            chart = chart,
            vaultState = com.example.ui.RecipeVaultState(),
            expandedNodeIds = emptySet(),
            collapsedNodeIds = emptySet(),
            pinnedRecipes = setOf(com.example.core.swarm.InterfaceRecipeId.PRESENTATION_DECK),
            suppressedRecipes = emptySet(),
            autoMorphEnabled = true,
            previousNodes = page0.nodes,
            previousLog = page0.decisionLog,
            allowLayoutShift = false,
        )
        assertEquals(page0.nodes.map { it.id to it.zone }, page1.nodes.map { it.id to it.zone })
        assertEquals(page0.nodes.map { it.id to it.form }, page1.nodes.map { it.id to it.form })
    }
}
