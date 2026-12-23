package com.example.core.swarm

import kotlin.math.abs

/**
 * Dimensional layout and chain structure engine from dimensions.mjs.
 */
object DimensionEngine {
    val FIELDS = listOf(
        "dimension", "planetary", "zodiac", "gate", "line", "color", "tone", "base",
        "degree", "minute", "second", "arc", "house"
    )

    val WHEEL = intArrayOf(
        41, 19, 13, 49, 30, 55, 37, 63, 22, 36, 25, 17, 21, 51, 42, 3,
        27, 24, 2, 23, 8, 20, 16, 35, 45, 12, 15, 52, 39, 53, 62, 56,
        31, 33, 7, 4, 29, 59, 40, 64, 47, 6, 46, 18, 48, 57, 32, 50,
        28, 44, 1, 43, 14, 34, 9, 5, 26, 11, 10, 58, 38, 54, 61, 60
    )

    val CHAINS = mapOf(
        "Movement" to "Movement is Energy. Energy is Creation. Creation is Seeing. Seeing is Landscape. Landscape is Environment.",
        "Evolution" to "Evolution is Gravity. Gravity is Memory. Memory is Taste. Taste is Love. Love is Light.",
        "Being" to "Being is Matter. Matter is. Matter is Touch. Touch is Sex. Sex is Survival.",
        "Design" to "Design is Structure. Structure is Progress. Progress is Smelt. Smelling is Life. Life is Art.",
        "Space" to "Space is Form. Form is Illusion. Illusion is Hearing. Hearing is Music. Music is Freedom.",
    )

    val SHAPES = mapOf(
        "Movement" to "stacked",
        "Evolution" to "sideways",
        "Being" to "sequence",
        "Design" to "ternary",
        "Space" to "unresolved",
    )

    data class ChainStep(val from: String, val to: String, val hold: Boolean)
    data class ChainWalk(val steps: List<ChainStep>, val terms: List<String>, val layers: Int)

    fun walkChain(text: String): ChainWalk {
        val steps = mutableListOf<ChainStep>()
        val terms = mutableListOf<String>()
        val norm = { w: String -> w.lowercase().removeSuffix("ing").removeSuffix("t") }
        for (raw in text.split('.').map { it.trim() }.filter { it.isNotEmpty() }) {
            val parts = raw.split(Regex("\\s+is\\s*"), limit = 2)
            val from = parts.getOrElse(0) { "" }.trim()
            val to = parts.getOrElse(1) { "" }.trim()
            if (terms.isEmpty()) terms += from
            val isNew = to.isNotEmpty() && terms.none { norm(it) == norm(to) }
            steps += ChainStep(from = from, to = to.ifEmpty { from }, hold = !isNew)
            if (isNew) terms += to
        }
        return ChainWalk(steps = steps, terms = terms, layers = terms.size)
    }

    val BEING_HOLD_INDEX: Int by lazy {
        walkChain(CHAINS.getValue("Being")).steps.indexOfFirst { it.hold }.coerceAtLeast(1)
    }

    fun rotationOffset(gate: Int, t: Int = 0): Int {
        val k = WHEEL.indexOf(gate).coerceAtLeast(0)
        return (k + t) % FIELDS.size
    }

    fun arrangedSummary(dimension: String, gate: Int, t: Int = 0): String {
        val shape = SHAPES[dimension] ?: "unresolved"
        val chain = walkChain(CHAINS[dimension] ?: "")
        val rot = rotationOffset(gate, t)
        val leadField = FIELDS[rot]
        return "$dimension ($shape · ${chain.layers} layers · lead=$leadField)"
    }
}

/**
 * Typed values exchanged among dynamic swarm primitives so composition is type-safe and inspectable.
 */
sealed class SwarmVal {
    data class Text(val v: String) : SwarmVal()
    data class NumberVal(val v: Double) : SwarmVal()
    data class Numbers(val v: List<Double>) : SwarmVal()
    data class Words(val v: List<String>) : SwarmVal()
    data class Notes(val v: List<String>) : SwarmVal()
    data class Pairs(val v: List<Pair<String, String>>) : SwarmVal()
    data class Structured(val fields: Map<String, String>) : SwarmVal()

    fun shapeTag(): String = when (this) {
        is Text -> "string"
        is NumberVal -> "number"
        is Numbers -> "numbers"
        is Words -> "words"
        is Notes -> "music"
        is Pairs -> "pairs"
        is Structured -> "object"
    }

