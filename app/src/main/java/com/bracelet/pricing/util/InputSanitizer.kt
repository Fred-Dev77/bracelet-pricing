package com.bracelet.pricing.util

/**
 * Postel's Law utilities ("be liberal in what you accept, conservative in what you output"):
 * gracefully strips pasted currency symbols, units, whitespace, and locale commas, and supports
 * forgiving multi-token search matching across heterogeneous item attributes.
 */
object InputSanitizer {

    /**
     * Accepts messy decimal inputs such as `"R 45,50"`, `"25 cm"`, `"8.5mm"`, or `"1,250.00"`
     * and returns a clean decimal string ready for parsing and display.
     */
    fun sanitizeDecimal(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""

        // If the string contains both ',' and '.', treat ',' as thousands separator; otherwise ',' is decimal point
        val normalized = if (trimmed.contains(',') && trimmed.contains('.')) {
            trimmed.replace(",", "")
        } else {
            trimmed.replace(',', '.')
        }

        var dotSeen = false
        return buildString {
            for (ch in normalized) {
                when {
                    ch.isDigit() -> append(ch)
                    ch == '.' && !dotSeen -> {
                        dotSeen = true
                        append(ch)
                    }
                }
            }
        }
    }

    /**
     * Accepts integer inputs with stray spaces, units, or formatting (e.g. `"48 pcs"`, `"12 beads"`)
     * and extracts digits cleanly.
     */
    fun sanitizeInteger(raw: String): String {
        return raw.filter { it.isDigit() }
    }

    /**
     * Forgiving multi-token search: splits [query] on whitespace/punctuation and verifies that
     * every token appears (case-insensitively) across the concatenated searchable [fields].
     */
    fun matchesForgivingQuery(query: String, vararg fields: String): Boolean {
        val tokens = query.trim()
            .split(Regex("[\\s,;/•-]+"))
            .filter { it.isNotBlank() }
        if (tokens.isEmpty()) return true

        val haystack = fields.filter { it.isNotBlank() }.joinToString(" ").lowercase()
        return tokens.all { token -> haystack.contains(token.lowercase()) }
    }
}
