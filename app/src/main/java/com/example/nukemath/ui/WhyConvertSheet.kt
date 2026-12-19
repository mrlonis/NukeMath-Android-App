package com.example.nukemath.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.nukemath.R

/** The tips under "Good to know": a bold lead-in, then the rest of the tip. */
private val tips = listOf(
    R.string.tip_estimates_lead to R.string.tip_estimates_body,
    R.string.tip_big_jumps_lead to R.string.tip_big_jumps_body,
    R.string.tip_aging_lead to R.string.tip_aging_body,
    R.string.tip_starting_temperature_lead to R.string.tip_starting_temperature_body,
    R.string.tip_follow_package_lead to R.string.tip_follow_package_body,
)

/**
 * Sheet explaining why cook times need converting, with food-safety tips and a disclaimer.
 * Opens at half height and drags up to full height.
 */
@Composable
fun WhyConvertSheet(onDone: () -> Unit, onDismissRequest: () -> Unit) {
    NukeMathSheet(onDismissRequest = onDismissRequest, skipPartiallyExpanded = false) { close ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.why_convert_title),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            TextButton(onClick = { close(onDone) }, modifier = Modifier.testTag(TestTags.WHY_CONVERT_DONE_BUTTON)) {
                Text(stringResource(R.string.done))
            }
        }
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Section(R.drawable.ic_bolt, R.string.why_convert_header) {
                Text(stringResource(R.string.why_convert_body))
            }
            Section(R.drawable.ic_ac_unit, R.string.heat_unevenly_header) {
                Text(stringResource(R.string.heat_unevenly_body))
            }
            Section(R.drawable.ic_thermometer, R.string.check_temperature_header) {
                Text(stringResource(R.string.check_temperature_body))
            }
            Section(R.drawable.ic_warning, R.string.good_to_know_header) {
                for ((lead, body) in tips) {
                    val leadText = stringResource(lead)
                    val bodyText = stringResource(body)
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(leadText) }
                            append(" ")
                            append(bodyText)
                        },
                    )
                }
            }
            Text(
                text = stringResource(R.string.disclaimer),
                modifier = Modifier.padding(horizontal = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A heading with a small icon in the accent color, over a card of text. */
@Composable
private fun Section(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .semantics(mergeDescendants = true) { heading() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}
