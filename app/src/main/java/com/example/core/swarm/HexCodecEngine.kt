package com.example.core.swarm

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

object HexCodecEngine {

    val DIMENSIONS = listOf("Movement", "Evolution", "Being", "Design", "Space")
    val PLANETS = listOf(
        "Sun", "Earth", "Moon", "North Node", "South Node", "Mercury", "Venus",
        "Mars", "Jupiter", "Saturn", "Uranus", "Neptune", "Pluto"
    )
    val ZODIAC = listOf(
        "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
        "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    )
    const val ARCSEC_PER_CIRCLE = 360 * 3600 // 1,296,000
    val RADIX = listOf(
        "dimension" to 5L,
        "planet" to 13L,
        "house" to 12L,
        "second" to 60L,
        "position" to ARCSEC_PER_CIRCLE.toLong(),
    )
    val TOTAL_STATES: Long = RADIX.fold(1L) { acc, (_, r) -> acc * r } // 60,652,800,000

    data class HexReadings(
        val dimension: String,
        val planet: String,
        val zodiac: String,
        val degree: Int,
        val minute: Int,
        val arcSecond: Int,
        val timeSecond: Int,
        val wheelSlot: Int,
        val line: Int,
        val color: Int,
        val tone: Int,
        val base: Int,
        val house: Int,
    )

    data class HexAddress(
        val dimension: Int, // 0..4
        val planet: Int,    // 0..12
        val house: Int,     // 1..12
        val second: Int,    // 0..59
        val position: Int,  // 0..1,295,999
    ) {
        fun pack(): Long {
            val values = listOf(
                dimension.toLong() to 5L,
                planet.toLong() to 13L,
                (house - 1).toLong() to 12L,
                second.toLong() to 60L,
                position.toLong() to ARCSEC_PER_CIRCLE.toLong(),
            )
            var n = 0L
            for ((v, r) in values) {
                val clamped = v.coerceIn(0L, r - 1)
                n = n * r + clamped
            }
            return n
        }

        fun step(k: Long = 1L): HexAddress {
            val next = ((pack() + k) % TOTAL_STATES + TOTAL_STATES) % TOTAL_STATES
            return unpack(next)
        }

        fun readings(wheelOffsetArcsec: Int = 0): HexReadings {
            val p = position.coerceIn(0, ARCSEC_PER_CIRCLE - 1)
            val zod = (p / 108000).coerceIn(0, 11)
            val inSign = p % 108000
            val deg = inSign / 3600
            val rem = inSign % 3600
            val q = ((p - wheelOffsetArcsec) % ARCSEC_PER_CIRCLE + ARCSEC_PER_CIRCLE) % ARCSEC_PER_CIRCLE
            val unit = (q * 4) / 75
            val slot = unit / 1080
            var r = unit % 1080
            val line = r / 180
            r %= 180
            val color = r / 30
            r %= 30
            val tone = r / 5
            val base = r % 5
            return HexReadings(
                dimension = DIMENSIONS[dimension.coerceIn(0, 4)],
                planet = PLANETS[planet.coerceIn(0, 12)],
                zodiac = ZODIAC[zod],
                degree = deg,
                minute = rem / 60,
                arcSecond = rem % 60,
                timeSecond = second.coerceIn(0, 59),
                wheelSlot = slot + 1,
                line = line + 1,
                color = color + 1,
                tone = tone + 1,
                base = base + 1,
                house = house.coerceIn(1, 12),
            )
        }

        fun asHexagrams(): List<Int> {
            val n = pack()
            return (5 downTo 0).map { i -> ((n ushr (6 * i)) and 63L).toInt() }
        }

        fun asParams(): List<Int> {
            val n = pack()
            return (8 downTo 0).map { i -> ((n ushr (4 * i)) and 15L).toInt() }
        }

        companion object {
            fun unpack(raw: Long): HexAddress {
                var n = ((raw % TOTAL_STATES) + TOTAL_STATES) % TOTAL_STATES
                val pos = (n % ARCSEC_PER_CIRCLE).toInt(); n /= ARCSEC_PER_CIRCLE
                val sec = (n % 60L).toInt(); n /= 60L
                val hs = (n % 12L).toInt() + 1; n /= 12L
                val pl = (n % 13L).toInt(); n /= 13L
                val dim = (n % 5L).toInt()
                return HexAddress(dim, pl, hs, sec, pos)
            }
        }
    }

    enum class CodecTier(val label: String, val levels: Int) {
        LINE("Line (6)", 6),
        COLOR("Color (36)", 36),
        TONE("Tone (216)", 216),
        BASE("Base (1080)", 1080),
    }

    data class EncodedBlockState(
        val fill: Double,
        val terms: List<Pair<Int, Int>>, // (hexagram 1..63, quantizedLevel)
    )

    data class BlockDelta(
        val hexMasks: List<Int>,
        val fillDelta: Double,
        val levelDeltas: List<Int>,
    )

    private const val MAX_AMP = 255.0 * 64.0

    private fun popcount(x: Int): Int = Integer.bitCount(x)

    private fun walsh(i: Int, x: Int): Int = if (popcount(i and x) % 2 != 0) -1 else 1

    fun hexagramPattern(h: Int): Array<IntArray> {
        val lower = h and 7
        val upper = (h shr 3) and 7
        return Array(8) { y ->
            IntArray(8) { x -> walsh(upper, y) * walsh(lower, x) }
        }
    }

    val PATTERNS: List<Array<IntArray>> = List(64) { h -> hexagramPattern(h) }

    private fun fwht8(input: DoubleArray): DoubleArray {
        val v = input.copyOf()
        var h = 1
        while (h < 8) {
            var i = 0
            while (i < 8) {
                for (j in i until i + h) {
                    val a = v[j]
                    val b = v[j + h]
                    v[j] = a + b
                    v[j + h] = a - b
                }
                i += h * 2
            }
            h *= 2
        }
        return v
    }

    fun blockTransform(block: Array<DoubleArray>): DoubleArray {
        val rows = Array(8) { y -> fwht8(block[y]) }
        val cols = Array(8) { u ->
            val col = DoubleArray(8) { y -> rows[y][u] }
            fwht8(col)
        }
        return DoubleArray(64) { h -> cols[h and 7][(h shr 3) and 7] }
    }

    fun blockInverse(coeffs: DoubleArray): Array<DoubleArray> {
        val out = Array(8) { DoubleArray(8) }
        for (h in 0 until 64) {
            val c = coeffs[h]
            if (c == 0.0) continue
            val p = PATTERNS[h]
            for (y in 0 until 8) {
                for (x in 0 until 8) {
                    out[y][x] += c * p[y][x]
                }
            }
        }
        for (y in 0 until 8) {
            for (x in 0 until 8) {
                out[y][x] = (out[y][x] / 64.0).coerceIn(0.0, 255.0)
            }
        }
        return out
    }

    private fun pyRound(x: Double): Int {
        val f = floor(x)
        val d = x - f
        val r = when {
            d > 0.5 -> f + 1.0
            d < 0.5 -> f
            else -> if (f.toInt() % 2 == 0) f else f + 1.0
        }
        return r.toInt()
    }

    fun encodeBlock(
        block: Array<DoubleArray>,
        tier: CodecTier = CodecTier.TONE,
        keep: Int = 4,
    ): EncodedBlockState {
        val levels = tier.levels
        val c = blockTransform(block)
        val ranked = (1..63).sortedWith(
            compareByDescending<Int> { abs(c[it]) }.thenBy { it }
        ).take(keep)
        val terms = mutableListOf<Pair<Int, Int>>()
        for (h in ranked) {
            val lv = pyRound(c[h] / MAX_AMP * levels)
            if (lv != 0) {
                terms.add(h to lv.coerceIn(-levels, levels))
            }
        }
        return EncodedBlockState(fill = c[0], terms = terms)
    }

    fun decodeBlock(state: EncodedBlockState, tier: CodecTier = CodecTier.TONE): Array<DoubleArray> {
        val levels = tier.levels.toDouble()
        val coeffs = DoubleArray(64)
        coeffs[0] = state.fill
        for ((h, lv) in state.terms) {
            if (lv != 0 && h in 1..63) {
                coeffs[h] = (lv / levels) * MAX_AMP
            }
        }
        return blockInverse(coeffs)
    }

    fun deltaBetween(a: EncodedBlockState, b: EncodedBlockState, k: Int): BlockDelta {
        val ta = a.terms + List((k - a.terms.size).coerceAtLeast(0)) { 0 to 0 }
        val tb = b.terms + List((k - b.terms.size).coerceAtLeast(0)) { 0 to 0 }
        return BlockDelta(
            hexMasks = List(k) { i -> ta[i].first xor tb[i].first },
            fillDelta = b.fill - a.fill,
            levelDeltas = List(k) { i -> tb[i].second - ta[i].second },
        )
    }

    fun applyDelta(
        s: EncodedBlockState,
        d: BlockDelta,
        k: Int,
        reverse: Boolean = false,
    ): EncodedBlockState {
        val sign = if (reverse) -1 else 1
        val t = s.terms + List((k - s.terms.size).coerceAtLeast(0)) { 0 to 0 }
        return EncodedBlockState(
            fill = s.fill + sign * d.fillDelta,
            terms = List(k) { i ->
                (t[i].first xor d.hexMasks[i]) to (t[i].second + sign * d.levelDeltas[i])
            },
        )
    }

    fun psnr(a: Array<DoubleArray>, b: Array<DoubleArray>): Double {
        var se = 0.0
        var count = 0
        for (y in a.indices) {
            for (x in a[y].indices) {
                val diff = a[y][x] - b[y][x]
                se += diff * diff
                count++
            }
        }
        if (se == 0.0 || count == 0) return Double.POSITIVE_INFINITY
        return 10.0 * log10((255.0.pow(2)) / (se / count))
    }

    fun presetBlock(name: String): Array<DoubleArray> {
        return Array(8) { y ->
            DoubleArray(8) { x ->
                when (name) {
                    "Ramp" -> (x * 34.0).coerceIn(0.0, 255.0)
                    "Bars" -> if (y < 4) 240.0 else 20.0
                    "Checker" -> if ((x + y) % 2 == 0) 235.0 else 25.0
                    "Diagonal" -> if (abs(x - y) <= 1) 250.0 else 30.0
                    else -> ((sin(x * 0.8) * cos(y * 0.8) * 0.5 + 0.5) * 240.0).coerceIn(0.0, 255.0)
                }
            }
        }
    }
}
