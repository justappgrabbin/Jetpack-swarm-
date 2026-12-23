package com.example.core.swarm

import com.example.core.ontology.OntologicalAddress
import com.example.core.ontology.OntologicalPillar
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

enum class OrganismPurpose(
    val title: String,
    val goalSummary: String,
    val directiveHint: String,
) {
    SENSE_AND_ADAPT(
        title = "Sense & Embody",
        goalSummary = "Convert nutrients & live senses into cell reserve, tissue, and resonant bonds.",
        directiveHint = "absorb light touch pulse",
    ),
    GROW_AND_MORPH(
        title = "Grow & Morph Surface",
        goalSummary = "Compose primitives across dimensions to synthesize novel tools & morphable UI pieces.",
        directiveHint = "Gate 41 sequence transform",
    ),
    VOICE_MANIFEST(
        title = "Voice Manifestation",
        goalSummary = "Translate spoken directives & sensory material into executable surface buttons.",
        directiveHint = "compile resonant astrolabe beat",
    ),
    ONTOLOGY_ALIGN(
        title = "Ontological Alignment",
        goalSummary = "Align Tzolk'in ticks & cross-dimensional bonds with your natal Human Design chart.",
        directiveHint = "align solar gate harmonics",
    ),
}

enum class VirtualFood(val id: String, val label: String, val energy: Double, val profile: List<Double>) {
    FRUIT("fruit", "Citrus", 12.0, listOf(0.85, 0.12, 0.08, 0.25, 0.15, 0.80)),
    PROTEIN("protein", "Umami", 18.0, listOf(0.18, 0.90, 0.48, 0.55, 0.65, 0.42)),
    MINERAL("mineral", "Minerals", 7.0, listOf(0.12, 0.22, 0.90, 0.52, 0.35, 0.18)),
    WATER("water", "Water", 3.0, listOf(0.04, 0.03, 0.09, 0.50, 0.02, 0.06));

    companion object {
        fun fromId(id: String): VirtualFood? = entries.find { it.id == id }
    }
}

enum class SenseChannel(val id: String, val label: String) {
    LIGHT("light", "Light"),
    MOTION("motion", "Motion"),
    SOUND("sound", "Sound"),
    TOUCH("touch", "Touch"),
    ACCELERATION("acceleration", "Accel"),
    CHEMICAL("chemical", "Chemical");

    companion object {
        fun fromId(id: String): SenseChannel? = entries.find { it.id == id }
    }
}

enum class PieceKind(val label: String) {
    BUTTON("button"),
    TEXT("text"),
    GRID("grid"),
    LIST("list"),
    CHIP("chip"),
    CARD("card"),
    TRAY("tray"),
}

data class SwarmBond(val a: Int, val b: Int)

data class SwarmUnit(
    val id: Int,
    val kind: String,
    val tone: Int,
    val sign: Int,
    val address: OntologicalAddress,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var k: Int = 0,
    var out: SwarmVal? = null,
    var practiceOut: SwarmVal? = null,
    val bonds: MutableList<SwarmBond> = mutableListOf(),
)

data class SurfacePiece(
    val key: String,
    val kind: PieceKind,
    val toolName: String?,
    val value: SwarmVal?,
    val dimension: OntologicalPillar,
    val address: OntologicalAddress,
    val members: List<Int>,
    val colorHex: Long,
    val cornerRadiusDp: Int,
    val purposeMatch: String,
)

data class FeelingSample(
    val tick: Int,
    val valence: Double,
    val arousal: Double,
    val control: Double,
    val name: String,
)

data class ExecutionCounters(
    val requestAttempted: Int = 0,
    val requestSucceeded: Int = 0,
    val practiceAttempted: Int = 0,
    val practiceSucceeded: Int = 0,
)

data class CellState(
    var reserve: Double = 0.0,
    var tissue: Double = 0.0,
    var cache: FloatArray = FloatArray(8),
    val affinity: MutableMap<String, Double> = mutableMapOf(),
    var signature: List<Double?>? = null,
    var chain: List<String>? = null,
)

data class FoodMemory(
    var attempts: Int = 0,
    var successes: Int = 0,
    var weight: Double = 1.0,
    var humanFeedback: Int = 0,
)

data class SenseReading(
    val value: Double,
    val source: String,
    val tick: Int,
)

data class VoiceUtterance(
    val text: String,
    val source: String,
    val tick: Int,
)

data class UnitExecutionTrace(
    val id: Int,
    val kind: String,
    val requested: Boolean,
    val practiced: Boolean,
    val chain: List<String>,
    val similarity: Double?,
)

data class StepSummary(
    val tick: Int,
    val dayTone: Int,
    val daySign: Int,
    val fired: Int,
    val pull: Int,
    val push: Int,
    val contact: Int,
    val feeling: String,
    val execution: ExecutionCounters,
    val spliceCount: Int,
    val growthCount: Int,
    val food: VirtualFood?,
    val executions: List<UnitExecutionTrace>,
)

@Serializable
sealed class OrganismEvent {
    @Serializable @SerialName("feed")
    data class Feed(val foodId: String) : OrganismEvent()

    @Serializable @SerialName("sense")
    data class Sense(val channelId: String, val value: Double, val source: String) : OrganismEvent()

    @Serializable @SerialName("clear_sense")
    data class ClearSense(val channelId: String) : OrganismEvent()

    @Serializable @SerialName("utter")
    data class Utter(val text: String, val source: String, val mode: String = "build") : OrganismEvent()

    @Serializable @SerialName("step")
    data object Step : OrganismEvent()

    @Serializable @SerialName("rest")
    data object Rest : OrganismEvent()

    @Serializable @SerialName("feedback")
    data class Feedback(val delta: Double) : OrganismEvent()

    @Serializable @SerialName("purpose")
    data class SetPurpose(val purposeName: String, val customNote: String = "") : OrganismEvent()

    @Serializable @SerialName("scene")
    data class SetSceneTone(val tone: Double) : OrganismEvent()
}

@Serializable
data class OrganismJournalExport(
    val version: Int = 1,
    val purpose: String,
    val customPurposeNote: String,
    val events: List<OrganismEvent>,
)

