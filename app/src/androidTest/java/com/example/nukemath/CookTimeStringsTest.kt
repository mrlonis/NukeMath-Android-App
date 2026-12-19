package com.example.nukemath

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.nukemath.logic.CookTimeFormatter
import com.example.nukemath.ui.ResourceCookTimeWords
import org.hamcrest.CoreMatchers.equalTo
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ErrorCollector
import org.junit.runner.RunWith

/**
 * The spoken and comparison rows of the iOS app's `CookTimeFormatterTests`, run against the real
 * strings.xml. The JVM `CookTimeFormatterTest` runs the same rows against a copy of the English
 * words, so this test catches the copy and strings.xml drifting apart.
 */
@RunWith(AndroidJUnit4::class)
class CookTimeStringsTest {
    @get:Rule
    val errors = ErrorCollector()

    private val words = ResourceCookTimeWords(InstrumentationRegistry.getInstrumentation().targetContext.resources)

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
                "comparison($cookSeconds, $boxSeconds)",
                CookTimeFormatter.comparison(cookSeconds, boxSeconds, words),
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
                "spokenComparison($cookSeconds, $boxSeconds)",
                CookTimeFormatter.spokenComparison(cookSeconds, boxSeconds, words),
                equalTo(expected),
            )
        }
    }
}
