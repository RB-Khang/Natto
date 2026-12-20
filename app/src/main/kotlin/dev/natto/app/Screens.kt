package dev.natto.app

import dev.natto.core.Mode

/** "Dorian"; the two parents keep their everyday names beside the mode name. */
fun Mode.label(lang: Lang): String = when (this) {
    Mode.IONIAN -> if (lang == Lang.VI) "trưởng (Ionian)" else "major (Ionian)"
    Mode.AEOLIAN -> if (lang == Lang.VI) "thứ (Aeolian)" else "minor (Aeolian)"
    else -> name.lowercase().replaceFirstChar { it.uppercase() }
}
