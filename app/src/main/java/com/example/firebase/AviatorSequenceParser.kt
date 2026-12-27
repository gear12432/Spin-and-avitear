package com.example.firebase

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.Locale
import java.util.zip.ZipInputStream

/**
 * Result of parsing an Excel (.xlsx), CSV, or plain-text crash multiplier sequence.
 */
data class ParsedAviatorSequence(
    val fileName: String,
    val values: List<Double>,
    val csv: String,
)

/**
 * Zero-dependency parser for Admin Aviator crash multiplier sequences.
 * Supports:
 * - Native `.xlsx` spreadsheets via ZipInputStream + XmlPullParser (sharedStrings + worksheet cells)
 * - `.csv`, `.tsv`, `.txt`, and pasted text containing values like `1:01`, `2:02`, `5.05`, `1.25x`
 * Uses Storage Access Framework Uri streams (zero storage permissions required).
 */
object AviatorSequenceParser {

    private val tokenRegex = Regex("""\d{1,4}[:.]\d{1,3}|\d{1,4}""")

    /**
     * Compact Auto-Small preset sequence based on the user's `1:01, 2:02, 1:01, 2:01, 1:02`
     * pattern (colon normalized to decimal). Admin can upload/save any custom Excel/CSV anytime.
     */
    val DEFAULT_AUTO_SMALL_SEQUENCE: List<Double> = listOf(
        1.01, 2.02, 1.01, 2.01, 1.02, 1.01, 3.02, 2.02, 1.01, 1.02,
        2.01, 1.01, 2.02, 1.02, 1.01, 2.01, 1.01, 1.02, 2.02, 1.01,
        4.01, 2.01, 1.02, 1.01, 2.02, 1.02, 1.01, 2.01, 1.01, 2.02,
        1.02, 1.01, 2.03, 1.01, 2.02, 1.02, 1.01, 2.01, 1.01, 1.02,
        2.02, 1.01, 2.01, 1.02, 1.01, 5.01, 2.02, 1.02, 1.01, 2.01,
        1.01, 2.02, 1.02, 1.01, 2.01, 1.01, 1.02, 2.02, 1.01, 2.01,
        1.02, 3.04, 1.01, 2.02, 1.02, 1.01, 2.01, 1.01, 2.02, 1.02,
        1.01, 2.01, 1.01, 2.04, 1.02, 1.01, 2.02, 1.02, 1.01, 2.01,
        1.01, 1.02, 2.02, 1.01, 2.01, 1.02, 4.03, 1.01, 2.02, 1.02,
        1.01, 2.01, 1.01, 1.02, 2.02, 1.01, 2.03, 1.02, 1.01, 2.01,
        1.01, 2.02, 1.02, 1.01, 2.01, 1.01, 1.02, 2.02, 1.01, 2.01,
        1.02, 1.01, 3.01, 2.02, 1.02, 1.01, 2.01, 1.01, 2.02, 1.02,
        1.01, 2.01, 1.01, 1.02, 2.02, 4.02, 1.01, 2.01, 1.02, 1.01,
        2.02, 1.02, 1.01, 2.01, 1.01, 2.02, 1.02, 1.01, 2.03, 1.01,
        2.01, 1.02, 1.01, 3.03, 2.02, 1.02, 1.01, 2.01, 1.01, 2.02,
    )

    val DEFAULT_AUTO_SMALL_SEQUENCE_CSV: String
        get() = formatCsv(DEFAULT_AUTO_SMALL_SEQUENCE)

    fun formatCsv(values: List<Double>): String =
        values.joinToString(",") { String.format(Locale.US, "%.2f", it) }

    fun parseCsv(csv: String): List<Double> {
        if (csv.isBlank()) return emptyList()
        return csv.split(',', ';', '\n', '\r', '\t', ' ')
            .mapNotNull { parseSingleMultiplier(it) }
            .take(15_000)
    }

    /**
     * Parses a single crash multiplier token such as `1:01`, `2.02`, `5.05x`, `150` (clamped).
     */
    fun parseSingleMultiplier(raw: String): Double? {
        val cleaned = raw
            .trim()
            .removePrefix("(")
            .removeSuffix(")")
            .removeSuffix("x")
            .removeSuffix("X")
            .trim()
            .replace(':', '.')
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (!value.isFinite() || value < 1.00 || value > 1000.0) return null
        return value.coerceIn(1.01, 1000.0)
    }

