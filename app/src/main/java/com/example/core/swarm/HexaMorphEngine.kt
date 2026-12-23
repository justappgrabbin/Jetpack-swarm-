package com.example.core.swarm

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class MorphKind(val label: String) {
    TOGGLE("toggle"),
    COUNTER("counter"),
    FSM("fsm"),
}

data class MorphPrimitiveSpec(
    val id: String,
    val name: String,
    val description: String,
    val op: (Int, Int) -> Int,
)

data class MorphUnit(
    val id: String,
    val x: Float, // normalized 0..1
    val y: Float, // normalized 0..1
    val vx: Float,
    val vy: Float,
    val primitive: MorphPrimitiveSpec,
    val isControl: Boolean = false,
    val automatonId: String? = null,
)

data class ControlAutomaton(
    val id: String,
    val kind: MorphKind,
    val label: String,
    val state: Int = 0,
    val history: List<Int> = emptyList(),
    val cx: Float,
    val cy: Float,
    val unitCount: Int,
    val primitivesSummary: String,
) {
    fun step(input: Int = 1): ControlAutomaton {
        val next = when (kind) {
            MorphKind.TOGGLE -> 1 - state
            MorphKind.COUNTER -> (state + input) and 15
            MorphKind.FSM -> (state + input) % 8
        }
        return copy(
            state = next,
            history = (history + next).takeLast(24),
        )
    }
}

data class MorphLabState(
    val units: List<MorphUnit> = emptyList(),
    val automata: List<ControlAutomaton> = emptyList(),
    val lastEvent: String = "Tap empty space to seed units · Tap a cluster to morph into a control",
    val selectedAutomatonId: String? = null,
)

object HexaMorphEngine {
    val PRIMITIVES: List<MorphPrimitiveSpec> = listOf(
        MorphPrimitiveSpec("eq", "strong-eq", "~(a ^ b)") { a, b -> (a xor b).inv() and 0xF },
        MorphPrimitiveSpec("xor", "xor", "a ^ b") { a, b -> (a xor b) and 0xF },
        MorphPrimitiveSpec("and", "and", "a & b") { a, b -> a and b },
        MorphPrimitiveSpec("or", "or", "a | b") { a, b -> (a or b) and 0xF },
        MorphPrimitiveSpec("nand", "nand", "~(a & b)") { a, b -> (a and b).inv() and 0xF },
        MorphPrimitiveSpec("fsm", "fsm-step", "(state + input) & 7") { s, i -> (s + i) and 7 },
        MorphPrimitiveSpec("gate", "threshold", "v > t ? 1 : 0") { v, t -> if (v > t) 1 else 0 },
        MorphPrimitiveSpec("addr", "address", "(g << 3) | l") { g, l -> ((g and 7) shl 3) or (l and 7) },
    )

    fun createInitialState(seed: Long = 42L): MorphLabState {
        val rng = Random(seed)
        val initial = spawnUnits(emptyList(), 0.5f, 0.5f, 24, rng)
        return MorphLabState(
            units = initial,
            lastEvent = "Seeded 24 primitive units · Tap cluster to morph into an interactive control",
        )
    }

    fun spawnUnits(
        existing: List<MorphUnit>,
        cx: Float,
        cy: Float,
        count: Int,
        rng: Random = Random.Default,
    ): List<MorphUnit> {
        val spawned = List(count) { idx ->
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val radius = 0.05f + rng.nextFloat() * 0.09f
            MorphUnit(
                id = "mu_${existing.size + idx}_${rng.nextInt(1000, 9999)}",
                x = (cx + cos(angle) * radius).coerceIn(0.06f, 0.94f),
                y = (cy + sin(angle) * radius).coerceIn(0.06f, 0.94f),
                vx = (rng.nextFloat() - 0.5f) * 0.004f,
                vy = (rng.nextFloat() - 0.5f) * 0.004f,
                primitive = PRIMITIVES[rng.nextInt(PRIMITIVES.size)],
            )
        }
        return existing + spawned
    }