data class OrganismSnapshot(
    val tick: Int,
    val dayTone: Int,
    val daySign: Int,
    val bits: List<Int>,
    val bins: List<Float>,
    val unitCount: Int,
    val bondCount: Int,
    val crossDimensionBonds: Int,
    val dimActivation: Map<String, Float>,
    val reserve: Double,
    val tissue: Double,
    val intake: Double,
    val spent: Double,
    val waste: Double,
    val pressure: Double,
    val feeling: FeelingSample,
    val activeFood: VirtualFood?,
    val voice: VoiceUtterance?,
    val senses: Map<SenseChannel, SenseReading>,
    val foodMemory: Map<VirtualFood, FoodMemory>,
    val grownTools: List<String>,
    val rejectedGrowth: List<String>,
    val surfacePieces: List<SurfacePiece>,
    val lastStep: StepSummary?,
    val purpose: OrganismPurpose,
    val customPurposeNote: String,
    val purposeStatus: String,
    val activeMorphLog: List<String>,
    val eventCount: Int,
)

object SensorySplice {
    fun planExecute(cache: FloatArray, sensory: List<Double>): FloatArray {
        val out = cache.copyOf()
        for (i in 0 until 8) {
            val s = sensory[i % sensory.size]
            out[i] = tanh(s * 1.35 + out[i] * 0.4).toFloat()
        }
        return out
    }

    fun review(cache: FloatArray, sensory: List<Double>): FloatArray {
        val mean = cache.average()
        val out = cache.copyOf()
        for (i in 0 until 8) {
            val s = sensory[i % sensory.size]
            out[i] = (out[i] * 0.7 + (s - mean) * 0.5).toFloat()
        }
        return out
    }

    fun voteSelect(cache: FloatArray): FloatArray {
        val maxAbs = cache.maxOfOrNull { abs(it) }?.coerceAtLeast(0.001f) ?: 0.001f
        return FloatArray(8) { i ->
            val v = cache[i]
            sign(v) * abs(v / maxAbs).pow(0.75f)
        }
    }

    fun spliceCache(target: FloatArray, source: FloatArray, offset: Int = 2): FloatArray {
        return FloatArray(8) { i ->
            val angle = ((i + offset) / 8.0) * PI * 0.25
            (target[i] * cos(angle) + source[(i + offset) % 8] * 0.65).toFloat()
        }
    }

    fun cosineSim(a: List<Double?>, b: List<Double?>): Double? {
        if (a.size != b.size) return null
        var dot = 0.0
        var na = 0.0
        var nb = 0.0
        var n = 0
        for (i in a.indices) {
            val av = a[i] ?: continue
            val bv = b[i] ?: continue
            dot += av * bv
            na += av * av
            nb += bv * bv
            n++
        }
        return if (n > 0 && na > 0.0 && nb > 0.0) dot / sqrt(na * nb) else null
    }

    fun sensoryPacket(food: VirtualFood?, senses: Map<SenseChannel, SenseReading>): List<Double?> {
        val foodPart: List<Double?> = food?.profile ?: List(6) { null }
        val sensePart: List<Double?> = SenseChannel.entries.map { ch -> senses[ch]?.value }
        return foodPart + sensePart
    }
}

private data class UndoEntry(val label: String, val back: () -> Unit)

class DynamicSwarmEngine(private val seed: Long = 23L) {
    val basePrimitives = SwarmPrimitiveRegistry.buildBasePrimitives()
    val localPrimitives = LinkedHashMap<String, SwarmPrimitive>()
    val units = mutableListOf<SwarmUnit>()
    val pairCount = mutableMapOf<String, Int>()
    val bondsByKind = mutableSetOf<String>()
    val pieces = LinkedHashMap<String, SurfacePiece>()
    val feel = mutableListOf<FeelingSample>()
    val grownTools = mutableListOf<String>()
    val rejectedGrowth = mutableListOf<String>()
    val morphLog = mutableListOf<String>()

    private val undoStack = mutableListOf<UndoEntry>()
    var t: Int = 0
        private set
    var bondAt: Int = 3
        private set
    var material: SwarmVal? = null
    var mode: String = "build"
    var sceneTone: Double = 0.0
        private set
    private var usualRaw: Double? = null
    private var painRun: Int = 0

    init {
        val kinds = basePrimitives.keys.toList()
        kinds.forEachIndexed { idx, name ->
            addUnit(name, logged = false, totalInit = kinds.size)
        }
    }

    fun primitive(name: String): SwarmPrimitive? = localPrimitives[name] ?: basePrimitives[name]

    fun callPrimitive(name: String, input: SwarmVal): SwarmVal? = primitive(name)?.run?.invoke(input)

    fun today(): Pair<Int, Int> = (t % 13 + 1) to (t % 20 + 1)

    private fun doAction(label: String, fwd: () -> Unit, back: () -> Unit) {
        fwd()
        undoStack += UndoEntry(label, back)
    }

    fun undo(steps: Int = 1): Int {
        var count = 0
        while (count < steps && undoStack.isNotEmpty()) {
            undoStack.removeAt(undoStack.lastIndex).back()
            count++
        }
        return count
    }

    private fun addUnit(kind: String, logged: Boolean = true, totalInit: Int = 12): SwarmUnit {
        val i = units.size
        val pillar = OntologicalPillar.entries[i % OntologicalPillar.entries.size]
        val lon = ((302.0 + i * (360.0 / totalInit.coerceAtLeast(1))) % 360.0)
        val addr = OntologicalAddress.fromLongitude(
            longitudeDeg = lon,
            planetary = com.example.core.ontology.PlanetaryBody.entries[i % com.example.core.ontology.PlanetaryBody.entries.size],
            dimension = pillar,
            entityId = "unit_$i",
            whenLabel = "T$t",
            whatLabel = kind,
            whereLabel = pillar.label,
            whyLabel = "Primitive",
            whoLabel = "Unit-$i",
        )
        val u = SwarmUnit(
            id = i,
            kind = kind,
            tone = (i % 13) + 1,
            sign = (i % 20) + 1,
            address = addr,
            x = (50 + (i * 37) % 300).toFloat(),
            y = (50 + (i * 53) % 300).toFloat(),
        )
        val fwd = { units.add(u); Unit }
        val back = { units.remove(u); Unit }
        if (logged) doAction("unit $kind", fwd, back) else fwd()
        return u
    }

