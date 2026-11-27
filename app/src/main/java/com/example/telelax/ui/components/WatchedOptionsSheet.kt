package com.example.telelax.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.telelax.model.MediaItem
import com.example.telelax.ui.theme.AmoledSurfaceHigh
import com.example.telelax.ui.theme.AmoledTextPrimary
import com.example.telelax.ui.theme.AmoledTextSecondary
import kotlin.random.Random
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed interface WatchChoice {
    data object Now : WatchChoice
    data class At(val timestamp: Long) : WatchChoice
}

/** Bottom sheet offering the different times a title can be marked watched. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchedOptionsSheet(
    media: MediaItem,
    onDismiss: () -> Unit,
    onChoice: (WatchChoice) -> Unit,
) {
    val now = System.currentTimeMillis()
    val releaseMillis = remember(media.releaseDate) { parseReleaseDate(media.releaseDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingDate by remember { mutableLongStateOf(now) }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = releaseMillis ?: now)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDate = dateState.selectedDateMillis ?: now
                        showDatePicker = false
                        showTimePicker = true
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val (year, month, day) = dateParts(pendingDate)
        val timeState = rememberTimePickerState(
            initialHour = Calendar.getInstance()[Calendar.HOUR_OF_DAY],
            initialMinute = Calendar.getInstance()[Calendar.MINUTE],
            is24Hour = true,
        )
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select time") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = Calendar.getInstance().apply {
                            clear()
                            set(year, month, day, timeState.hour, timeState.minute, 0)
                        }
                        onChoice(WatchChoice.At(picked.timeInMillis))
                        showTimePicker = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            TimePicker(state = timeState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        containerColor = AmoledSurfaceHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = "When did you watch it?",
                style = MaterialTheme.typography.titleLarge,
                color = AmoledTextPrimary,
            )
            Text(
                text = media.title,
                style = MaterialTheme.typography.bodyMedium,
                color = AmoledTextSecondary,
            )
            Spacer(Modifier.height(12.dp))

            SheetOption(
                title = "Just now",
                subtitle = formatDateTime(now),
                onClick = { onChoice(WatchChoice.Now) },
            )
            if (releaseMillis != null) {
                SheetOption(
                    title = "Release date",
                    subtitle = formatDate(releaseMillis),
                    onClick = { onChoice(WatchChoice.At(releaseMillis)) },
                )
                SheetOption(
                    title = "Random date",
                    subtitle = "Between release and now",
                    onClick = { onChoice(WatchChoice.At(randomBetween(releaseMillis, now))) },
                )
            } else {
                SheetOption(
                    title = "Random date",
                    subtitle = "Within the last five years",
                    onClick = {
                        onChoice(WatchChoice.At(randomBetween(now - FIVE_YEARS_MILLIS, now)))
                    },
                )
            }
            SheetOption(
                title = "Select date",
                subtitle = "Pick a date and time",
                onClick = { showDatePicker = true },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SheetOption(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = AmoledTextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = AmoledTextSecondary,
            )
        }
    }
}

private const val FIVE_YEARS_MILLIS = 5L * 365 * 24 * 60 * 60 * 1000

private fun parseReleaseDate(value: String?): Long? {
    if (value.isNullOrBlank()) return null
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .parse(value)?.time
    }.getOrNull()
}

private fun dateParts(millis: Long): Triple<Int, Int, Int> {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
    return Triple(
        calendar[Calendar.YEAR],
        calendar[Calendar.MONTH],
        calendar[Calendar.DAY_OF_MONTH],
    )
}

private fun formatDateTime(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault()).format(Date(millis))

private fun formatDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))

private fun randomBetween(start: Long, end: Long): Long =
    if (end <= start) end else start + Random.nextLong(end - start + 1)
