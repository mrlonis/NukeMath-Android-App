package com.example.nukemath.logic

import org.hamcrest.CoreMatchers.equalTo
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ErrorCollector

/**
 * Ported from `CookTimeFormatterTests` in the iOS app, with the same inputs and expected outputs.
 * The spoken and comparison words come from [EnglishCookTimeWords].
 */
class CookTimeFormatterTest {
    /** Reports every failing row of a table, as Swift Testing does for parameterized tests. */
    @get:Rule
    val errors = ErrorCollector()

    private val words = EnglishCookTimeWords

    @Test
    fun formatsMinutesAndSeconds() {
        listOf(
            0 to "0:00", 5 to "0:05", 65 to "1:05", 278 to "4:38", 695 to "11:35", 3595 to "59:55",
            10785 to "179:45", -10 to "0:00",
        ).forEach { (seconds, expected) ->
            errors.checkThat("format($seconds)", CookTimeFormatter.format(seconds), equalTo(expected))
        }
    }

    @Test
    fun speaksMinutesAndSeconds() {
        listOf(
            0 to "0 seconds", 1 to "1 second", 5 to "5 seconds", 60 to "1 minute",
            61 to "1 minute 1 second", 240 to "4 minutes", 278 to "4 minutes 38 seconds",
            695 to "11 minutes 35 seconds", 3595 to "59 minutes 55 seconds",
            10785 to "179 minutes 45 seconds", -10 to "0 seconds",
        ).forEach { (seconds, expected) ->
            errors.checkThat("spoken($seconds)", CookTimeFormatter.spoken(seconds, words), equalTo(expected))
        }
    }

    @Test
    fun comparesToTheBox() {
        listOf(
            Triple(278, 240, "0:38 longer than the box"),
            Triple(220, 240, "0:20 shorter than the box"),
            Triple(330, 240, "1:30 longer than the box"),
            Triple(240, 240, "Same as the box"),
        ).forEach { (cookSeconds, boxSeconds, expected) ->
            errors.checkThat(
                "comparison(cookSeconds = $cookSeconds, boxSeconds = $boxSeconds)",
                CookTimeFormatter.comparison(cookSeconds = cookSeconds, boxSeconds = boxSeconds, words = words),
                equalTo(expected),
            )
        }
    }

    @Test
    fun speaksTheComparison() {
        listOf(
            Triple(278, 240, "38 seconds longer than the box"),
            Triple(220, 240, "20 seconds shorter than the box"),
            Triple(330, 240, "1 minute 30 seconds longer than the box"),
            Triple(240, 240, "Same as the box"),
        ).forEach { (cookSeconds, boxSeconds, expected) ->
            errors.checkThat(
                "spokenComparison(cookSeconds = $cookSeconds, boxSeconds = $boxSeconds)",
                CookTimeFormatter.spokenComparison(cookSeconds = cookSeconds, boxSeconds = boxSeconds, words = words),
                equalTo(expected),
            )
        }
    }
}
