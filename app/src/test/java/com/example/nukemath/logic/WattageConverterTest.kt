package com.example.nukemath.logic

import org.hamcrest.CoreMatchers.equalTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ErrorCollector

/** Ported from `WattageConverterTests` in the iOS app, with the same inputs and expected outputs. */
class WattageConverterTest {
    /** Reports every failing row of a table, as Swift Testing does for parameterized tests. */
    @get:Rule
    val errors = ErrorCollector()

    private fun check(boxSeconds: Int, boxWatts: Int, myWatts: Int, expected: Int) {
        errors.checkThat(
            "convert(boxSeconds = $boxSeconds, boxWatts = $boxWatts, myWatts = $myWatts)",
            WattageConverter.convert(boxSeconds = boxSeconds, boxWatts = boxWatts, myWatts = myWatts),
            equalTo(expected),
        )
    }

    @Test
    fun fourMinutesAt1100WattsIs438At950Watts() {
        val seconds = WattageConverter.convert(boxSeconds = 240, boxWatts = 1100, myWatts = 950)
        assertEquals(278, seconds)
        assertEquals("4:38", CookTimeFormatter.format(seconds))
    }

    /** Known conversions from 1100 W to 950 W. */
    @Test
    fun knownConversions1100To950() {
        listOf(5 to 6, 30 to 35, 60 to 69, 150 to 174, 300 to 347, 600 to 695).forEach { (boxSeconds, expected) ->
            check(boxSeconds, boxWatts = 1100, myWatts = 950, expected = expected)
        }
    }

    /** Every pairing of the two lists, as Swift Testing runs a test with two argument collections. */
    @Test
    fun sameWattageReturnsBoxTime() {
        for (boxSeconds in listOf(5, 60, 240, 695)) {
            for (watts in listOf(700, 950, 1200)) {
                check(boxSeconds, boxWatts = watts, myWatts = watts, expected = boxSeconds)
            }
        }
    }

    @Test
    fun strongerMicrowaveCooksFaster() {
        assertEquals(180, WattageConverter.convert(boxSeconds = 240, boxWatts = 900, myWatts = 1200))
    }

    /** Exact half seconds round up. */
    @Test
    fun exactHalvesRoundUp() {
        check(boxSeconds = 5, boxWatts = 700, myWatts = 1000, expected = 4) // 3.5 s
        check(boxSeconds = 15, boxWatts = 1000, myWatts = 1200, expected = 13) // 12.5 s
    }

    @Test
    fun zeroTimeReturnsZero() {
        listOf(1100 to 950, 900 to 1200, 0 to 950, 1100 to -950).forEach { (boxWatts, myWatts) ->
            check(boxSeconds = 0, boxWatts = boxWatts, myWatts = myWatts, expected = 0)
        }
    }

    @Test
    fun negativeTimeReturnsZero() {
        listOf(-1, -240).forEach { boxSeconds ->
            check(boxSeconds, boxWatts = 1100, myWatts = 950, expected = 0)
        }
    }

    @Test
    fun badWattageReturnsBoxTime() {
        listOf(0 to 950, -1100 to 950, 1100 to 0, 1100 to -950, 0 to 0, -1 to -1).forEach { (boxWatts, myWatts) ->
            check(boxSeconds = 240, boxWatts = boxWatts, myWatts = myWatts, expected = 240)
        }
    }
}
