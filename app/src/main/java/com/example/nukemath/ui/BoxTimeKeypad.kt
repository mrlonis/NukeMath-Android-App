package com.example.nukemath.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.nukemath.R
import com.example.nukemath.logic.BoxTimeEntry
import com.example.nukemath.logic.CookTimeFormatter
import com.example.nukemath.ui.theme.NukeMathTheme

private val KeySpacing = 12.dp

/**
 * The time printed on the food box, entered like the timer in Google's Clock app: digits fill
 * from the right (1, 3, 0 → 1m 30s). Keys that would change nothing are disabled.
 */
@Composable
fun BoxTimeKeypad(
    entry: BoxTimeEntry,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.widthIn(max = 420.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(KeySpacing),
    ) {
        BoxTimeDisplay(entry)
        for (row in listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))) {
            Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(KeySpacing)) {
                for (digit in row) DigitKey(digit, entry, onDigit)
            }
        }
        Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(KeySpacing)) {
            KeypadKey(
                onClick = onClear,
                enabled = entry.canClear,
                isFunctionKey = true,
                modifier = Modifier.weight(1f).testTag(TestTags.KEYPAD_CLEAR),
            ) {
                Text(text = stringResource(R.string.keypad_clear), style = MaterialTheme.typography.titleMedium)
            }
            DigitKey(0, entry, onDigit)
            KeypadKey(
                onClick = onBackspace,
                enabled = entry.canBackspace,
                isFunctionKey = true,
                modifier = Modifier.weight(1f).testTag(TestTags.KEYPAD_DELETE),
            ) {
                Icon(painter = painterResource(R.drawable.ic_backspace), contentDescription = stringResource(R.string.keypad_delete))
            }
        }
    }
}

/**
 * "13m 05s", with big digits and small units. Places not typed yet show dimmed zeros, as in
 * Google Clock. TalkBack reads the time in words and announces it after each key press.
 */
@Composable
private fun BoxTimeDisplay(entry: BoxTimeEntry) {
    val spoken = CookTimeFormatter.spoken(entry.totalSeconds, rememberCookTimeWords())
    val typed = MaterialTheme.colorScheme.onSurface
    val placeholder = MaterialTheme.colorScheme.outline
    fun colorFor(place: Int): Color = if (entry.typedDigitCount >= place) typed else placeholder
    val unit = SpanStyle(fontSize = 0.5.em, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val minutesUnit = stringResource(R.string.keypad_minutes_unit)
    val secondsUnit = stringResource(R.string.keypad_seconds_unit)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = spoken
                liveRegion = LiveRegionMode.Polite
                testTag = TestTags.BOX_TIME
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = buildAnnotatedString {
                // The minutes are shown without a leading zero, so they're either all typed or all placeholder.
                withStyle(SpanStyle(color = colorFor(3))) { append(entry.minutesText) }
                withStyle(unit) { append(minutesUnit) }
                append(" ")
                withStyle(SpanStyle(color = colorFor(2))) { append(entry.secondsText[0]) }
                withStyle(SpanStyle(color = colorFor(1))) { append(entry.secondsText[1]) }
                withStyle(unit) { append(secondsUnit) }
            },
            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
            maxLines = 1,
        )
    }
}

@Composable
private fun RowScope.DigitKey(digit: Int, entry: BoxTimeEntry, onDigit: (Int) -> Unit) {
    KeypadKey(
        onClick = { onDigit(digit) },
        enabled = entry.canType(digit),
        isFunctionKey = false,
        modifier = Modifier.weight(1f).testTag(TestTags.keypadDigit(digit)),
    ) {
        Text(text = digit.toString(), style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun KeypadKey(
    onClick: () -> Unit,
    enabled: Boolean,
    isFunctionKey: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val contentColor = if (isFunctionKey) colors.onSecondaryContainer else colors.onSurface
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.KeyboardTap)
            onClick()
        },
        // Fills the row, so a key with an icon is as tall as its text neighbors at large font sizes.
        modifier = modifier.fillMaxHeight().heightIn(min = 56.dp),
        enabled = enabled,
        shape = CircleShape,
        color = if (isFunctionKey) colors.secondaryContainer else colors.surfaceContainerHighest,
        contentColor = contentColor,
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
            ) { content() }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BoxTimeKeypadPreview() {
    NukeMathTheme {
        BoxTimeKeypad(entry = BoxTimeEntry("130"), onDigit = {}, onBackspace = {}, onClear = {}, modifier = Modifier.padding(16.dp))
    }
}
