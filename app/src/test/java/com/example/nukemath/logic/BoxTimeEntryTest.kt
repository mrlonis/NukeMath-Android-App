package com.example.nukemath.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** The timer-style keypad entry for the box time. */
class BoxTimeEntryTest {
    private fun typed(vararg digits: Int): BoxTimeEntry =
        digits.fold(BoxTimeEntry()) { entry, digit -> entry.type(digit) }

    private fun assertShows(entry: BoxTimeEntry, minutes: String, seconds: String, totalSeconds: Int) {
        assertEquals("minutes", minutes, entry.minutesText)
        assertEquals("seconds", seconds, entry.secondsText)
        assertEquals("total seconds", totalSeconds, entry.totalSeconds)
    }

    // Typing

    @Test
    fun digitsFillFromTheRight() {
        assertShows(typed(1), minutes = "0", seconds = "01", totalSeconds = 1)
        assertShows(typed(1, 3), minutes = "0", seconds = "13", totalSeconds = 13)
        assertShows(typed(1, 3, 0), minutes = "1", seconds = "30", totalSeconds = 90)
        assertShows(typed(1, 3, 0, 5), minutes = "13", seconds = "05", totalSeconds = 785)
    }

    @Test
    fun emptyEntryShowsZero() {
        assertShows(BoxTimeEntry(), minutes = "0", seconds = "00", totalSeconds = 0)
        assertEquals(0, BoxTimeEntry().typedDigitCount)
    }

    @Test
    fun typedDigitCountTracksPlacesTyped() {
        assertEquals(1, typed(7).typedDigitCount)
        assertEquals(3, typed(1, 3, 0).typedDigitCount)
        assertEquals(4, typed(1, 3, 0, 5).typedDigitCount)
    }

    @Test
    fun leadingZeroIsIgnored() {
        assertEquals(BoxTimeEntry(), typed(0))
        assertEquals(BoxTimeEntry("5"), typed(0, 0, 5))
        assertFalse(BoxTimeEntry().canType(0))
    }

    @Test
    fun zeroAfterAnotherDigitCounts() {
        assertEquals(BoxTimeEntry("10"), typed(1, 0))
        assertShows(typed(1, 0, 0), minutes = "1", seconds = "00", totalSeconds = 60)
    }

    @Test
    fun fifthDigitIsIgnored() {
        val full = typed(1, 2, 3, 4)
        for (digit in 0..9) {
            assertSame("digit $digit", full, full.type(digit))
            assertFalse("digit $digit", full.canType(digit))
        }
    }

    // Seconds of 60 or more

    @Test
    fun secondsOver59CountAsExtraMinutes() {
        // Typing 9:05 passes through 0m 90s, so it has to be allowed. It counts as 1:30.
        assertShows(typed(9, 0), minutes = "0", seconds = "90", totalSeconds = 90)
        assertShows(typed(9, 0, 5), minutes = "9", seconds = "05", totalSeconds = 545)
        assertShows(typed(1, 2, 9, 0), minutes = "12", seconds = "90", totalSeconds = 810)
        assertShows(typed(9, 9, 9), minutes = "9", seconds = "99", totalSeconds = 639)
    }

    // Maximum of 59:59

    @Test
    fun maximumIs59Minutes59Seconds() {
        assertEquals(3599, BoxTimeEntry.MAX_TOTAL_SECONDS)
        assertShows(typed(5, 9, 5, 9), minutes = "59", seconds = "59", totalSeconds = 3599)
    }

    @Test
    fun fourthDigitPastTheMaximumIsRefused() {
        // 59m 60s is 60:00.
        assertEquals(BoxTimeEntry("596"), typed(5, 9, 6, 0))
        assertFalse(typed(5, 9, 6).canType(0))
        // 60m and up.
        assertEquals(BoxTimeEntry("600"), typed(6, 0, 0, 0))
        assertEquals(BoxTimeEntry("999"), typed(9, 9, 9, 9))
        for (digit in 0..9) assertFalse("digit $digit", typed(6, 0, 0).canType(digit))
    }

