package com.sony.walkman.xperia.wm3.core.data.normalizer

import android.icu.text.Transliterator
import java.util.Locale

object TextNormalizer {
    private val whitespace = Regex("[\\u0000 \\u00a0\\u2060\\u3000]+")
    private val headingSpaces = Regex("^[ ]+")
    private val transliterator: Transliterator by lazy {
        Transliterator.getInstance("Latin-ASCII; Hiragana-Katakana; NFD; [:Nonspacing Mark:] Remove; NFKC; Upper;")
    }

    fun deleteRepeatedSpaces(input: String): String =
        whitespace.replace(input, " ")

    fun trimWhitespace(input: String): String =
        input.trim { it == ' ' || it == '\u0000' || it == '\u00a0' || it == '\u2060' || it == '\u3000' }

    fun convertLowerCase(input: String): String =
        transliterator.transliterate(input).lowercase(Locale.ROOT)

    fun normalize(input: String?, forWm: Boolean = false): String {
        if (input.isNullOrEmpty()) return ""
        var s = deleteRepeatedSpaces(input)
        s = trimWhitespace(s)
        s = transliterator.transliterate(s)
        s = headingSpaces.replace(s, "")
        s = trimWhitespace(s)
        if (forWm) {
            s = transliterator.transliterate(s)
            s = trimWhitespace(s)
        }
        return s
    }

    fun normalizeKey(input: String?): String = normalize(input)?.lowercase(Locale.ROOT) ?: ""

    fun indexOf(input: String?): String {
        val n = normalize(input)
        return if (n.isEmpty()) "#" else n.substring(0, 1).uppercase(Locale.ROOT)
    }
}
