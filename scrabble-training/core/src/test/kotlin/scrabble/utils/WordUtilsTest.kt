package scrabble.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordUtilsTest {
    @Test
    fun `word exact anagram when same letters and counts as draw`() {
        assertTrue(WordUtils.isExactAnagramOfDraw(listOf("A", "B", "C"), "CAB"))
    }

    @Test
    fun `word not exact anagram when shorter than draw`() {
        assertFalse(WordUtils.isExactAnagramOfDraw(listOf("A", "B", "C"), "AB"))
    }

    @Test
    fun `word not exact anagram when longer than draw`() {
        assertFalse(WordUtils.isExactAnagramOfDraw(listOf("A", "B", "C"), "CABD"))
    }

    @Test
    fun `word not exact anagram when letter counts differ`() {
        assertFalse(WordUtils.isExactAnagramOfDraw(listOf("A", "B", "B"), "AAB"))
    }

    @Test
    fun `exact anagram comparison is case insensitive`() {
        assertTrue(WordUtils.isExactAnagramOfDraw(listOf("a", "b", "c"), "CAB"))
    }

    @Test
    fun `word not exact anagram when letter missing from draw`() {
        assertFalse(WordUtils.isExactAnagramOfDraw(listOf("A", "B", "C"), "BAD"))
    }
}
