package scrabble.utils

object WordUtils {
    /** True iff [word] uses exactly the tiles of [draw] — same letters, same counts. */
    fun isExactAnagramOfDraw(
        draw: List<String>,
        word: String,
    ): Boolean {
        val drawLetterCounts = draw.groupingBy { it.uppercase() }.eachCount()
        val wordLetterCounts = word.uppercase().groupingBy { it.toString() }.eachCount()
        return drawLetterCounts == wordLetterCounts
    }
}