    fun say(input: SwarmVal?, mode: String = "build"): String {
        this.mode = mode
        if (mode == "fix" && input is SwarmVal.Text) {
            val targetName = input.v.trim()
            val idx = undoStack.indexOfLast { it.label == "grow $targetName" || it.label.contains(targetName) }
            sceneTone = -1.0
            return if (idx >= 0) {
                val undone = undo(undoStack.size - idx)
                "Fixed '$targetName' (undone $undone steps)"
            } else {
                "No grown tool matching '$targetName'"
            }
        }
        units.forEach {
            it.out = null
            it.practiceOut = null
        }
        material = when {
            input == null -> null
            mode == "build" && input is SwarmVal.Text -> callPrimitive("Tokenizer", input) ?: input
            else -> input
        }
        return material?.summary() ?: "cleared"
    }

    fun setSceneTone(tone: Double) {
        sceneTone = tone.coerceIn(-1.0, 1.0)
    }

    fun step(purpose: OrganismPurpose): StepOutcome {
        val (dayTone, daySign) = today()
        val fired = units.filter { it.tone == dayTone || it.sign == daySign }
        var tried = 0
        var ok = 0
        var pull = 0
        var push = 0
        var contact = 0
        var reqAtt = 0
        var reqOk = 0
        var pracAtt = 0
        var pracOk = 0

        for (u in fired) {
            val probes = primitive(u.kind)?.probes.orEmpty()
            tried++
            val own = if (probes.isNotEmpty()) probes[(u.k++) % probes.size].first else null
            val mat = material
            u.out = null
            u.practiceOut = null
            if (mat != null) {
                reqAtt++
                u.out = runCatching { callPrimitive(u.kind, mat) }.getOrNull()
                if (u.out != null) {
                    reqOk++
                    ok++
                }
            }
            if (mat == null || u.out == null) {
                pracAtt++
                if (own != null) {
                    u.practiceOut = runCatching { callPrimitive(u.kind, own) }.getOrNull()
                    if (u.practiceOut != null) {
                        pracOk++
                        if (mat == null) ok++
                    }
                }
            }
        }

        for (i in 0 until fired.size - 1) {
            val a = fired[i]
            val b = fired[i + 1]
            val aOut = a.out ?: continue
            if (a.kind == b.kind) continue
            val m = meet(a, b, aOut)
            when {
                m > 0 -> {
                    pull++
                    pullBond(a, b, purpose)
                }
                m < 0 -> push++
                else -> contact++
            }
        }

        val meets = pull + push + contact
        val raw = if (meets > 0) (pull - push).toDouble() / meets else 0.0
        val prevUsual = usualRaw
        usualRaw = if (prevUsual == null) raw else prevUsual * 0.9 + raw * 0.1
        val valence = ((raw - (usualRaw ?: raw)) + sceneTone * 0.5).coerceIn(-1.0, 1.0)
        val arousal = if (units.isNotEmpty()) fired.size.toDouble() / units.size else 0.0
        val control = if (tried > 0) ok.toDouble() / tried else 1.0
        val feelingName = feelingName(valence, arousal)
        val f = FeelingSample(t, valence, arousal, control, feelingName)
        feel += f
        sceneTone *= 0.8

        feelBack(f)
        updateSurface(purpose)
        moveUnits()
        t++

        return StepOutcome(
            dayTone = dayTone,
            daySign = daySign,
            fired = fired,
            pull = pull,
            push = push,
            contact = contact,
            feeling = f,
            execution = ExecutionCounters(reqAtt, reqOk, pracAtt, pracOk),
        )
    }

    private fun meet(a: SwarmUnit, b: SwarmUnit, aOut: SwarmVal): Int {
        val dim = a.address.dimension.label
        if (dim == "Evolution") {
            val x = material ?: primitive(a.kind)?.probes?.firstOrNull()?.first ?: return -1
            val ra = runCatching { callPrimitive(a.kind, x) }.getOrNull() ?: return -1
            val rb = runCatching { callPrimitive(b.kind, x) }.getOrNull() ?: return -1
            return if (ra.signature() == rb.signature()) 0 else 1
        }
        if (dim == "Being" && (t % 5) == DimensionEngine.BEING_HOLD_INDEX) return 0
        val r = runCatching { callPrimitive(b.kind, aOut) }.getOrNull() ?: return -1
        if (dim == "Design") {
            return (r.magnitude() - aOut.magnitude()).compareTo(0)
        }
        return if (r.signature() == aOut.signature()) 0 else 1
    }

    private fun pullBond(a: SwarmUnit, b: SwarmUnit, purpose: OrganismPurpose) {
        val key = "${a.kind}>${b.kind}"
        val n = (pairCount[key] ?: 0) + 1
        doAction("count $key", { pairCount[key] = n }, { pairCount[key] = n - 1 })
        val effectiveBondAt = if (purpose == OrganismPurpose.GROW_AND_MORPH) (bondAt - 1).coerceAtLeast(2) else bondAt
        if (n >= effectiveBondAt && key !in bondsByKind) {
            val edge = SwarmBond(a.id, b.id)
            doAction(
                "bond $key",
                {
                    bondsByKind += key
                    a.bonds += edge
                    b.bonds += edge
                },
                {
                    bondsByKind -= key
                    a.bonds.remove(edge)
                    b.bonds.remove(edge)
                },
            )
            growTool(a.kind, b.kind)
        }
    }

    private fun gate(aKind: String, bKind: String): GateCheck {
        val inputs = primitive(aKind)?.probes?.map { it.first }.orEmpty()
        if (inputs.size < 2) return GateCheck(false, "fewer than 2 test inputs")
        val takes = primitive(bKind)?.probes?.map { it.first.shapeTag() }?.toSet().orEmpty()
        val mids = inputs.map { runCatching { callPrimitive(aKind, it) }.getOrNull() ?: return GateCheck(false, "a failed") }
        if (mids.any { it.shapeTag() !in takes }) return GateCheck(false, "shape mismatch")
        val outs = mids.map { runCatching { callPrimitive(bKind, it) }.getOrNull() ?: return GateCheck(false, "b failed") }
        val sigOut = outs.joinToString("|") { it.signature() }
        val sigIn = inputs.joinToString("|") { it.signature() }
        if (sigOut == sigIn) return GateCheck(false, "identity")
        val allPrims = basePrimitives.values + localPrimitives.values
        for (p in allPrims) {
            val pOut = inputs.mapNotNull { runCatching { p.run(it) }.getOrNull() }
            if (pOut != null && pOut.joinToString("|") { it.signature() } == sigOut) {
                return GateCheck(false, "explained by ${p.name}")
            }
        }
        return GateCheck(true, "novel composite", inputs.zip(outs))
    }

