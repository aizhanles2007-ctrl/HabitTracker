package com.example.habittracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.domain.DayLog
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.ui.theme.fill
import java.time.LocalDate

const val MAX_NOTE_LENGTH = 140

/** Бір күннің мөлшері мен жазбасын өзгертетін төменгі терезе. onOpenDetails = null болса, сілтеме жоқ. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaySheet(
    habit: TrackedHabit,
    date: LocalDate,
    onDismiss: () -> Unit,
    onSave: (amount: Int, note: String) -> Unit,
    onOpenDetails: (() -> Unit)? = null
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        DaySheetContent(habit, date, onSave, onOpenDetails)
    }
}

@Composable
fun DaySheetContent(
    habit: TrackedHabit,
    date: LocalDate,
    onSave: (Int, String) -> Unit,
    onOpenDetails: (() -> Unit)?
) {
    val log = habit.logOn(date)
    var amount by rememberSaveable(habit.id, date) { mutableIntStateOf(log.amount) }
    var note by rememberSaveable(habit.id, date) { mutableStateOf(log.note) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp)
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HabitIconTile(habit.icon, containerColor = habit.color.fill(), size = 52.dp)
            Column(Modifier.weight(1f)) {
                Text(habit.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    dayAndMonth(date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        AmountPicker(habit, DayLog(amount, log.goal), onChange = { amount = it })
        AppTextField(
            label = stringResource(R.string.note),
            value = note,
            onValueChange = { note = it.take(MAX_NOTE_LENGTH) },
            placeholder = stringResource(R.string.note_hint),
            singleLine = false,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        )
        PrimaryButton(stringResource(R.string.save), onClick = { onSave(amount, note) })
        if (onOpenDetails != null) {
            TextButton(onClick = onOpenDetails, modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.open_details),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun AmountPicker(habit: TrackedHabit, log: DayLog, onChange: (Int) -> Unit) {
    SectionCard(spacing = 4.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleButton(
                icon = R.drawable.ic_minus,
                description = stringResource(R.string.decrease),
                onClick = { onChange((log.amount - habit.step).coerceAtLeast(0)) },
                enabled = log.amount > 0,
                containerColor = habit.color.fill()
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${log.amount}", style = MaterialTheme.typography.displaySmall)
                Text(
                    LocalContext.current.amountText(log, habit.unit),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            CircleButton(
                icon = R.drawable.ic_add,
                description = stringResource(R.string.increase),
                onClick = { onChange((log.amount + habit.step).coerceAtMost(MAX_AMOUNT)) },
                containerColor = habit.color.fill()
            )
        }
    }
}

private const val MAX_AMOUNT = 1_000_000
