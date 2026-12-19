package com.example.nukemath.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.nukemath.R
import kotlinx.coroutines.launch

/**
 * A modal bottom sheet that can also be closed from a button inside it, with the hide animation.
 *
 * @param canDismiss False to keep the sheet open on swipe down, scrim tap and back. Back still
 *   plays the predictive back animation, then the sheet settles back into place.
 * @param skipPartiallyExpanded False to open at half height first, like an iOS medium detent.
 * @param content Gets a `close` function: it hides the sheet, then calls the function given to it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NukeMathSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    canDismiss: Boolean = true,
    skipPartiallyExpanded: Boolean = true,
    content: @Composable ColumnScope.(close: (then: () -> Unit) -> Unit) -> Unit,
) {
    val currentCanDismiss by rememberUpdatedState(canDismiss)
    var isClosing by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = skipPartiallyExpanded,
        confirmValueChange = { it != SheetValue.Hidden || currentCanDismiss || isClosing },
    )
    val scope = rememberCoroutineScope()
    val close: (() -> Unit) -> Unit = { then ->
        isClosing = true
        scope.launch { sheetState.hide() }.invokeOnCompletion { then() }
    }
    ModalBottomSheet(onDismissRequest = onDismissRequest, modifier = modifier, sheetState = sheetState) {
        content(close)
    }
}

/** Sheet for setting the user's microwave wattage. Nothing is saved until they tap Save. */
@Composable
fun MicrowaveSettingsSheet(
    watts: Int,
    canDismiss: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onSave: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    NukeMathSheet(onDismissRequest = onDismissRequest, canDismiss = canDismiss) { close ->
        WattageSheetContent(
            title = R.string.settings,
            header = R.string.your_microwave,
            footer = R.string.microwave_wattage_footer,
            watts = watts,
            onDecrement = onDecrement,
            onIncrement = onIncrement,
            onSave = { close(onSave) },
            stepperTestTag = TestTags.WATTAGE_STEPPER,
            saveTestTag = TestTags.SAVE_BUTTON,
        )
    }
}

/** Sheet for a box wattage that has no chip, like 850 W. Nothing changes until they tap Save. */
@Composable
fun OtherWattageSheet(
    watts: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onSave: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    NukeMathSheet(onDismissRequest = onDismissRequest) { close ->
        WattageSheetContent(
            title = R.string.other_wattage_sheet_title,
            header = R.string.box_says,
            footer = R.string.other_wattage_footer,
            watts = watts,
            onDecrement = onDecrement,
            onIncrement = onIncrement,
            onSave = { close(onSave) },
            stepperTestTag = TestTags.OTHER_WATTAGE_STEPPER,
            saveTestTag = TestTags.OTHER_WATTAGE_SAVE_BUTTON,
        )
    }
}

@Composable
private fun WattageSheetContent(
    @StringRes title: Int,
    @StringRes header: Int,
    @StringRes footer: Int,
    watts: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onSave: () -> Unit,
    stepperTestTag: String,
    saveTestTag: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
    ) {
        Text(
            text = stringResource(title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(header),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        WattageStepper(watts = watts, onDecrement = onDecrement, onIncrement = onIncrement, testTag = stepperTestTag)
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(footer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onSave, modifier = Modifier.align(Alignment.End).testTag(saveTestTag)) {
            Text(stringResource(R.string.save))
        }
    }
}
