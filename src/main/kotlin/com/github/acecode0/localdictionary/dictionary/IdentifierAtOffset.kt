package com.github.acecode0.localdictionary.dictionary

object IdentifierAtOffset {
    private val identifier = Regex("[A-Za-z0-9_]+")

    fun extract(text: CharSequence, offset: Int): String? {
        if (offset < 0 || offset > text.length) return null
        var position = offset
        if (position == text.length || position > 0 && !text[position].isIdentifierCharacter()) position--
        if (position !in text.indices || !text[position].isIdentifierCharacter()) return null

        var start = position
        var end = position + 1
        while (start > 0 && text[start - 1].isIdentifierCharacter()) start--
        while (end < text.length && text[end].isIdentifierCharacter()) end++
        return text.subSequence(start, end).toString()
    }

    fun isIdentifier(text: String) = identifier.matches(text)

    private fun Char.isIdentifierCharacter() =
        this in 'A'..'Z' || this in 'a'..'z' || this in '0'..'9' || this == '_'
}
