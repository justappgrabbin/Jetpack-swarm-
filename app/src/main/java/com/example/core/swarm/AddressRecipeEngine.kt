package com.example.core.swarm

import com.example.core.ontology.OntologicalAddress
import com.example.core.ontology.OntologicalPillar
import com.example.core.ontology.PlanetaryBody
import com.example.core.semantic.DocumentIngestor
import kotlinx.serialization.Serializable
import java.security.MessageDigest
import kotlin.math.abs

@Serializable
data class AddressRecipe(
    val id: String,
    val title: String,
    val sourceKind: String,
    val sha256: String,
    val originalBytes: Int,
    val packedAddressLong: Long,
    val packedAddressHex: String,
    val canonicalAddress: String,
    val compactCode: String,
    val phoneticSignature: String,
    val walshFill: Double,
    val walshTermsEncoded: String, // "h:lv,h:lv,..."
    val primitiveChain: List<String>,
    val componentSpecs: List<String>,
    val connectionSpecs: List<String>,
    val directiveSeed: String,
    val createdAtMs: Long,
) {
    fun estimatedCompactBytes(): Int {
        return title.length + sourceKind.length + 64 + canonicalAddress.length +
            walshTermsEncoded.length + primitiveChain.sumOf { it.length } +
            componentSpecs.sumOf { it.length } + connectionSpecs.sumOf { it.length } + 96
    }
}

data class MaterializedBuild(
    val recipe: AddressRecipe,
    val unpackedAddress: HexCodecEngine.HexAddress,
    val readings: HexCodecEngine.HexReadings,
    val reconstructedBlock: Array<DoubleArray>,
    val componentSummary: String,
    val connectionGraphSummary: String,
    val synthesizedCodePreview: String,
)

/**
 * Zero-backend Ontological File Ingestion & Address Recipe Vault.
 *
 * Workflow for constrained-space / old-host environments:
 * 1. Ingest any local file or text snippet -> derive SHA-256 + 36-bit HexAddress + 13-tier OntologicalAddress.
 * 2. Compress structure into a tiny AddressRecipe (Walsh spectral terms + components + connections + primitive chain).
 * 3. Delete/purge the heavy raw payload ("dormant mode") to reclaim space while remembering the AddressRecipe locally.
 * 4. On demand, invoke the Swarm to materialize components & connections back from the remembered AddressRecipe.
 */
object AddressRecipeEngine {

    private val BASE_CHAIN_OPTIONS = listOf(
        listOf("Tokenizer", "WordCount", "VowelFilter"),
        listOf("Sort", "Delta", "Histogram"),
        listOf("Parity", "Threshold", "Histogram"),
        listOf("Syllables", "WordCount", "Scale"),
        listOf("Tokenizer", "Upper", "Letters"),
    )

