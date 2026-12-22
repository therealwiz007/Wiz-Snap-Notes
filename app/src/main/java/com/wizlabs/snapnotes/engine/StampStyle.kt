package com.wizlabs.snapnotes.engine

enum class StampTemplate { FULL, DATE, MINIMAL }
enum class StampPosition { TOP, BOTTOM }

/**
 * How the stamp looks on a photo. Pure data, no Android types.
 * [FULL] = header band with date and place (the 2.0.0 look), [DATE] = the same band without any place line,
 * [MINIMAL] = one small chip with the header and date. [position] is where that block sits; the notes band goes to the other edge.
 * [label] replaces the "WIZ SNAP NOTES" word on the band (or is appended on the chip); empty keeps the default.
 */
data class StampStyle(
    val template: StampTemplate = StampTemplate.FULL,
    val position: StampPosition = StampPosition.TOP,
    val label: String = ""
) {
    /** Only the full stamp prints a place line. */
    val showsLocation: Boolean get() = template == StampTemplate.FULL

    /** Notes band sits on the edge opposite to the header block. */
    val notesAtTop: Boolean get() = position == StampPosition.BOTTOM

    fun encode(): String = "${template.name}|${position.name}|${clean(label)}"

    companion object {
        const val MAX_LABEL = 24
        val DEFAULT = StampStyle()

        fun clean(s: String): String = s.replace(Regex("[\\r\\n\\t|]+"), " ").trim().take(MAX_LABEL).trim()

        fun decode(s: String?): StampStyle {
            if (s.isNullOrBlank()) return DEFAULT
            val p = s.split("|", limit = 3)
            val t = StampTemplate.entries.firstOrNull { it.name == p.getOrNull(0) } ?: StampTemplate.FULL
            val pos = StampPosition.entries.firstOrNull { it.name == p.getOrNull(1) } ?: StampPosition.TOP
            return StampStyle(t, pos, clean(p.getOrNull(2) ?: ""))
        }
    }
}