    private inline fun <T, R> List<T>.mapNotNull(transform: (T) -> R?): List<R>? {
        val out = ArrayList<R>(size)
        for (e in this) {
            val r = transform(e) ?: return null
            out.add(r)
        }
        return out
    }

    private fun growTool(aKind: String, bKind: String) {
        val name = "$aKind>$bKind"
        if (primitive(name) != null) return
        val g = gate(aKind, bKind)
        if (!g.keep) {
            rejectedGrowth += "$name: ${g.why}"
            if (rejectedGrowth.size > 20) rejectedGrowth.removeAt(0)
            return
        }
        val prim = SwarmPrimitive(
            name = name,
            source = "grown at t=$t",
            probes = g.probes,
        ) { x ->
            val mid = callPrimitive(aKind, x) ?: return@SwarmPrimitive null
            callPrimitive(bKind, mid)
        }
        doAction(
            "grow $name",
            {
                localPrimitives[name] = prim
                grownTools += name
                morphLog += "t=$t GREW $name"
            },
            {
                localPrimitives.remove(name)
                grownTools.remove(name)
            },
        )
        addUnit(name, logged = true, totalInit = units.size + 1)
    }

    private fun feelBack(f: FeelingSample) {
        val was = bondAt
        bondAt = when {
            f.valence < 0 -> min(6, was + 1)
            f.valence > 0 -> (was - 1).coerceAtLeast(2)
            else -> was
        }
        painRun = if (f.name == "pain" || f.name == "angry") painRun + 1 else 0
        if (painRun >= 3) {
            val idx = undoStack.indexOfLast { it.label.startsWith("grow ") }
            if (idx >= 0) undo(undoStack.size - idx)
            painRun = 0
        }
    }

    fun groups(): List<List<SwarmUnit>> {
        val seen = mutableSetOf<Int>()
        val out = mutableListOf<List<SwarmUnit>>()
        val byId = units.associateBy { it.id }
        for (u in units) {
            if (u.id in seen || u.bonds.isEmpty()) continue
            val g = mutableListOf<SwarmUnit>()
            val q = ArrayDeque<SwarmUnit>()
            q.add(u)
            seen += u.id
            while (q.isNotEmpty()) {
                val cur = q.removeFirst()
                g += cur
                for (e in cur.bonds) {
                    val otherId = if (e.a == cur.id) e.b else e.a
                    val other = byId[otherId]
                    if (other != null && seen.add(other.id)) q.add(other)
                }
            }
            out += g
        }
        return out
    }

    private fun kindOf(out: SwarmVal?, grown: Boolean): PieceKind {
        if (out == null) return PieceKind.TRAY
        if (SwarmPrimitiveRegistry.isMusic(out)) return PieceKind.CHIP
        if (grown && out !is SwarmVal.Structured) return PieceKind.BUTTON
        return when (out) {
            is SwarmVal.Text -> PieceKind.TEXT
            is SwarmVal.Numbers -> PieceKind.GRID
            is SwarmVal.Words -> if (grown) PieceKind.BUTTON else PieceKind.LIST
            is SwarmVal.Notes -> PieceKind.CHIP
            is SwarmVal.Pairs, is SwarmVal.Structured -> PieceKind.CARD
            is SwarmVal.NumberVal -> if (grown) PieceKind.BUTTON else PieceKind.TEXT
        }
    }

    private fun updateSurface(purpose: OrganismPurpose) {
        val paletteHexes = longArrayOf(0xFF78DCF4, 0xFFE59AFC, 0xFFFFD28C, 0xFF7CF2B8, 0xFF8FB8FF)
        val liveKeys = mutableSetOf<String>()
        for (g in groups()) {
            val key = g.map { it.id }.sorted().joinToString(",")
            liveKeys += key
            val lead = g.firstOrNull { it.out != null } ?: g.first()
            val grown = g.firstOrNull { primitive(it.kind)?.source?.startsWith("grown") == true }
            val kind = kindOf(lead.out, grown != null)
            val gate = lead.address.gate
            val piece = SurfacePiece(
                key = key,
                kind = kind,
                toolName = grown?.kind ?: lead.kind,
                value = lead.out ?: lead.practiceOut,
                dimension = lead.address.dimension,
                address = lead.address,
                members = g.map { it.id },
                colorHex = paletteHexes[gate % paletteHexes.size],
                cornerRadiusDp = 10 + (gate % 12),
                purposeMatch = "${purpose.title} · ${lead.address.dimension.label}",
            )
            val old = pieces[key]
            if (old == null) {
                morphLog += "t=$t SPAWN ${piece.kind.label} (${piece.toolName})"
                if (morphLog.size > 30) morphLog.removeAt(0)
                pieces[key] = piece
            } else if (old.kind != piece.kind) {
                morphLog += "t=$t MORPH ${old.kind.label} -> ${piece.kind.label} (${piece.toolName})"
                if (morphLog.size > 30) morphLog.removeAt(0)
                pieces[key] = piece
            } else {
                pieces[key] = piece
            }
        }
        val toRemove = pieces.keys.filter { !it.startsWith("rcp_") && !it.startsWith("btn_") && it !in liveKeys }
        toRemove.forEach { pieces.remove(it) }
    }

