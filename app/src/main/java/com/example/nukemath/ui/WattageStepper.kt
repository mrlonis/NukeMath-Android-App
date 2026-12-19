package com.example.nukemath.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nukemath.R
import com.example.nukemath.logic.Wattage

/**
 * A wattage stepper, 500–1500 W in 50 W steps, showing the value large, e.g. "950 watts".
 *
 * @param testTag The stepper's buttons are tagged "<testTag>-decrement" and "<testTag>-increment".
 */
@Composable
fun WattageStepper(
    watts: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(
            onClick = onDecrement,
            enabled = Wattage.canDecrement(watts),
            modifier = Modifier.size(56.dp).testTag(TestTags.stepperDecrement(testTag)),
        ) {
            Icon(painter = painterResource(R.drawable.ic_remove), contentDescription = stringResource(R.string.decrease_wattage))
        }
        Text(
            text = pluralStringResource(R.plurals.watts, watts, watts),
            modifier = Modifier
                .weight(1f)
                // TalkBack announces the new value after each step.
                .semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            textAlign = TextAlign.Center,
        )
        FilledTonalIconButton(
            onClick = onIncrement,
            enabled = Wattage.canIncrement(watts),
            modifier = Modifier.size(56.dp).testTag(TestTags.stepperIncrement(testTag)),
        ) {
            Icon(painter = painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.increase_wattage))
        }
    }
}