    fun handleTap(state: MorphLabState, nx: Float, ny: Float, rng: Random = Random.Default): MorphLabState {
        // 1. Check if tapping an already-morphed control automaton -> step it!
        val hitAuto = state.automata.minByOrNull { hypot(it.cx - nx, it.cy - ny) }
        if (hitAuto != null && hypot(hitAuto.cx - nx, hitAuto.cy - ny) < 0.09f) {
            return stepAutomaton(state, hitAuto.id)
        }

        // 2. Otherwise check if >= 3 loose units are near the tap -> morph into a ControlAutomaton!
        val nearLoose = state.units.filter { !it.isControl && hypot(it.x - nx, it.y - ny) < 0.14f }
        if (nearLoose.size >= 3) {
            val cx = nearLoose.map { it.x }.average().toFloat().coerceIn(0.10f, 0.90f)
            val cy = nearLoose.map { it.y }.average().toFloat().coerceIn(0.10f, 0.90f)
            val autoId = "auto_${state.automata.size + 1}"
            val kind = MorphKind.entries[state.automata.size % MorphKind.entries.size]
            val morphedIds = nearLoose.mapIndexed { idx, u ->
                val a = (idx.toFloat() / nearLoose.size) * 2f * PI.toFloat()
                u.id to u.copy(
                    x = (cx + cos(a) * 0.045f).coerceIn(0.05f, 0.95f),
                    y = (cy + sin(a) * 0.045f).coerceIn(0.05f, 0.95f),
                    vx = 0f,
                    vy = 0f,
                    isControl = true,
                    automatonId = autoId,
                )
            }.toMap()
            val updatedUnits = state.units.map { morphedIds[it.id] ?: it }
            val newAuto = ControlAutomaton(
                id = autoId,
                kind = kind,
                label = "btn-${state.automata.size + 1}",
                state = 0,
                history = listOf(0),
                cx = cx,
                cy = cy,
                unitCount = nearLoose.size,
                primitivesSummary = nearLoose.map { it.primitive.name }.distinct().joinToString(", "),
            )
            return state.copy(
                units = updatedUnits,
                automata = state.automata + newAuto,
                selectedAutomatonId = autoId,
                lastEvent = "Morphed ${nearLoose.size} units into ${newAuto.label} (${kind.label})",
            )
        }

        // 3. Empty space -> seed 6..10 new primitive units
        val count = 6 + rng.nextInt(5)
        return state.copy(
            units = spawnUnits(state.units, nx, ny, count, rng),
            lastEvent = "Seeded $count primitive units at (${"%.2f".format(nx)}, ${"%.2f".format(ny)})",
        )
    }

    fun stepAutomaton(state: MorphLabState, automatonId: String): MorphLabState {
        var stepped: ControlAutomaton? = null
        val updated = state.automata.map {
            if (it.id == automatonId) {
                val n = it.step()
                stepped = n
                n
            } else it
        }
        val s = stepped ?: return state
        val clusterUnits = state.units.filter { it.automatonId == s.id }
        val primSummary = if (clusterUnits.isNotEmpty()) {
            val lead = clusterUnits.first()
            val v = lead.primitive.op(s.state, clusterUnits.size)
            "${lead.primitive.name}(${s.state},${clusterUnits.size})=$v"
        } else {
            s.primitivesSummary
        }
        return state.copy(
            automata = updated,
            selectedAutomatonId = s.id,
            lastEvent = "Pressed ${s.label} (${s.kind.label}) -> state ${s.state} [$primSummary]",
        )
    }

    fun teachControlButton(state: MorphLabState, rng: Random = Random.Default): MorphLabState {
        val existingLoose = state.units.filter { !it.isControl }
        val seededState = if (existingLoose.size < 4) {
            val nx = 0.25f + (state.automata.size % 3) * 0.25f
            val ny = 0.35f + ((state.automata.size / 3) % 2) * 0.3f
            state.copy(units = spawnUnits(state.units, nx, ny, 8, rng))
        } else {
            state
        }
        val anchor = seededState.units.firstOrNull { !it.isControl }
        val tx = anchor?.x ?: 0.5f
        val ty = anchor?.y ?: 0.5f
        return handleTap(seededState, tx, ty, rng)
    }

    fun stepAllAutomata(state: MorphLabState): MorphLabState {
        if (state.automata.isEmpty()) return state
        return state.copy(
            automata = state.automata.map { it.step() },
            lastEvent = "Stepped ${state.automata.size} morphed control automata",
        )
    }

