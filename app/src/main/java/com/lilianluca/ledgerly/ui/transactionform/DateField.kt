package com.lilianluca.ledgerly.ui.transactionform

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.util.toShortDisplayString
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

// A button with the transaction date ("Today", "Yesterday" or a short date); a tap opens
// the Material date picker. Whether the dialog is open is UI-only state, so it lives here
// (rememberSaveable keeps it open after rotation), not in the ViewModel.
@Composable
fun DateField(date: LocalDate, onDateChange: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val today = LocalDate.now()
    val label = when (date) {
        today -> stringResource(R.string.transactions_today)
        today.minusDays(1) -> stringResource(R.string.transactions_yesterday)
        else -> date.toShortDisplayString()
    }
    val description = stringResource(R.string.transaction_form_date)

    Surface(
        onClick = { showPicker = true },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        // TalkBack reads "Date, Today" instead of just "Today".
        modifier = modifier.semantics { contentDescription = "$description, $label" }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Text(text = label, style = MaterialTheme.typography.titleSmall)
        }
    }

    if (showPicker) {
        TransactionDatePickerDialog(
            date = date,
            onConfirm = { picked ->
                onDateChange(picked)
                showPicker = false
            },
            onDismiss = { showPicker = false }
        )
    }
}

// The date picker works with milliseconds at midnight UTC, while the app uses LocalDate.
// Both conversions use UTC, so the day never shifts by the phone's time zone.
private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDateUtc(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

// Days after today cannot be picked: a transaction cannot happen in the future.
private object PastOrTodayDates : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis <= LocalDate.now().toUtcMillis()

    override fun isSelectableYear(year: Int): Boolean = year <= LocalDate.now().year
}

@Composable
private fun TransactionDatePickerDialog(
    date: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = date.toUtcMillis(),
        // The year list ends with this year instead of the default 2100.
        yearRange = (LocalDate.now().year - 50)..LocalDate.now().year,
        selectableDates = PastOrTodayDates
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onConfirm(it.toLocalDateUtc()) } },
                enabled = state.selectedDateMillis != null
            ) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    ) {
        // No switch to text input: switching animates the dialog size, which stutters badly,
        // and the calendar (with month arrows and a year list) is enough for past dates.
        DatePicker(state = state, showModeToggle = false)
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DateFieldPreview() {
    LedgerlyTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateField(date = LocalDate.now(), onDateChange = {
                }, modifier = Modifier.size(120.dp, 56.dp))
                DateField(
                    date = LocalDate.now().minusDays(10),
                    onDateChange = {},
                    modifier = Modifier.size(160.dp, 56.dp)
                )
            }
        }
    }
}
