package com.example.core.swarm

import kotlin.math.max
import kotlin.math.min

/**
 * Balanced ternary (-1, 0, +1) arithmetic and Kleene logic from hexternary.mjs.
 */
object HexTernary {
    fun neg(a: Int): Int = -a.coerceIn(-1, 1)
    fun and(a: Int, b: Int): Int = min(a.coerceIn(-1, 1), b.coerceIn(-1, 1))
    fun or(a: Int, b: Int): Int = max(a.coerceIn(-1, 1), b.coerceIn(-1, 1))
    fun cmp(a: Int, b: Int): Int = (a - b).compareTo(0)
    fun imp(a: Int, b: Int): Int = max(-a.coerceIn(-1, 1), b.coerceIn(-1, 1))
    fun mul(a: Int, b: Int): Int = a.coerceIn(-1, 1) * b.coerceIn(-1, 1)

    data class HalfAddResult(val sum: Int, val carry: Int)

    fun halfAdd(a: Int, b: Int): HalfAddResult {
        val s = a + b
        return when {
            s > 1 -> HalfAddResult(s - 3, 1)
            s < -1 -> HalfAddResult(s + 3, -1)
            else -> HalfAddResult(s, 0)
        }
    }

    fun toTrits(value: Int, width: Int = 4): List<Int> {
        var n = value
        val out = mutableListOf<Int>()
        for (i in 0 until width) {
            var r = ((n % 3) + 3) % 3
            if (r == 2) r = -1
            out += r
            n = (n - r) / 3
        }
        return out
    }

    fun fromTrits(trits: List<Int>): Int {
        var sum = 0
        var pow = 1
        for (t in trits) {
            sum += t * pow
            pow *= 3
        }
        return sum
    }

    fun addTrits(a: List<Int>, b: List<Int>): List<Int> {
        val out = mutableListOf<Int>()
        var carry = 0
        val len = max(a.size, b.size)
        for (i in 0 until len) {
            val h1 = halfAdd(a.getOrElse(i) { 0 }, b.getOrElse(i) { 0 })
            val h2 = halfAdd(h1.sum, carry)
            out += h2.sum
            carry = h1.carry + h2.carry
        }
        if (carry != 0) out += carry
        return out
    }

    fun formatTrits(trits: List<Int>): String =
        trits.reversed().joinToString("") { if (it > 0) "+" else if (it < 0) "−" else "0" }
}

/**
 * Order-as-state TemporalGate from hextemporal.mjs:
 * Firing an event consumes its recognition site and may excise another site.
 * (e.g. a -> RFP, a then b -> GFP, b then a -> null because b excised attA).
 */
data class TemporalRule(
    val needs: String,
    val removes: List<String>,
    val outputIfAlone: String?,
    val then: Map<String, String?> = emptyMap(),
)

class TemporalGate(
    private val rules: Map<String, TemporalRule>,
    private val initialSites: Set<String>,
) {
    val sites: MutableSet<String> = initialSites.toMutableSet()
    val history: MutableList<String> = mutableListOf()
    var output: String? = null
        private set

    val stateLabel: String
        get() = "S" + (history.filter { !it.contains("(") }.joinToString("").ifEmpty { "o" })

    fun fire(event: String): String? {
        val rule = rules[event]
        if (rule == null || rule.needs !in sites) {
            history += "$event(no site)"
            return output
        }
        history += event
        val prev = history.filter { !it.contains("(") }.dropLast(1)
        val before = prev.lastOrNull()
        output = if (before != null && rules[before]?.then?.containsKey(event) == true) {
            rules[before]?.then?.get(event)
        } else if (prev.isNotEmpty()) {
            output
        } else {
            rule.outputIfAlone
        }
        sites.removeAll(rule.removes.toSet())
        return output
    }

    fun reset() {
        sites.clear()
        sites.addAll(initialSites)
        history.clear()
        output = null
    }

    companion object {
        fun figureGate(): TemporalGate = TemporalGate(
            rules = mapOf(
                "a" to TemporalRule(
                    needs = "attA",
                    removes = listOf("attA"),
                    outputIfAlone = "RFP",
                    then = mapOf("b" to "GFP"),
                ),
                "b" to TemporalRule(
                    needs = "attB",
                    removes = listOf("attB", "attA"),
                    outputIfAlone = null,
                ),
            ),
            initialSites = setOf("attA", "attB"),
        )
    }
}