    fun stepPhysics(state: MorphLabState): MorphLabState {
        val nextUnits = state.units.map { u ->
            if (u.isControl) u
            else {
                var nx = u.x + u.vx
                var ny = u.y + u.vy
                var vx = u.vx
                var vy = u.vy
                if (nx < 0.05f || nx > 0.95f) {
                    vx *= -1f
                    nx = nx.coerceIn(0.05f, 0.95f)
                }
                if (ny < 0.05f || ny > 0.95f) {
                    vy *= -1f
                    ny = ny.coerceIn(0.05f, 0.95f)
                }
                u.copy(x = nx, y = ny, vx = vx, vy = vy)
            }
        }
        return state.copy(units = nextUnits)
    }

    /**
     * Reconstitutes morphed ControlAutomata & component clusters on demand from an AddressRecipe.
     */
    fun materializeFromRecipe(state: MorphLabState, recipe: AddressRecipe): MorphLabState {
        val hexAddr = HexCodecEngine.HexAddress.unpack(recipe.packedAddressLong)
        val rng = Random(recipe.packedAddressLong)
        var nextUnits = state.units
        val newAutomata = mutableListOf<ControlAutomaton>()
        val targetComponents = recipe.componentSpecs.take(4).ifEmpty { listOf(recipe.title) }

        targetComponents.forEachIndexed { idx, compName ->
            val angle = ((hexAddr.house + idx * 3) % 12) * (PI.toFloat() / 6f)
            val radius = 0.24f + (idx % 2) * 0.12f
            val cx = (0.5f + cos(angle) * radius).coerceIn(0.14f, 0.86f)
            val cy = (0.5f + sin(angle) * radius).coerceIn(0.14f, 0.86f)
            val autoId = "rcp_${recipe.id.take(10)}_$idx"
            val clusterSize = 4 + (idx % 3)
            val clusterUnits = List(clusterSize) { uIdx ->
                val a = (uIdx.toFloat() / clusterSize) * 2f * PI.toFloat()
                val primName = recipe.primitiveChain.getOrElse(uIdx % recipe.primitiveChain.size.coerceAtLeast(1)) { "eq" }
                val primSpec = PRIMITIVES.find { it.name.contains(primName, ignoreCase = true) }
                    ?: PRIMITIVES[(hexAddr.dimension + idx + uIdx) % PRIMITIVES.size]
                MorphUnit(
                    id = "${autoId}_u$uIdx",
                    x = (cx + cos(a) * 0.05f).coerceIn(0.05f, 0.95f),
                    y = (cy + sin(a) * 0.05f).coerceIn(0.05f, 0.95f),
                    vx = 0f,
                    vy = 0f,
                    primitive = primSpec,
                    isControl = true,
                    automatonId = autoId,
                )
            }
            nextUnits = nextUnits + clusterUnits
            val kind = MorphKind.entries[(hexAddr.planet + idx) % MorphKind.entries.size]
            newAutomata += ControlAutomaton(
                id = autoId,
                kind = kind,
                label = compName.substringAfter(':').take(16),
                state = (hexAddr.second + idx) % 4,
                history = listOf((hexAddr.second + idx) % 4),
                cx = cx,
                cy = cy,
                unitCount = clusterSize,
                primitivesSummary = recipe.primitiveChain.joinToString(" → "),
            )
        }
        // Keep ambient loose units sparse to minimize footprint
        if (nextUnits.size < 16) {
            nextUnits = spawnUnits(nextUnits, 0.5f, 0.5f, 8, rng)
        }
        val filteredExisting = state.automata.filterNot { a -> newAutomata.any { it.id == a.id } }
        return state.copy(
            units = nextUnits,
            automata = filteredExisting + newAutomata,
            selectedAutomatonId = newAutomata.firstOrNull()?.id,
            lastEvent = "Swarm materialized ${newAutomata.size} components from ${recipe.packedAddressHex}",
        )
    }

    fun purgeToDormant(): MorphLabState = MorphLabState(
        units = emptyList(),
        automata = emptyList(),
        selectedAutomatonId = null,
        lastEvent = "Dormant low-space mode · All runtime morphs purged until materialized",
    )
}