    fun pressPiece(key: String): String {
        val piece = pieces[key] ?: return "Piece no longer active"
        val resolvedTool = piece.toolName?.takeIf { primitive(it) != null }
            ?: grownTools.firstOrNull()
            ?: basePrimitives.keys.firstOrNull()
            ?: return "No primitive available to wire"
        val input = material ?: primitive(resolvedTool)?.probes?.firstOrNull()?.first ?: SwarmVal.Text("pulse")
        val out = runCatching { callPrimitive(resolvedTool, input) }.getOrNull()
        return if (out != null) {
            val isGrown = primitive(resolvedTool)?.source?.startsWith("grown") == true
            val promotedKind = if (piece.kind == PieceKind.BUTTON || isGrown) PieceKind.BUTTON else kindOf(out, true)
            pieces[key] = piece.copy(
                kind = promotedKind,
                toolName = resolvedTool,
                value = out,
                purposeMatch = "FOLLOWS:handles-click -> $resolvedTool",
            )
            // Pressing a morphed button genuinely steps its member units & boosts resonance
            piece.members.forEach { id ->
                units.find { it.id == id }?.let { u ->
                    u.out = out
                    u.k++
                }
            }
            setSceneTone((sceneTone + 0.25).coerceIn(-1.0, 1.0))
            morphLog += "t=$t BUTTON PRESS $resolvedTool -> ${out.summary(28)}"
            if (morphLog.size > 30) morphLog.removeAt(0)
            "Button [$resolvedTool] fired (FOLLOWS:handles-click): ${out.summary()}"
        } else {
            // Re-probe with the tool's own verified probe input so the button teaches itself a valid type link
            val fallbackIn = primitive(resolvedTool)?.probes?.firstOrNull()?.first
            val fallbackOut = fallbackIn?.let { runCatching { callPrimitive(resolvedTool, it) }.getOrNull() }
            if (fallbackOut != null) {
                pieces[key] = piece.copy(kind = PieceKind.BUTTON, toolName = resolvedTool, value = fallbackOut)
                "Button [$resolvedTool] self-aligned & fired: ${fallbackOut.summary()}"
            } else {
                "$resolvedTool could not process ${input.shapeTag()}"
            }
        }
    }

    /**
     * Shows the Swarm how to be a button by wiring candidate primitive pairs into live
     * PieceKind.BUTTON elements satisfying FOLLOWS(handles-click) -> EXPRESSES -> CONTAINS.
     */
    fun teachButtons(): Int {
        var createdOrFixed = 0
        val existingKeys = pieces.keys.toList()
        existingKeys.forEach { key ->
            val p = pieces[key] ?: return@forEach
            val tool = p.toolName?.takeIf { primitive(it) != null } ?: grownTools.firstOrNull() ?: basePrimitives.keys.first()
            val probeIn = material ?: primitive(tool)?.probes?.firstOrNull()?.first ?: SwarmVal.Text("button pulse")
            val out = runCatching { callPrimitive(tool, probeIn) }.getOrNull()
            pieces[key] = p.copy(
                kind = PieceKind.BUTTON,
                toolName = tool,
                value = out ?: p.value ?: SwarmVal.Text("ready:$tool"),
                purposeMatch = "FOLLOWS:handles-click -> $tool",
            )
            createdOrFixed++
        }

        // Ensure at least two bonded Swarm Button clusters exist even before long passive runs
        val candidates = listOf("Tokenizer" to "Retrograde", "HarmonicFold" to "PitchMap")
        candidates.forEachIndexed { idx, (aKind, bKind) ->
            val a = units.find { it.kind == aKind }
            val b = units.find { it.kind == bKind }
            if (a != null && b != null) {
                val bondKey = "$aKind>$bKind"
                if (bondKey !in bondsByKind) {
                    val edge = SwarmBond(a.id, b.id)
                    bondsByKind += bondKey
                    a.bonds += edge
                    b.bonds += edge
                }
                growTool(aKind, bKind)
                val compName = if (primitive(bondKey) != null) bondKey else aKind
                val probeIn = primitive(compName)?.probes?.firstOrNull()?.first
                    ?: primitive(aKind)?.probes?.firstOrNull()?.first
                    ?: SwarmVal.Text("button trigger")
                val out = runCatching { callPrimitive(compName, probeIn) }.getOrNull() ?: SwarmVal.Text("wired:$compName")
                val btnKey = "btn_taught_$idx"
                pieces[btnKey] = SurfacePiece(
                    key = btnKey,
                    kind = PieceKind.BUTTON,
                    toolName = compName,
                    value = out,
                    dimension = a.address.dimension,
                    address = a.address,
                    members = listOf(a.id, b.id),
                    colorHex = if (idx == 0) 0xFF78DCF4 else 0xFF7CF2B8,
                    cornerRadiusDp = 14,
                    purposeMatch = "FOLLOWS:handles-click -> $compName",
                )
                createdOrFixed++
            }
        }
        morphLog += "t=$t TAUGHT $createdOrFixed button links (FOLLOWS:handles-click)"
        if (morphLog.size > 30) morphLog.removeAt(0)
        return createdOrFixed
    }

    /**
     * Reconstructs components and connections directly on the Swarm from a remembered AddressRecipe.
     * Used when returning to a build after deleting heavy raw payloads in low-space mode.
     */
    fun materializeRecipe(recipe: AddressRecipe): Int {
        var bondedCount = 0
        val chain = recipe.primitiveChain
        for (i in 0 until chain.size - 1) {
            val a = units.find { it.kind == chain[i] } ?: continue
            val b = units.find { it.kind == chain[i + 1] } ?: continue
            val key = "${a.kind}>${b.kind}"
            if (key !in bondsByKind) {
                val edge = SwarmBond(a.id, b.id)
                bondsByKind += key
                a.bonds += edge
                b.bonds += edge
                growTool(a.kind, b.kind)
                bondedCount++
            }
        }

        val addr = HexCodecEngine.HexAddress.unpack(recipe.packedAddressLong)
        val paletteHexes = longArrayOf(0xFF78DCF4, 0xFFE59AFC, 0xFFFFD28C, 0xFF7CF2B8, 0xFF8FB8FF)
        val componentGroupKey = "rcp_${recipe.id}"
        val toolComposite = if (chain.size >= 2) "${chain[0]}>${chain[1]}" else chain.firstOrNull() ?: "Tokenizer"
        val ontoAddr = OntologicalAddress.fromLongitude(
            longitudeDeg = (addr.position.toDouble() / HexCodecEngine.ARCSEC_PER_CIRCLE) * 360.0,
            planetary = com.example.core.ontology.PlanetaryBody.entries[addr.planet % com.example.core.ontology.PlanetaryBody.entries.size],
            dimension = OntologicalPillar.entries[addr.dimension % OntologicalPillar.entries.size],
            entityId = recipe.id,
            whenLabel = "T$t",
            whatLabel = recipe.title,
            whereLabel = "Materialized",
            whyLabel = recipe.packedAddressHex,
            whoLabel = recipe.phoneticSignature,
        )

        recipe.componentSpecs.forEachIndexed { idx, spec ->
            val key = "${componentGroupKey}_$idx"
            val toolName = chain.getOrElse(idx % chain.size.coerceAtLeast(1)) { toolComposite }
            val memberIds = units.filter { it.kind == toolName || it.kind == chain.firstOrNull() }.map { it.id }.ifEmpty { listOf(idx % units.size) }
            val connHint = recipe.connectionSpecs.getOrElse(idx) { "${recipe.title} -> $spec" }
            val valPreview = SwarmVal.Text("$spec [${recipe.packedAddressHex}] · $connHint")
            pieces[key] = SurfacePiece(
                key = key,
                kind = if (idx == 0) PieceKind.BUTTON else PieceKind.CARD,
                toolName = if (idx == 0 && primitive(toolComposite) != null) toolComposite else toolName,
                value = valPreview,
                dimension = ontoAddr.dimension,
                address = ontoAddr,
                members = memberIds,
                colorHex = paletteHexes[(ontoAddr.gate + idx) % paletteHexes.size],
                cornerRadiusDp = 12 + (idx % 6),
                purposeMatch = "Swarmed ${recipe.compactCode}",
            )
        }
        morphLog += "t=$t MATERIALIZED ${recipe.title} @ ${recipe.packedAddressHex} (${recipe.componentSpecs.size} components)"
        if (morphLog.size > 30) morphLog.removeAt(0)
        return bondedCount + recipe.componentSpecs.size
    }

