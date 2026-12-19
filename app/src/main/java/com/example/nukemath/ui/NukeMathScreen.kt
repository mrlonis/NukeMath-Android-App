package com.example.nukemath.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.nukemath.R
import com.example.nukemath.ui.theme.NukeMathTheme

/** The one screen: the result card, the box wattage, the box time, and the sheets that open from it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NukeMathScreen(state: NukeMathUiState, actions: NukeMathActions, modifier: Modifier = Modifier) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            NukeMathTopBar(
                microwaveWatts = state.microwaveWatts,
                onWhyConvertClick = actions::onWhyConvertClick,
                onMicrowaveWattsClick = actions::onMicrowaveWattsClick,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // A landscape phone, tablet or unfolded foldable puts the keypad beside the result.
            if (maxWidth >= 600.dp && maxWidth > maxHeight) {
                TwoPaneContent(state, actions, innerPadding)
            } else {
                SinglePaneContent(state, actions, innerPadding)
            }
        }
    }

    when (state.openSheet) {
        Sheet.MicrowaveSettings -> MicrowaveSettingsSheet(
            watts = state.draftWatts,
            canDismiss = !state.isMicrowaveWattsRequired,
            onDecrement = actions::onDraftDecrement,
            onIncrement = actions::onDraftIncrement,
            onSave = actions::onSaveMicrowaveWatts,
            onDismissRequest = actions::onSheetDismissed,
        )
        Sheet.OtherWattage -> OtherWattageSheet(
            watts = state.draftWatts,
            onDecrement = actions::onDraftDecrement,
            onIncrement = actions::onDraftIncrement,
            onSave = actions::onSaveOtherBoxWatts,
            onDismissRequest = actions::onSheetDismissed,
        )
        Sheet.WhyConvert -> WhyConvertSheet(
            onDone = actions::onSheetDismissed,
            onDismissRequest = actions::onSheetDismissed,
        )
        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NukeMathTopBar(
    microwaveWatts: Int?,
    onWhyConvertClick: () -> Unit,
    onMicrowaveWattsClick: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    MediumTopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        actions = {
            IconButton(onClick = onWhyConvertClick, modifier = Modifier.testTag(TestTags.WHY_CONVERT_BUTTON)) {
                Icon(painter = painterResource(R.drawable.ic_info), contentDescription = stringResource(R.string.about_conversions))
            }
            MicrowaveWattsButton(watts = microwaveWatts, onClick = onMicrowaveWattsClick)
        },
        scrollBehavior = scrollBehavior,
    )
}

/** "950W" with a microwave icon, or "Set wattage" before one is saved. Opens Settings. */
@Composable
private fun MicrowaveWattsButton(watts: Int?, onClick: () -> Unit) {
    val description = if (watts == null) {
        stringResource(R.string.set_microwave_wattage)
    } else {
        stringResource(R.string.microwave_wattage_description, pluralStringResource(R.plurals.watts, watts, watts))
    }
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .testTag(TestTags.WATTAGE_BUTTON)
            .semantics { contentDescription = description },
    ) {
        // TalkBack reads the description above instead of "950W".
        Row(modifier = Modifier.clearAndSetSemantics {}, verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_microwave),
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(
                text = if (watts == null) stringResource(R.string.set_wattage) else stringResource(R.string.watts_short, watts),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SinglePaneContent(state: NukeMathUiState, actions: NukeMathActions, innerPadding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            // Inside the scroll, so content scrolls under the transparent navigation bar.
            .padding(innerPadding)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            ResultCard(boxSeconds = state.boxSeconds, cookSeconds = state.cookSeconds)
            BoxSaysSection(state, actions)
            BoxTimeSection(state, actions)
            EstimatesFootnote(onClick = actions::onWhyConvertClick)
        }
    }
}

