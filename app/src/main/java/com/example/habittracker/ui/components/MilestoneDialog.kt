package com.example.habittracker.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habittracker.R
import com.example.habittracker.domain.Milestone

/** Жаңа белес ашылғанда шығатын құттықтау. */
data class Celebration(val milestone: Milestone, val habitName: String)

@Composable
fun MilestoneDialog(celebration: Celebration, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(celebration.milestone.emoji, fontSize = 64.sp, lineHeight = 76.sp)
                Text(
                    stringResource(R.string.celebration_title, celebration.milestone.days),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Text(
                stringResource(R.string.milestone_text, celebration.habitName),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { PrimaryButton(stringResource(R.string.great), onClick = onDismiss) }
    )
}