    @Test
    fun overflowingSecondsUnderTheMaximumAreAllowed() {
        // 58m 99s is 59:39.
        assertShows(typed(5, 8, 9, 9), minutes = "58", seconds = "99", totalSeconds = 3579)
    }

    @Test
    fun entriesOfUpToThreeDigitsAreNeverRefused() {
        // Three digits are at most 9m 99s (10:39), so only a fourth digit can pass 59:59.
        for (number in 1..999) {
            val digits = number.toString()
            var entry = BoxTimeEntry()
            for (char in digits) entry = entry.type(char.digitToInt())
            assertEquals(digits, entry.digits)
        }
    }

    // Backspace and clear

    @Test
    fun backspaceRemovesTheLastDigitTyped() {
        var entry = typed(1, 3, 0, 5)
        entry = entry.backspace()
        assertShows(entry, minutes = "1", seconds = "30", totalSeconds = 90)
        entry = entry.backspace()
        assertShows(entry, minutes = "0", seconds = "13", totalSeconds = 13)
        entry = entry.backspace().backspace()
        assertEquals(BoxTimeEntry(), entry)
        assertFalse(entry.canBackspace)
        assertEquals(BoxTimeEntry(), entry.backspace())
    }

    @Test
    fun backspaceKeepsZerosThatAreNotLeading() {
        assertEquals(BoxTimeEntry("10"), typed(1, 0, 0).backspace())
    }

    @Test
    fun clearEmptiesTheEntry() {
        assertEquals(BoxTimeEntry(), typed(1, 3, 0, 5).clear())
        assertTrue(typed(1).canClear)
        assertFalse(BoxTimeEntry().canClear)
    }

    // The starting time

    @Test
    fun startsAtFourMinutesLikeTheIosApp() {
        assertShows(BoxTimeEntry.Default, minutes = "4", seconds = "00", totalSeconds = 240)
    }

    @Test
    fun firstDigitReplacesTheStartingTime() {
        val entry = BoxTimeEntry.Default.type(2)
        assertEquals(BoxTimeEntry("2"), entry)
        assertFalse(entry.replacesOnNextDigit)
        assertShows(entry.type(3).type(0), minutes = "2", seconds = "30", totalSeconds = 150)
    }

    @Test
    fun zeroReplacesTheStartingTimeWithAnEmptyEntry() {
        assertTrue(BoxTimeEntry.Default.canType(0))
        assertEquals(BoxTimeEntry(), BoxTimeEntry.Default.type(0))
    }

    @Test
    fun backspaceAndClearEditTheStartingTime() {
        assertEquals(BoxTimeEntry("40"), BoxTimeEntry.Default.backspace())
        assertEquals(BoxTimeEntry(), BoxTimeEntry.Default.clear())
        assertTrue(BoxTimeEntry.Default.canClear)
    }

    // canType

    @Test
    fun canTypeIsTrueExactlyWhenTypingChangesTheEntry() {
        val entries = listOf(
            BoxTimeEntry(), BoxTimeEntry.Default, typed(5), typed(5, 9), typed(5, 9, 6), typed(6, 0, 0), typed(1, 2, 3, 4),
        )
        for (entry in entries) {
            for (digit in 0..9) {
                assertEquals("$entry + $digit", entry.type(digit) != entry, entry.canType(digit))
            }
        }
    }

    // Invalid entries

    @Test
    fun rejectsInvalidDigits() {
        assertThrows(IllegalArgumentException::class.java) { BoxTimeEntry("01") }
        assertThrows(IllegalArgumentException::class.java) { BoxTimeEntry("12345") }
        assertThrows(IllegalArgumentException::class.java) { BoxTimeEntry("1a") }
        assertThrows(IllegalArgumentException::class.java) { BoxTimeEntry().type(10) }
    }
}