    fun signature(): String = when (this) {
        is Text -> "S:$v"
        is NumberVal -> "N:${((v * 1000).toInt() / 1000.0)}"
        is Numbers -> "NS:${v.joinToString(",") { "%.2f".format(it) }}"
        is Words -> "WS:${v.joinToString("|")}"
        is Notes -> "MU:${v.joinToString(" ")}"
        is Pairs -> "PR:${v.joinToString(";") { "${it.first}:${it.second}" }}"
        is Structured -> "OB:${fields.entries.sortedBy { it.key }.joinToString(",") { "${it.key}=${it.value}" }}"
    }

    fun magnitude(): Int = when (this) {
        is Text -> v.length
        is NumberVal -> abs(v).toInt()
        is Numbers -> v.size
        is Words -> v.size
        is Notes -> v.size
        is Pairs -> v.size
        is Structured -> fields.size
    }

    fun summary(maxLen: Int = 58): String = when (this) {
        is Text -> v.take(maxLen)
        is NumberVal -> "%.3f".format(v)
        is Numbers -> v.take(6).joinToString(", ") { "%.2f".format(it) }
        is Words -> v.take(5).joinToString(" · ")
        is Notes -> v.take(6).joinToString(" ")
        is Pairs -> v.take(4).joinToString(", ") { "${it.first}:${it.second}" }
        is Structured -> fields.entries.take(3).joinToString(" · ") { "${it.key}=${it.value}" }
    }
}

data class SwarmPrimitive(
    val name: String,
    val source: String,
    val probes: List<Pair<SwarmVal, SwarmVal?>>,
    val run: (SwarmVal) -> SwarmVal?,
)

object SwarmPrimitiveRegistry {
    private val noteRegex = Regex("^([A-G](#|b)?-?\\d|r|\\|)$")

    fun isMusic(v: SwarmVal): Boolean = when (v) {
        is SwarmVal.Notes -> true
        is SwarmVal.Text -> v.v.trim().split(Regex("\\s+")).let { it.isNotEmpty() && it.all { t -> noteRegex.matches(t) } }
        is SwarmVal.Words -> v.v.isNotEmpty() && v.v.all { noteRegex.matches(it) }
        else -> false
    }