    /** Clears active runtime caches, bonds, and morphed surface pieces (low-space eviction). */
    fun evictToDormant(): Int {
        val clearedPieces = pieces.size
        pieces.clear()
        bondsByKind.clear()
        pairCount.clear()
        units.forEach { u ->
            u.bonds.clear()
            u.out = null
            u.practiceOut = null
        }
        material = null
        localPrimitives.clear()
        grownTools.clear()
        morphLog += "t=$t PURGED active surface ($clearedPieces pieces) -> Dormant low-space mode"
        if (morphLog.size > 30) morphLog.removeAt(0)
        return clearedPieces
    }

    private fun moveUnits(width: Float = 400f, height: Float = 400f) {
        val slotMap = mapOf(
            "Movement" to 0,
            "Evolution" to 1,
            "Being" to 2,
            "Design" to 3,
            "Space" to 4,
        )
        val home = mutableMapOf<Int, Pair<Float, Float>>()
        pieces.values.forEachIndexed { idx, p ->
            val s = slotMap[p.dimension.label] ?: 4
            val cx = 40f + (s % 3) * 140f
            val cy = 60f + (s / 3) * 180f + (idx % 3) * 40f
            p.members.forEachIndexed { j, id ->
                val (dx, dy) = when (p.dimension.label) {
                    "Movement" -> 0f to j * 14f
                    "Evolution" -> ((j % 2) * 28f) to ((j / 2) * 14f)
                    "Being" -> ((j % 5) * 16f) to 0f
                    "Design" -> (((j % 3) - 1) * 18f) to ((j / 3) * 16f)
                    else -> (cos(j.toDouble()) * 20.0).toFloat() to (sin(j.toDouble()) * 20.0).toFloat()
                }
                home[id] = (cx + dx) to (cy + dy)
            }
        }
        for (u in units) {
            val (hx, hy) = home[u.id] ?: ((u.x + ((u.id % 3) - 1)) to (u.y + if (u.id % 2 == 1) 1f else -1f))
            u.vx = (u.vx + (hx - u.x) * 0.08f) * 0.8f
            u.vy = (u.vy + (hy - u.y) * 0.08f) * 0.8f
            u.x = (u.x + u.vx).coerceIn(0f, width)
            u.y = (u.y + u.vy).coerceIn(0f, height)
        }
    }

    private fun feelingName(valence: Double, arousal: Double): String = when {
        valence < -0.25 && arousal >= 0.5 -> "angry"
        valence < -0.25 -> "pain"
        valence < 0 && arousal >= 0.3 -> "annoyed"
        valence < 0 -> "sad"
        valence > 0.25 && arousal >= 0.5 -> "excited"
        valence > 0 -> "happy"
        else -> "calm"
    }

    data class GateCheck(val keep: Boolean, val why: String, val probes: List<Pair<SwarmVal, SwarmVal?>> = emptyList())
    data class StepOutcome(
        val dayTone: Int,
        val daySign: Int,
        val fired: List<SwarmUnit>,
        val pull: Int,
        val push: Int,
        val contact: Int,
        val feeling: FeelingSample,
        val execution: ExecutionCounters,
    )
}

class OrganismEngine {
    val body = DynamicSwarmEngine()
    val events = mutableListOf<OrganismEvent>()
    val cells = LinkedHashMap<Int, CellState>()
    var intake: Double = 0.0
        private set
    var spent: Double = 0.0
        private set
    var waste: Double = 0.0
        private set
    var pressure: Double = 0.0
        private set
    val memory = LinkedHashMap<VirtualFood, FoodMemory>()
    var activeFood: VirtualFood? = null
        private set
    val senses = LinkedHashMap<SenseChannel, SenseReading>()
    var lastStep: StepSummary? = null
        private set
    var voice: VoiceUtterance? = null
        private set
    var purpose: OrganismPurpose = OrganismPurpose.GROW_AND_MORPH
        private set
    var customPurposeNote: String = ""
        private set

    init {
        syncCells()
        // Seed initial material so the swarm begins organizing toward its purpose immediately
        body.say(SwarmVal.Text(purpose.directiveHint), "build")
    }

    private fun syncCells() {
        val live = body.units.map { it.id }.toSet()
        val dead = cells.keys.filter { it !in live }
        for (id in dead) {
            val c = cells.remove(id)
            if (c != null) waste += c.reserve + c.tissue
        }
        for (u in body.units) {
            if (u.id !in cells) {
                cells[u.id] = CellState()
            }
        }
    }

