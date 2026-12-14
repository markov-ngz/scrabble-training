package scrabble.data.repository

import java.text.Normalizer

/** Folds raw user input onto the plain dictionary alphabet: trims, strips accents and ligatures, uppercases. */
object WordNormalizer {
    private val combiningMarksRegex = Regex("\\p{Mn}+")
    private val ligatureLetters =
        mapOf(
            'Œ' to "OE",
            'Æ' to "AE",
        )

    /** " jetée " → "JETEE", "çu " → "CU". */
    fun normalizeWord(word: String): String =
        foldLigatures(
            Normalizer
                .normalize(word.trim(), Normalizer.Form.NFD)
                .replace(combiningMarksRegex, "")
                .uppercase(),
        )

    /** Splits each folded tile into single letters: ["é", " j", "œ", ""] → ["E", "J", "O", "E"]. */
    fun normalizeLetters(draw: List<String>): List<String> = draw.flatMap { tile -> normalizeWord(tile).map { it.toString() } }

    private fun foldLigatures(word: String): String =
        word.flatMap { letter -> ligatureLetters[letter]?.toList() ?: listOf(letter) }.joinToString("")
}