    fun ingestAndAddress(
        title: String,
        sourceKind: String,
        rawText: String,
        rawBytes: ByteArray,
        keywords: List<String>,
        entities: List<String>,
        createdAtMs: Long = System.currentTimeMillis(),
    ): AddressRecipe {
        val cleanTitle = title.ifBlank { "Untitled Artifact" }
        val effectiveBytes = if (rawBytes.isNotEmpty()) rawBytes else rawText.toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(effectiveBytes)
        val sha256Hex = digest.joinToString("") { "%02x".format(it) }

        // Map first 8 bytes of SHA-256 into deterministic 36-bit 5-radix HexAddress
        var rawUnsigned = 0L
        for (i in 0 until 8) {
            rawUnsigned = (rawUnsigned shl 8) or (digest[i].toLong() and 0xFFL)
        }
        val positive = rawUnsigned and Long.MAX_VALUE
        val hexAddr = HexCodecEngine.HexAddress.unpack(positive)
        val packed = hexAddr.pack()
        val packedHex = "0x" + packed.toString(16).uppercase().padStart(9, '0')
        val readings = hexAddr.readings()

        val lonDeg = (hexAddr.position.toDouble() / HexCodecEngine.ARCSEC_PER_CIRCLE) * 360.0
        val ontoAddr = OntologicalAddress.fromLongitude(
            longitudeDeg = lonDeg,
            planetary = PlanetaryBody.entries[hexAddr.planet % PlanetaryBody.entries.size],
            dimension = OntologicalPillar.entries[hexAddr.dimension % OntologicalPillar.entries.size],
            entityId = "rcp_${sha256Hex.take(10)}",
            whenLabel = "Sec-${readings.timeSecond}",
            whatLabel = cleanTitle.take(24),
            whereLabel = "${readings.zodiac} H${readings.house}",
            whyLabel = "Recipe-$sourceKind",
            whoLabel = sourceKind,
            ascendantDeg = ((hexAddr.house - 1) * 30).toDouble(),
        )

        // Build 8x8 spatial-byte fingerprint block -> encode with Walsh-Hadamard at Tone tier
        val block = Array(8) { y ->
            DoubleArray(8) { x ->
                val idx = y * 8 + x
                val b = if (effectiveBytes.isNotEmpty()) {
                    effectiveBytes[(idx * 17 + (effectiveBytes.size / 64).coerceAtLeast(1) * idx) % effectiveBytes.size].toInt() and 0xFF
                } else 0
                b.toDouble()
            }
        }
        val encoded = HexCodecEngine.encodeBlock(block, HexCodecEngine.CodecTier.TONE, keep = 5)
        val termsStr = encoded.terms.joinToString(",") { "${it.first}:${it.second}" }

        // Extract deterministic component & connection specs from keywords/entities/structure
        val extractedKws = keywords.ifEmpty { DocumentIngestor.extractKeywords(rawText) }
        val extractedEnts = entities.ifEmpty { DocumentIngestor.extractProperNouns(rawText) }
        val components = buildList {
            extractedEnts.take(3).forEach { add("Entity:$it") }
            extractedKws.take(4).forEach { add("Module:${it.replaceFirstChar { c -> c.uppercase() }}") }
            if (isEmpty()) {
                add("Module:${cleanTitle.take(14).replace(" ", "")}")
                add("Channel:${readings.dimension}")
            }
        }.distinct().take(6)

        val chain = BASE_CHAIN_OPTIONS[abs(digest[8].toInt()) % BASE_CHAIN_OPTIONS.size]
        val connections = buildList {
            for (i in 0 until components.size - 1) {
                add("${components[i]} -> ${components[i + 1]}")
            }
            if (components.size >= 2) {
                add("${components.last()} ~> Swarm(${chain.joinToString(">")})")
            } else if (components.size == 1) {
                add("${components[0]} ~> Swarm(${chain.joinToString(">")})")
            }
        }

        val directiveSeed = buildString {
            append(cleanTitle.take(32))
            if (extractedKws.isNotEmpty()) {
                append(": ")
                append(extractedKws.take(5).joinToString(" "))
            }
        }.take(120)

        return AddressRecipe(
            id = "rcp_${sha256Hex.take(12)}",
            title = cleanTitle,
            sourceKind = sourceKind,
            sha256 = sha256Hex,
            originalBytes = effectiveBytes.size,
            packedAddressLong = packed,
            packedAddressHex = packedHex,
            canonicalAddress = ontoAddr.canonical,
            compactCode = ontoAddr.compactCode,
            phoneticSignature = ontoAddr.phoneticSignature(),
            walshFill = encoded.fill,
            walshTermsEncoded = termsStr,
            primitiveChain = chain,
            componentSpecs = components,
            connectionSpecs = connections,
            directiveSeed = directiveSeed,
            createdAtMs = createdAtMs,
        )
    }

    fun decodeTerms(encodedTerms: String): List<Pair<Int, Int>> {
        if (encodedTerms.isBlank()) return emptyList()
        return encodedTerms.split(",").mapNotNull { part ->
            val pieces = part.split(":")
            if (pieces.size == 2) {
                val h = pieces[0].toIntOrNull()
                val lv = pieces[1].toIntOrNull()
                if (h != null && lv != null) h to lv else null
            } else null
        }
    }

    fun materializeFromRecipe(recipe: AddressRecipe): MaterializedBuild {
        val unpacked = HexCodecEngine.HexAddress.unpack(recipe.packedAddressLong)
        val readings = unpacked.readings()
        val encState = HexCodecEngine.EncodedBlockState(
            fill = recipe.walshFill,
            terms = decodeTerms(recipe.walshTermsEncoded),
        )
        val block = HexCodecEngine.decodeBlock(encState, HexCodecEngine.CodecTier.TONE)

        val compSummary = recipe.componentSpecs.joinToString(" · ")
        val connSummary = recipe.connectionSpecs.joinToString(" | ")
        val codePreview = buildString {
            appendLine("// Swarmed On-Demand Build from ${recipe.packedAddressHex}")
            appendLine("// Address: ${recipe.compactCode} (${recipe.canonicalAddress})")
            appendLine("// Integrity SHA-256: ${recipe.sha256.take(16)}… | Compressed ${recipe.originalBytes}B -> ${recipe.estimatedCompactBytes()}B")
            appendLine("val swarmChain = listOf(${recipe.primitiveChain.joinToString { "\"$it\"" }})")
            appendLine("val components = listOf(${recipe.componentSpecs.joinToString { "\"$it\"" }})")
            appendLine("val connections = listOf(${recipe.connectionSpecs.joinToString { "\"$it\"" }})")
        }.trimEnd()

        return MaterializedBuild(
            recipe = recipe,
            unpackedAddress = unpacked,
            readings = readings,
            reconstructedBlock = block,
            componentSummary = compSummary,
            connectionGraphSummary = connSummary,
            synthesizedCodePreview = codePreview,
        )
    }
}
