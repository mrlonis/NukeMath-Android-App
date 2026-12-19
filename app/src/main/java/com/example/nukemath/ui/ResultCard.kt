package com.example.nukemath.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nukemath.R
import com.example.nukemath.logic.CookTimeFormatter
import com.example.nukemath.ui.theme.NukeMathTheme

/**
 * The converted cook time, big, with how it compares to the box.
 *
 * @param cookSeconds The converted time, or null while the user's wattage isn't set. The card then shows the box time.
 */
@Composable
fun ResultCard(boxSeconds: Int, cookSeconds: Int?, modifier: Modifier = Modifier) {
    val words = rememberCookTimeWords()
    val shownSeconds = cookSeconds ?: boxSeconds
    val noWattage = stringResource(R.string.set_wattage_to_convert)
    val detail = cookSeconds?.let { CookTimeFormatter.comparison(it, boxSeconds, words) } ?: noWattage
    val spokenDetail = cookSeconds?.let { CookTimeFormatter.spokenComparison(it, boxSeconds, words) } ?: noWattage
    val description = stringResource(R.string.cook_for_description, CookTimeFormatter.spoken(shownSeconds, words))

    Surface(
        modifier = modifier
            .fillMaxWidth()
            // TalkBack reads one item: "Cook for 4 minutes 38 seconds, 38 seconds longer than the box".
            .clearAndSetSemantics {
                contentDescription = description
                stateDescription = spokenDetail
                testTag = TestTags.RESULT
            },
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = stringResource(R.string.cook_for), style = MaterialTheme.typography.titleSmall)
            AnimatedContent(
                targetState = shownSeconds,
                transitionSpec = {
                    // Longer times roll up, shorter times roll down.
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInVertically { direction * it / 2 } + fadeIn()) togetherWith
                        (slideOutVertically { -direction * it / 2 } + fadeOut()) using
                        SizeTransform(clip = false)
                },
                label = "cook time",
            ) { seconds ->
                Text(
                    text = CookTimeFormatter.format(seconds),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        // Fixed-width digits, so the time doesn't jiggle as it changes.
                        fontFeatureSettings = "tnum",
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    // Grows with the font size setting and shrinks to stay on one line.
                    autoSize = TextAutoSize.StepBased(minFontSize = 40.sp, maxFontSize = 80.sp),
                )
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(name = "Converted")
@Composable
private fun ResultCardConvertedPreview() {
    NukeMathTheme { ResultCard(boxSeconds = 240, cookSeconds = 278, modifier = Modifier.padding(16.dp)) }
}

@Preview(name = "No wattage yet")
@Composable
private fun ResultCardNoWattagePreview() {
    NukeMathTheme { ResultCard(boxSeconds = 240, cookSeconds = null, modifier = Modifier.padding(16.dp)) }
}