@Composable
private fun TwoPaneContent(state: NukeMathUiState, actions: NukeMathActions, innerPadding: PaddingValues) {
    val layoutDirection = LocalLayoutDirection.current
    val paneModifier = Modifier.fillMaxHeight()
    val paneContentPadding = Modifier.padding(
        top = innerPadding.calculateTopPadding() + 16.dp,
        bottom = innerPadding.calculateBottomPadding() + 16.dp,
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Row(
            modifier = Modifier.widthIn(max = 1080.dp).fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = paneModifier.weight(1f).verticalScroll(rememberScrollState()).then(paneContentPadding),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                ResultCard(boxSeconds = state.boxSeconds, cookSeconds = state.cookSeconds)
                BoxSaysSection(state, actions)
                EstimatesFootnote(onClick = actions::onWhyConvertClick)
            }
            Column(
                modifier = paneModifier.weight(1f).verticalScroll(rememberScrollState()).then(paneContentPadding),
            ) {
                BoxTimeSection(state, actions)
            }
        }
    }
}

@Composable
private fun BoxSaysSection(state: NukeMathUiState, actions: NukeMathActions) {
    Section(R.string.box_says) {
        BoxWattageChips(
            selectedWatts = state.boxWatts,
            onSelect = actions::onBoxWattsSelected,
            onOtherClick = actions::onOtherBoxWattsClick,
        )
    }
}

@Composable
private fun BoxTimeSection(state: NukeMathUiState, actions: NukeMathActions) {
    Section(R.string.box_time) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            BoxTimeKeypad(
                entry = state.boxTime,
                onDigit = actions::onDigit,
                onBackspace = actions::onBackspace,
                onClear = actions::onClear,
            )
        }
    }
}

@Composable
private fun Section(@StringRes title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        content()
    }
}

/** A quiet reminder under the controls that opens the Why Convert sheet. */
@Composable
private fun EstimatesFootnote(onClick: () -> Unit) {
    val text = stringResource(R.string.estimates_footnote)
    val clickLabel = stringResource(R.string.estimates_footnote_click_label)
    val iconId = "info"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            // TalkBack reads the text without the icon, as a button.
            .clearAndSetSemantics {
                contentDescription = text
                role = Role.Button
                onClick(label = clickLabel) {
                    onClick()
                    true
                }
                testTag = TestTags.WHY_CONVERT_FOOTNOTE
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            // The icon sits inside the text so it stays on the first line when the text wraps.
            text = buildAnnotatedString {
                appendInlineContent(iconId)
                append(" ")
                append(text)
            },
            inlineContent = mapOf(
                iconId to InlineTextContent(Placeholder(1.2.em, 1.2.em, PlaceholderVerticalAlign.TextCenter)) {
                    Icon(painter = painterResource(R.drawable.ic_info), contentDescription = null)
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Does nothing, for previews. */
private object PreviewActions : NukeMathActions {
    override fun onBoxWattsSelected(watts: Int) = Unit
    override fun onOtherBoxWattsClick() = Unit
    override fun onDigit(digit: Int) = Unit
    override fun onBackspace() = Unit
    override fun onClear() = Unit
    override fun onMicrowaveWattsClick() = Unit
    override fun onWhyConvertClick() = Unit
    override fun onDraftIncrement() = Unit
    override fun onDraftDecrement() = Unit
    override fun onSaveMicrowaveWatts() = Unit
    override fun onSaveOtherBoxWatts() = Unit
    override fun onSheetDismissed() = Unit
}

private val previewState = NukeMathUiState(isLoading = false, microwaveWatts = 950)

@Preview(name = "Phone")
@Composable
private fun NukeMathScreenPreview() {
    NukeMathTheme { NukeMathScreen(state = previewState, actions = PreviewActions) }
}

@Preview(name = "Landscape", device = "spec:width=891dp,height=411dp")
@Composable
private fun NukeMathScreenLandscapePreview() {
    NukeMathTheme { NukeMathScreen(state = previewState, actions = PreviewActions) }
}

@Preview(name = "Tablet", device = Devices.PIXEL_TABLET)
@Composable
private fun NukeMathScreenTabletPreview() {
    NukeMathTheme { NukeMathScreen(state = previewState, actions = PreviewActions) }
}