    fun parseTextSequence(rawText: String, sourceLabel: String = "Pasted sequence"): ParsedAviatorSequence {
        val values = tokenRegex.findAll(rawText)
            .mapNotNull { parseSingleMultiplier(it.value) }
            .take(15_000)
            .toList()
        return ParsedAviatorSequence(
            fileName = sourceLabel,
            values = values,
            csv = formatCsv(values),
        )
    }

    fun parseFromUri(context: Context, uri: Uri): Result<ParsedAviatorSequence> = runCatching {
        val fileName = queryDisplayName(context, uri) ?: "uploaded_sequence"
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Unable to read selected file.")
        require(bytes.isNotEmpty()) { "Selected file is empty." }

        val isZipXlsx = bytes.size >= 4 &&
            bytes[0] == 0x50.toByte() &&
            bytes[1] == 0x4B.toByte() &&
            bytes[2] == 0x03.toByte() &&
            bytes[3] == 0x04.toByte()

        val rawValues = if (isZipXlsx || fileName.endsWith(".xlsx", ignoreCase = true)) {
            parseXlsxBytes(bytes)
        } else {
            val text = bytes.toString(Charsets.UTF_8)
            tokenRegex.findAll(text)
                .mapNotNull { parseSingleMultiplier(it.value) }
                .take(15_000)
                .toList()
        }

        require(rawValues.isNotEmpty()) {
            "No valid crash numbers (1.01–1000.00) found in $fileName. Use .xlsx, .csv, or .txt."
        }
        val capped = rawValues.take(15_000)
        ParsedAviatorSequence(
            fileName = fileName.take(160),
            values = capped,
            csv = formatCsv(capped),
        )
    }

    private fun parseXlsxBytes(bytes: ByteArray): List<Double> {
        var sharedStringsBytes: ByteArray? = null
        var firstSheetBytes: ByteArray? = null
        var firstSheetName = ""

        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val name = entry.name.lowercase(Locale.US)
                when {
                    name == "xl/sharedstrings.xml" -> {
                        sharedStringsBytes = zis.readBytes()
                    }
                    name.startsWith("xl/worksheets/sheet") && name.endsWith(".xml") -> {
                        if (firstSheetBytes == null || name == "xl/worksheets/sheet1.xml" || name < firstSheetName) {
                            firstSheetName = name
                            firstSheetBytes = zis.readBytes()
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sheetBytes = firstSheetBytes ?: error("No worksheet found inside .xlsx file.")
        val sharedStrings = sharedStringsBytes?.let { parseSharedStrings(ByteArrayInputStream(it)) }.orEmpty()
        return parseWorksheetValues(ByteArrayInputStream(sheetBytes), sharedStrings)
    }

    private fun parseSharedStrings(input: InputStream): List<String> {
        val result = mutableListOf<String>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(input, "UTF-8")

        var inSi = false
        var inT = false
        val current = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.substringAfterLast(':')) {
                        "si" -> {
                            inSi = true
                            current.setLength(0)
                        }
                        "t" -> if (inSi) inT = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inSi && inT) current.append(parser.text)
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name.substringAfterLast(':')) {
                        "t" -> inT = false
                        "si" -> {
                            result.add(current.toString())
                            inSi = false
                        }
                    }
                }
            }
            event = parser.next()
        }
        return result
    }

    private fun parseWorksheetValues(input: InputStream, sharedStrings: List<String>): List<Double> {
        val values = mutableListOf<Double>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(input, "UTF-8")

        var currentCellType = ""
        var inValue = false
        var inInlineT = false
        val buffer = StringBuilder()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.substringAfterLast(':')) {
                        "c" -> {
                            currentCellType = parser.getAttributeValue(null, "t").orEmpty()
                        }
                        "v" -> {
                            inValue = true
                            buffer.setLength(0)
                        }
                        "t" -> {
                            inInlineT = true
                            buffer.setLength(0)
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inValue || inInlineT) buffer.append(parser.text)
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name.substringAfterLast(':')) {
                        "v" -> {
                            if (inValue) {
                                val raw = buffer.toString().trim()
                                val resolved = if (currentCellType == "s") {
                                    val idx = raw.toIntOrNull()
                                    if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else ""
                                } else {
                                    raw
                                }
                                parseSingleMultiplier(resolved)?.let { values.add(it) }
                                inValue = false
                            }
                        }
                        "t" -> {
                            if (inInlineT) {
                                val raw = buffer.toString().trim()
                                parseSingleMultiplier(raw)?.let { values.add(it) }
                                inInlineT = false
                            }
                        }
                        "c" -> currentCellType = ""
                    }
                }
            }
            event = parser.next()
        }
        return values
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else null
        }
    }.getOrNull()
}
