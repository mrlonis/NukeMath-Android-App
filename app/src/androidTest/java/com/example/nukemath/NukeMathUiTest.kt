package com.example.nukemath

import android.content.Context
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nukemath.data.settingsDataStore
import com.example.nukemath.ui.TestTags
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Ported from `NukeMathUITests` in the iOS app. */
@RunWith(AndroidJUnit4::class)
class NukeMathUiTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
    }

    /** The main flow: first-launch setup, pick a box wattage, enter a time, check the result. */
    @Test
    fun firstLaunchSetupThenConvert() {
        launchFreshAndSave950Watts()

        // The box says 4:00 at 1100 W.
        node(TestTags.boxWatts(1100)).performScrollTo().performClick()
        setBoxTime(4, 0, 0)

        // The card shows 4:38. TalkBack reads it in words.
        waitForResult("Cook for 4 minutes 38 seconds")
    }

    @Test
    fun otherBoxWattage() {
        launchFreshAndSave950Watts()

        // Other starts from the selected chip, 1100 W. Five steps down is 850 W.
        node(TestTags.BOX_WATTS_OTHER).performScrollTo().performClick()
        waitForTag(TestTags.OTHER_WATTAGE_SAVE_BUTTON)
        repeat(5) { node(TestTags.stepperDecrement(TestTags.OTHER_WATTAGE_STEPPER)).performClick() }
        node(TestTags.OTHER_WATTAGE_SAVE_BUTTON).performClick()
        waitForTagGone(TestTags.OTHER_WATTAGE_SAVE_BUTTON)
        waitFor(hasTestTag(TestTags.BOX_WATTS_OTHER) and hasContentDescription("Other wattage, 850 watts"))

        // 4:00 at 850 W on a 950 W microwave is 3:35.
        setBoxTime(4, 0, 0)
        waitForResult("Cook for 3 minutes 35 seconds")
    }

    @Test
    fun whyConvertOpensFromInfoButtonAndFootnote() {
        launchFreshAndSave950Watts()

        node(TestTags.WHY_CONVERT_BUTTON).performClick()
        waitForTag(TestTags.WHY_CONVERT_DONE_BUTTON)
        node(TestTags.WHY_CONVERT_DONE_BUTTON).performClick()
        waitForTagGone(TestTags.WHY_CONVERT_DONE_BUTTON)

        // The footnote can be below the fold on smaller phones.
        node(TestTags.WHY_CONVERT_FOOTNOTE).performScrollTo().performClick()
        waitForTag(TestTags.WHY_CONVERT_DONE_BUTTON)
        node(TestTags.WHY_CONVERT_DONE_BUTTON).performClick()
        waitForTagGone(TestTags.WHY_CONVERT_DONE_BUTTON)
    }

    /** Launches like a fresh install, then sets the microwave to 950 W in the first-launch sheet. */
    private fun launchFreshAndSave950Watts() {
        // Start with nothing saved, before the activity reads the settings.
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking { context.settingsDataStore.edit { it.clear() } }
        scenario = ActivityScenario.launch(MainActivity::class.java)

        // First launch asks for the microwave's wattage. The stepper starts at 1000 W.
        waitForTag(TestTags.SAVE_BUTTON)
        node(TestTags.stepperDecrement(TestTags.WATTAGE_STEPPER)).performClick()
        node(TestTags.SAVE_BUTTON).performClick()
        waitForTagGone(TestTags.SAVE_BUTTON)
        waitFor(hasTestTag(TestTags.WATTAGE_BUTTON) and hasContentDescription("Microwave wattage, 950 watts"))
        node(TestTags.WATTAGE_BUTTON).assertContentDescriptionEquals("Microwave wattage, 950 watts")
    }

    private fun setBoxTime(vararg digits: Int) {
        node(TestTags.KEYPAD_CLEAR).performScrollTo().performClick()
        for (digit in digits) node(TestTags.keypadDigit(digit)).performScrollTo().performClick()
    }

    private fun waitForResult(description: String) =
        waitFor(hasTestTag(TestTags.RESULT) and hasContentDescription(description))

    private fun node(tag: String): SemanticsNodeInteraction = compose.onNodeWithTag(tag)

    private fun waitForTag(tag: String) = waitFor(hasTestTag(tag))

    private fun waitForTagGone(tag: String) = waitFor(hasTestTag(tag), present = false)

    /** Waits until a node matching [matcher] is on screen, or gone when [present] is false. */
    private fun waitFor(matcher: SemanticsMatcher, present: Boolean = true) {
        compose.waitUntil(TIMEOUT) { countNodes(matcher).let { if (present) it > 0 else it == 0 } }
    }

    private fun countNodes(matcher: SemanticsMatcher): Int = try {
        compose.onAllNodes(matcher).fetchSemanticsNodes().size
    } catch (e: IllegalStateException) {
        // ActivityScenario.launch returns at onResume, a moment before the window (and its
        // Compose hierarchy) is attached. Until then there's nothing to find.
        if (e.message?.startsWith("No compose hierarchies found") == true) 0 else throw e
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
