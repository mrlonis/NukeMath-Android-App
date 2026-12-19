package com.example.nukemath.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nukemath.R
import com.example.nukemath.logic.Wattage
import com.example.nukemath.ui.theme.NukeMathTheme

/**
 * Chips for the wattage printed on the food box, plus an Other chip for any wattage not listed.
 *
 * Three to a row like the iOS grid, with Other on its own row. At large font sizes the row
 * wraps to fewer chips instead.
 */
@Composable
fun BoxWattageChips(
    selectedWatts: Int,
    onSelect: (Int) -> Unit,
    onOtherClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val isOtherSelected = selectedWatts !in Wattage.boxPresets

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        maxItemsInEachRow = 3,
    ) {
        for (watts in Wattage.boxPresets) {
            WattageChip(
                selected = watts == selectedWatts,
                label = stringResource(R.string.watts_short, watts),
                description = pluralStringResource(R.plurals.watts, watts, watts),
                onClick = {
                    if (watts != selectedWatts) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelect(watts)
                },
                modifier = Modifier.weight(1f).testTag(TestTags.boxWatts(watts)),
            )
        }
        WattageChip(
            selected = isOtherSelected,
            label = if (isOtherSelected) {
                stringResource(R.string.other_wattage_selected_title, selectedWatts)
            } else {
                stringResource(R.string.other_wattage_title)
            },
            description = if (isOtherSelected) {
                stringResource(
                    R.string.other_wattage_selected_description,
                    pluralStringResource(R.plurals.watts, selectedWatts, selectedWatts),
                )
            } else {
                stringResource(R.string.other_wattage)
            },
            onClick = onOtherClick,
            modifier = Modifier.weight(1f).testTag(TestTags.BOX_WATTS_OTHER),
        )
    }
}

/** A chip whose TalkBack label says "watts" instead of reading "1100W" letter by letter. */
@Composable
private fun WattageChip(
    selected: Boolean,
    label: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clearAndSetSemantics {},
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier.semantics { contentDescription = description },
        // A solid accent fill, like the iOS app's selected chip, so the selection stands out.
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Preview(name = "Chip selected")
@Composable
private fun BoxWattageChipsPreview() {
    NukeMathTheme {
        BoxWattageChips(selectedWatts = 1100, onSelect = {}, onOtherClick = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Other selected")
@Composable
private fun BoxWattageChipsOtherPreview() {
    NukeMathTheme {
        BoxWattageChips(selectedWatts = 850, onSelect = {}, onOtherClick = {}, modifier = Modifier.padding(16.dp))
    }
}