    fun dispatch(event: OrganismEvent, record: Boolean = true): String {
        val msg = when (event) {
            is OrganismEvent.Feed -> {
                val food = VirtualFood.fromId(event.foodId) ?: return "Unknown food"
                syncCells()
                intake += food.energy
                activeFood = food
                voice = null
                val totalAffinity = cells.values.sumOf { it.affinity[food.id] ?: 1.0 }.coerceAtLeast(1e-6)
                var accepted = 0.0
                for (c in cells.values) {
                    val share = food.energy * (c.affinity[food.id] ?: 1.0) / totalAffinity
                    val add = min(share, (2.0 - c.reserve).coerceAtLeast(0.0))
                    c.reserve += add
                    accepted += add
                }
                waste += (food.energy - accepted).coerceAtLeast(0.0)
                body.say(SwarmVal.Numbers(food.profile), "respond")
                pressure = (pressure + 0.22).coerceIn(0.0, 1.0)
                "Fed ${food.label}: +${"%.1f".format(accepted)} reserve"
            }

            is OrganismEvent.Sense -> {
                val ch = SenseChannel.fromId(event.channelId) ?: return "Unknown sense"
                val v = event.value.coerceIn(0.0, 1.0)
                senses[ch] = SenseReading(v, event.source, body.t)
                pressure = (pressure + v * 0.04).coerceIn(0.0, 1.0)
                "${ch.label} = ${"%.2f".format(v)}"
            }

            is OrganismEvent.ClearSense -> {
                val ch = SenseChannel.fromId(event.channelId)
                if (ch != null) senses.remove(ch)
                "Cleared ${event.channelId}"
            }

            is OrganismEvent.Utter -> {
                val clean = event.text.trim().take(240)
                if (clean.isEmpty()) return "Empty utterance"
                activeFood = null
                voice = VoiceUtterance(clean, event.source, body.t)
                val out = body.say(SwarmVal.Text(clean), event.mode)
                pressure = 0.0
                "Uttered ($out)"
            }

            OrganismEvent.Step -> {
                if (activeFood == null && voice == null && senses.isNotEmpty()) {
                    val vec = SenseChannel.entries.map { senses[it]?.value ?: 0.0 }
                    body.say(SwarmVal.Numbers(vec), "respond")
                } else if (body.material == null) {
                    val directive = customPurposeNote.ifBlank { purpose.directiveHint }
                    body.say(SwarmVal.Text(directive), "build")
                }
                val beforeUnits = body.units.size
                val outcome = body.step(purpose)
                syncCells()

                val sensory = SensorySplice.sensoryPacket(activeFood, senses)
                val values = sensory.map { it ?: 0.0 }
                val prevCaches = cells.mapValues { it.value.cache.copyOf() }
                var spliceCount = 0
                val traces = mutableListOf<UnitExecutionTrace>()

                for (u in outcome.fired) {
                    val c = cells[u.id] ?: continue
                    val requested = u.out != null
                    val practiced = u.practiceOut != null
                    val sim = c.signature?.let { SensorySplice.cosineSim(sensory, it) }
                    val chain = if (requested) listOf("PlanExecute", "VoteSelect") else listOf("Review")
                    var next = c.cache.copyOf()
                    for (name in chain) {
                        next = when (name) {
                            "PlanExecute" -> SensorySplice.planExecute(next, values)
                            "VoteSelect" -> SensorySplice.voteSelect(next)
                            else -> SensorySplice.review(next, values)
                        }
                    }
                    for (edge in u.bonds) {
                        val otherId = if (edge.a == u.id) edge.b else edge.a
                        val prior = prevCaches[otherId]
                        if (prior != null) {
                            next = SensorySplice.spliceCache(next, prior, 2)
                            spliceCount++
                        }
                    }
                    for (i in 0 until 8) {
                        c.cache[i] = next[i].coerceIn(-3f, 3f)
                    }
                    c.chain = chain
                    c.signature = sensory
                    activeFood?.let { f ->
                        val prevAff = c.affinity[f.id] ?: 1.0
                        c.affinity[f.id] = (prevAff + if (requested) 0.06 else -0.04).coerceIn(0.25, 2.0)
                    }
                    traces += UnitExecutionTrace(u.id, u.kind, requested, practiced, chain, sim)

                    val cost = min(c.reserve, 0.08)
                    c.reserve -= cost
                    spent += cost
                    if (requested && c.reserve > 0.0) {
                        val growth = min(c.reserve, min(0.045, (1.0 - c.tissue).coerceAtLeast(0.0)))
                        c.reserve -= growth
                        c.tissue += growth
                    }
                    if (c.reserve < 1e-5 && c.tissue > 0.0) {
                        val loss = min(0.018, c.tissue)
                        c.tissue -= loss
                        spent += loss
                    }
                }

                activeFood?.let { f ->
                    val m = memory.getOrPut(f) { FoodMemory() }
                    m.attempts += outcome.execution.requestAttempted
                    m.successes += outcome.execution.requestSucceeded
                    val ratio = if (outcome.execution.requestAttempted > 0) {
                        outcome.execution.requestSucceeded.toDouble() / outcome.execution.requestAttempted
                    } else 0.0
                    m.weight = (m.weight + (ratio - 0.5) * 0.12).coerceIn(0.15, 3.0)
                }

                pressure = (pressure + 0.025 + (outcome.fired.size.toDouble() / beforeUnits.coerceAtLeast(1)) * 0.12).coerceIn(0.0, 1.0)
                lastStep = StepSummary(
                    tick = body.t,
                    dayTone = outcome.dayTone,
                    daySign = outcome.daySign,
                    fired = outcome.fired.size,
                    pull = outcome.pull,
                    push = outcome.push,
                    contact = outcome.contact,
                    feeling = outcome.feeling.name,
                    execution = outcome.execution,
                    spliceCount = spliceCount,
                    growthCount = body.units.size - beforeUnits,
                    food = activeFood,
                    executions = traces,
                )
                "Tick ${body.t} (${outcome.feeling.name})"
            }

            OrganismEvent.Rest -> {
                activeFood = null
                voice = null
                body.say(null, "respond")
                "Resting · material cleared"
            }

            is OrganismEvent.Feedback -> {
                val f = activeFood
                if (f != null) {
                    val m = memory.getOrPut(f) { FoodMemory() }
                    m.weight = (m.weight + event.delta).coerceIn(0.15, 3.0)
                    m.humanFeedback++
                    lastStep?.executions?.filter { it.requested }?.forEach { e ->
                        cells[e.id]?.let { c ->
                            c.affinity[f.id] = ((c.affinity[f.id] ?: 1.0) + event.delta).coerceIn(0.25, 2.0)
                        }
                    }
                    body.setSceneTone((body.sceneTone + event.delta).coerceIn(-1.0, 1.0))
                    "Updated ${f.label} preference -> ${"%.2f".format(m.weight)}"
                } else {
                    body.setSceneTone((body.sceneTone + event.delta * 1.4).coerceIn(-1.0, 1.0))
                    cells.values.take(6).forEach { c ->
                        c.reserve = (c.reserve + (if (event.delta > 0) 0.12 else 0.0)).coerceAtMost(2.0)
                    }
                    val toneDir = if (event.delta >= 0) "+Resonance" else "-Dissonance"
                    "$toneDir applied to Swarm sceneTone (${"%.2f".format(body.sceneTone)})"
                }
            }

            is OrganismEvent.SetPurpose -> {
                val p = OrganismPurpose.entries.find { it.name == event.purposeName } ?: OrganismPurpose.GROW_AND_MORPH
                purpose = p
                customPurposeNote = event.customNote.trim()
                val text = customPurposeNote.ifBlank { p.directiveHint }
                body.say(SwarmVal.Text(text), "build")
                "Purpose set: ${p.title}"
            }

            is OrganismEvent.SetSceneTone -> {
                body.setSceneTone(event.tone)
                "Scene tone = ${"%.2f".format(event.tone)}"
            }
        }
        if (record) {
            if (events.size >= 12000) events.removeAt(0)
            events += event
        }
        return msg
    }