    fun buildBasePrimitives(): LinkedHashMap<String, SwarmPrimitive> {
        val map = LinkedHashMap<String, SwarmPrimitive>()
        fun reg(name: String, source: String, probes: List<Pair<SwarmVal, SwarmVal?>>, fn: (SwarmVal) -> SwarmVal?) {
            map[name] = SwarmPrimitive(name, source, probes, fn)
        }

        reg(
            "Tokenizer",
            "reading.js tokens",
            listOf(
                SwarmVal.Text("Gate 34 line 2") to SwarmVal.Words(listOf("gate", "34", "line", "2")),
                SwarmVal.Text("a = 12;") to SwarmVal.Words(listOf("a", "12")),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Text -> {
                    val toks = Regex("[A-Za-z0-9_]+|[^\\sA-Za-z0-9_]").findAll(input.v).map { it.value.lowercase() }.toList()
                    if (toks.isEmpty()) null else SwarmVal.Words(toks)
                }
                is SwarmVal.Numbers -> SwarmVal.Words(input.v.map { "%.2f".format(it) })
                is SwarmVal.Words -> input
                else -> null
            }
        }

        reg(
            "Lexer",
            "tokens + grammatical kind",
            listOf(
                SwarmVal.Text("a 12") to SwarmVal.Pairs(listOf("a" to "word", "12" to "num")),
                SwarmVal.Words(listOf("gate", "41")) to SwarmVal.Pairs(listOf("gate" to "word", "41" to "num")),
            ),
        ) { input ->
            val toks = when (input) {
                is SwarmVal.Text -> Regex("[A-Za-z0-9_]+|[^\\sA-Za-z0-9_]").findAll(input.v).map { it.value }.toList()
                is SwarmVal.Words -> input.v
                else -> return@reg null
            }
            if (toks.isEmpty()) return@reg null
            SwarmVal.Pairs(
                toks.map { t ->
                    val kind = when {
                        t.all { it.isDigit() } -> "num"
                        t.all { it.isLetter() || it == '_' } -> "word"
                        else -> "sym"
                    }
                    t to kind
                }
            )
        }

        reg(
            "Retrograde",
            "bantu.mjs reversive",
            listOf(
                SwarmVal.Words(listOf("a", "b", "c")) to SwarmVal.Words(listOf("c", "b", "a")),
                SwarmVal.Numbers(listOf(1.0, 2.0, 3.0)) to SwarmVal.Numbers(listOf(3.0, 2.0, 1.0)),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Words -> SwarmVal.Words(input.v.reversed())
                is SwarmVal.Numbers -> SwarmVal.Numbers(input.v.reversed())
                is SwarmVal.Notes -> SwarmVal.Notes(input.v.reversed())
                is SwarmVal.Text -> SwarmVal.Words(input.v.trim().split(Regex("\\s+")).reversed())
                else -> null
            }
        }

        reg(
            "Coarse",
            "bantu.mjs coarse extension",
            listOf(
                SwarmVal.Words(listOf("gate", "19")) to SwarmVal.Words(listOf("word", "num")),
                SwarmVal.Pairs(listOf("a" to "word", "1" to "num")) to SwarmVal.Words(listOf("word", "num")),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Pairs -> SwarmVal.Words(input.v.map { it.second })
                is SwarmVal.Words -> SwarmVal.Words(input.v.map { t ->
                    when {
                        t.all { it.isDigit() } -> "num"
                        t.all { it.isLetter() || it == '_' } -> "word"
                        else -> "sym"
                    }
                })
                else -> null
            }
        }

        reg(
            "Iterator",
            "indexed sequence walk",
            listOf(
                SwarmVal.Words(listOf("x", "y")) to SwarmVal.Pairs(listOf("0" to "x", "1" to "y")),
                SwarmVal.Numbers(listOf(0.5, 0.8)) to SwarmVal.Pairs(listOf("0" to "0.50", "1" to "0.80")),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Words -> SwarmVal.Pairs(input.v.mapIndexed { i, w -> i.toString() to w })
                is SwarmVal.Numbers -> SwarmVal.Pairs(input.v.mapIndexed { i, d -> i.toString() to "%.2f".format(d) })
                is SwarmVal.Pairs -> SwarmVal.Pairs(input.v.mapIndexed { i, p -> i.toString() to "${p.first}=${p.second}" })
                else -> null
            }
        }

        reg(
            "ATO",
            "klein_ato.js bitwise XNOR",
            listOf(
                SwarmVal.Words(listOf("1100", "1010")) to SwarmVal.Text("1001"),
                SwarmVal.Text("swarm pulse") to SwarmVal.Text("101101"),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Words -> {
                    val bits = input.v.filter { it.all { c -> c == '0' || c == '1' } }
                    if (bits.size >= 2) {
                        val a = bits[0]
                        val b = bits[1].padStart(a.length, '0').take(a.length)
                        SwarmVal.Text(a.indices.joinToString("") { idx -> if (a[idx] == b[idx]) "1" else "0" })
                    } else {
                        val mask = input.v.joinToString("") { w -> if ((w.length % 2) == 0) "1" else "0" }
                        SwarmVal.Text(mask.ifEmpty { "1" })
                    }
                }
                is SwarmVal.Text -> {
                    val bits = input.v.split(Regex("\\s+")).filter { it.isNotBlank() }.joinToString("") { w ->
                        if (w.length % 2 == 0) "1" else "0"
                    }
                    SwarmVal.Text(bits.ifEmpty { "1" })
                }
                is SwarmVal.Numbers -> {
                    val bits = input.v.joinToString("") { if (it >= 0.45) "1" else "0" }
                    SwarmVal.Text(bits)
                }
                else -> null
            }
        }

        reg(
            "Comparator",
            "hexternary.mjs cmp (-, 0, +)",
            listOf(
                SwarmVal.Numbers(listOf(0.85, 0.25, 0.50)) to SwarmVal.Numbers(listOf(1.0, -1.0)),
                SwarmVal.Words(listOf("alpha", "be", "stone")) to SwarmVal.Numbers(listOf(-1.0, 1.0)),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Numbers -> {
                    if (input.v.size < 2) SwarmVal.NumberVal(0.0)
                    else SwarmVal.Numbers(input.v.zipWithNext { a, b -> (b - a).compareTo(0).toDouble() })
                }
                is SwarmVal.Words -> {
                    if (input.v.size < 2) SwarmVal.NumberVal(0.0)
                    else SwarmVal.Numbers(input.v.zipWithNext { a, b -> b.length.compareTo(a.length).toDouble() })
                }
                else -> null
            }
        }

        reg(
            "Encoder",
            "hexcodec.mjs Address.pack",
            listOf(
                SwarmVal.Numbers(listOf(0.2, 0.6, 0.9)) to SwarmVal.NumberVal(410291.0),
                SwarmVal.Words(listOf("move", "bond")) to SwarmVal.NumberVal(18422.0),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Numbers -> {
                    val dim = ((input.v.getOrElse(0) { 0.0 } * 4).toInt()).coerceIn(0, 4)
                    val pl = ((input.v.getOrElse(1) { 0.0 } * 12).toInt()).coerceIn(0, 12)
                    val pos = ((input.v.getOrElse(2) { 0.0 } * 1295999).toInt()).coerceIn(0, 1295999)
                    SwarmVal.NumberVal(HexCodecEngine.HexAddress(dim, pl, 1, 0, pos).pack().toDouble())
                }
                is SwarmVal.Words -> {
                    val h = abs(input.v.joinToString("|").hashCode()).toLong()
                    SwarmVal.NumberVal(HexCodecEngine.HexAddress.unpack(h).pack().toDouble())
                }
                else -> null
            }
        }

        reg(
            "Decoder",
            "hexcodec.mjs Address.unpack",
            listOf(
                SwarmVal.NumberVal(410291.0) to null,
                SwarmVal.NumberVal(5.0) to null,
            ),
        ) { input ->
            val n = when (input) {
                is SwarmVal.NumberVal -> input.v.toLong()
                is SwarmVal.Numbers -> input.v.firstOrNull()?.toLong() ?: return@reg null
                else -> return@reg null
            }
            val addr = HexCodecEngine.HexAddress.unpack(n)
            val r = addr.readings()
            SwarmVal.Structured(
                mapOf(
                    "dim" to r.dimension,
                    "planet" to r.planet,
                    "zodiac" to "${r.zodiac} ${r.degree}°",
                    "line" to "${r.line}.${r.color}.${r.tone}.${r.base}",
                )
            )
        }

        reg(
            "Automaton",
            "hextemporal.mjs TemporalGate",
            listOf(
                SwarmVal.Words(listOf("a")) to SwarmVal.Text("RFP"),
                SwarmVal.Words(listOf("a", "b")) to SwarmVal.Text("GFP"),
            ),
        ) { input ->
            val gate = TemporalGate.figureGate()
            val seq = when (input) {
                is SwarmVal.Words -> input.v
                is SwarmVal.Text -> input.v.trim().split(Regex("\\s+"))
                else -> return@reg null
            }
            var out: String? = null
            for (ev in seq) {
                val mapped = when {
                    ev == "a" || ev.length % 2 == 1 -> "a"
                    else -> "b"
                }
                out = gate.fire(mapped)
            }
            out?.let { SwarmVal.Text(it) }
        }

        reg(
            "PitchMap",
            "music note mapper",
            listOf(
                SwarmVal.Numbers(listOf(0.85, 0.12, 0.48, 0.65)) to SwarmVal.Notes(listOf("A4", "C4", "E4", "G4")),
                SwarmVal.Words(listOf("sun", "gate", "swarm")) to SwarmVal.Notes(listOf("D4", "E4", "G4")),
            ),
        ) { input ->
            val scale = listOf("C4", "D4", "E4", "G4", "A4", "C5", "D5")
            when (input) {
                is SwarmVal.Numbers -> SwarmVal.Notes(input.v.take(8).map { v ->
                    scale[(abs(v * (scale.size - 1)).toInt()).coerceIn(0, scale.lastIndex)]
                })
                is SwarmVal.Words -> SwarmVal.Notes(input.v.take(8).map { w ->
                    scale[abs(w.hashCode()) % scale.size]
                })
                else -> null
            }
        }

        reg(
            "HarmonicFold",
            "sensory spectrum norm",
            listOf(
                SwarmVal.Numbers(listOf(0.2, 0.8, 0.4, 0.9)) to SwarmVal.Numbers(listOf(0.22, 0.89, 0.44, 1.0)),
                SwarmVal.Numbers(listOf(0.1, 0.5)) to SwarmVal.Numbers(listOf(0.2, 1.0)),
            ),
        ) { input ->
            when (input) {
                is SwarmVal.Numbers -> {
                    val mx = input.v.maxOfOrNull { abs(it) }?.takeIf { it > 1e-6 } ?: 1.0
                    SwarmVal.Numbers(input.v.map { it / mx })
                }
                else -> null
            }
        }

        return map
    }
}