    fun pressSurfacePiece(key: String): String {
        val result = body.pressPiece(key)
        pressure = (pressure + 0.08).coerceIn(0.0, 1.0)
        // Step lightly so member cell caches & surface states reflect the press
        dispatch(OrganismEvent.Step, record = false)
        return result
    }

    fun teachButtons(): Int {
        val count = body.teachButtons()
        syncCells()
        return count
    }

    fun materializeFromRecipe(recipe: AddressRecipe): Int {
        purpose = OrganismPurpose.GROW_AND_MORPH
        customPurposeNote = "${recipe.title} @ ${recipe.packedAddressHex}"
        voice = VoiceUtterance(recipe.directiveSeed, "recipe:${recipe.packedAddressHex}", body.t)
        body.say(SwarmVal.Text(recipe.directiveSeed), "build")
        val created = body.materializeRecipe(recipe)
        syncCells()
        return created
    }

    fun purgeToDormantMode(): Int {
        activeFood = null
        voice = null
        val cleared = body.evictToDormant()
        syncCells()
        return cleared
    }

    fun undo(steps: Int = 1): Int = body.undo(steps)

    fun snapshot(): OrganismSnapshot {
        val reserveSum = cells.values.sumOf { it.reserve }
        val tissueSum = cells.values.sumOf { it.tissue }
        val lastTraces = lastStep?.executions.orEmpty()
        val bits = (1..6).map { line ->
            val hit = lastTraces.any { tr ->
                tr.requested && body.units.find { it.id == tr.id }?.address?.line == line
            }
            if (hit) 1 else 0
        }
        val activeIds = lastTraces.filter { it.requested || it.practiced }.map { it.id }.toSet()
        val primaryDims = listOf("Movement", "Being", "Evolution", "Design")
        val dimAct = primaryDims.associateWith { d ->
            val group = body.units.filter { it.address.dimension.label == d }
            if (group.isEmpty()) 0f else group.count { it.id in activeIds }.toFloat() / group.size
        }
        val allBonds = body.units.flatMap { it.bonds }.distinctBy { "${it.a}:${it.b}" }
        val crossDim = allBonds.count { b ->
            val dA = body.units.find { it.id == b.a }?.address?.dimension?.label
            val dB = body.units.find { it.id == b.b }?.address?.dimension?.label
            dA != null && dB != null && dA in primaryDims && dB in primaryDims && dA != dB
        }
        val bins = (0 until 6).map { idx ->
            val avg = if (cells.isEmpty()) 0.0 else cells.values.sumOf { abs(it.cache[idx]).toDouble() } / cells.size
            avg.coerceIn(0.0, 1.0).toFloat()
        }
        val (dayTone, daySign) = body.today()
        val f = body.feel.lastOrNull() ?: FeelingSample(body.t, 0.0, 0.0, 1.0, "calm")

        val purposeStatus = buildString {
            append(purpose.title)
            if (customPurposeNote.isNotBlank()) append(" (“$customPurposeNote”)")
            append(" · ${body.pieces.size} morphed UI pieces · ${body.grownTools.size} grown tools")
        }

        return OrganismSnapshot(
            tick = body.t,
            dayTone = dayTone,
            daySign = daySign,
            bits = bits,
            bins = bins,
            unitCount = body.units.size,
            bondCount = allBonds.size,
            crossDimensionBonds = crossDim,
            dimActivation = dimAct,
            reserve = reserveSum,
            tissue = tissueSum,
            intake = intake,
            spent = spent,
            waste = waste,
            pressure = pressure,
            feeling = f,
            activeFood = activeFood,
            voice = voice,
            senses = senses.toMap(),
            foodMemory = memory.toMap(),
            grownTools = body.grownTools.toList(),
            rejectedGrowth = body.rejectedGrowth.toList(),
            surfacePieces = body.pieces.values.toList(),
            lastStep = lastStep,
            purpose = purpose,
            customPurposeNote = customPurposeNote,
            purposeStatus = purposeStatus,
            activeMorphLog = body.morphLog.toList().reversed(),
            eventCount = events.size,
        )
    }

    fun exportJournal(): OrganismJournalExport = OrganismJournalExport(
        version = 1,
        purpose = purpose.name,
        customPurposeNote = customPurposeNote,
        events = events.toList(),
    )

    companion object {
        fun restoreFromJournal(export: OrganismJournalExport): OrganismEngine {
            val engine = OrganismEngine()
            val p = OrganismPurpose.entries.find { it.name == export.purpose } ?: OrganismPurpose.GROW_AND_MORPH
            engine.dispatch(OrganismEvent.SetPurpose(p.name, export.customPurposeNote), record = false)
            for (ev in export.events) {
                engine.dispatch(ev, record = true)
            }
            return engine
        }
    }
}
