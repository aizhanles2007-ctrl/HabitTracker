package com.example.habittracker.ui.edit

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import com.example.habittracker.domain.HabitTemplate
import com.example.habittracker.domain.HabitUnit
import com.example.habittracker.ui.components.AppTextField
import com.example.habittracker.ui.components.BackHeader
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.PermissionWarning
import com.example.habittracker.ui.components.PrimaryButton
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.components.TimeDialog
import com.example.habittracker.ui.components.label
import com.example.habittracker.ui.components.rememberNotificationPermission
import com.example.habittracker.ui.theme.fill
import com.example.habittracker.ui.theme.label
import com.example.habittracker.ui.theme.tint
import java.time.LocalTime

@Composable
fun EditHabitScreen(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: EditHabitViewModel = viewModel(factory = EditHabitViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermission()

    LaunchedEffect(state.result) {
        when (state.result) {
            EditResult.SAVED -> onBack()
            EditResult.DELETED -> onDeleted()
            null -> Unit
        }
    }

    EditHabitContent(
        state = state,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onColorChange = viewModel::onColorChange,
        onIconChange = viewModel::onIconChange,
        onTemplate = viewModel::applyTemplate,
        onUnitChange = viewModel::onUnitChange,
        onGoalChange = viewModel::onGoalChange,
        onStepChange = viewModel::onStepChange,
        showPermissionWarning =
            !permission.isGranted && (permission.wasDenied || state.reminderTime != null),
        onReminderChange = { time ->
            if (time == null) {
                viewModel.onReminderChange(null)
            } else {
                permission.runWhenGranted { viewModel.onReminderChange(time) }
            }
        },
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}

@Composable
fun EditHabitContent(
    state: EditUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onColorChange: (HabitColor) -> Unit,
    onIconChange: (HabitIcon) -> Unit,
    onTemplate: (HabitTemplate, String) -> Unit,
    onUnitChange: (HabitUnit) -> Unit,
    onGoalChange: (String) -> Unit,
    onStepChange: (String) -> Unit,
    showPermissionWarning: Boolean,
    onReminderChange: (LocalTime?) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    if (state.isLoading) {
        LoadingContent()
        return
    }

    CenteredContent(Modifier.systemBarsPadding().imePadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BackHeader(
                title = stringResource(if (state.isNew) R.string.new_habit else R.string.edit_habit),
                onBack = onBack
            )
            if (state.isNew) {
                PickerSection(stringResource(R.string.templates)) { TemplatePicker(onTemplate) }
            }
            AppTextField(
                label = stringResource(R.string.habit_name),
                value = state.name,
                onValueChange = onNameChange,
                error = if (state.showNameError) stringResource(R.string.error_name_empty) else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            AppTextField(
                label = stringResource(R.string.habit_description),
                value = state.description,
                onValueChange = onDescriptionChange,
                singleLine = false,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            PickerSection(stringResource(R.string.habit_goal)) {
                UnitPicker(state.unit, onUnitChange)
                GoalFields(state, onGoalChange, onStepChange)
            }
            PickerSection(stringResource(R.string.section_reminder)) {
                ReminderPicker(state.reminderTime, showPermissionWarning, onReminderChange)
            }
            PickerSection(stringResource(R.string.habit_color)) {
                ColorPicker(state.color, onColorChange)
            }
            PickerSection(stringResource(R.string.habit_icon)) {
                IconPicker(state.icon, state.color, onIconChange)
            }
            PrimaryButton(
                text = stringResource(R.string.save),
                onClick = onSave,
                enabled = !state.isBusy,
                modifier = Modifier.padding(top = 12.dp)
            )
            if (!state.isNew) {
                TextButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !state.isBusy,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(R.string.delete_habit),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        DeleteDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            }
        )
    }
}

@Composable
private fun PickerSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        content()
    }
}

@Composable
private fun TemplatePicker(onSelect: (HabitTemplate, String) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HabitTemplate.entries.forEach { template ->
            val name = stringResource(template.label)
            Surface(
                onClick = { onSelect(template, name) },
                shape = CircleShape,
                color = template.color.fill()
            ) {
                Text(
                    "${template.icon.emoji}  $name",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }
    }
}

private val HabitTemplate.label: Int
    get() = when (this) {
        HabitTemplate.WATER -> R.string.template_water
        HabitTemplate.READING -> R.string.template_reading
        HabitTemplate.YOGA -> R.string.template_yoga
        HabitTemplate.WALK -> R.string.template_walk
        HabitTemplate.RUN -> R.string.template_run
        HabitTemplate.SLEEP -> R.string.template_sleep
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnitPicker(selected: HabitUnit, onSelect: (HabitUnit) -> Unit) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HabitUnit.entries.forEach { unit ->
            val isSelected = unit == selected
            Text(
                stringResource(unit.label),
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) colors.onPrimary else colors.onSurface,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) colors.primary else colors.surface)
                    .selectable(isSelected, role = Role.RadioButton, onClick = { onSelect(unit) })
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun GoalFields(
    state: EditUiState,
    onGoalChange: (String) -> Unit,
    onStepChange: (String) -> Unit
) {
    val keyboard = KeyboardOptions(keyboardType = KeyboardType.Number)
    val unit = stringResource(state.unit.label)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AppTextField(
            label = stringResource(R.string.goal_per_day, unit),
            value = state.goal,
            onValueChange = onGoalChange,
            keyboardOptions = keyboard,
            modifier = Modifier.weight(1f)
        )
        if (state.goal != "1") {
            AppTextField(
                label = stringResource(R.string.goal_step, unit),
                value = state.step,
                onValueChange = onStepChange,
                keyboardOptions = keyboard,
                modifier = Modifier.weight(1f)
            )
        }
    }
    if (state.showGoalError) {
        Text(
            stringResource(R.string.error_goal),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun ReminderPicker(
    time: LocalTime?,
    showWarning: Boolean,
    onChange: (LocalTime?) -> Unit
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    SectionCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp), spacing = 0.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(time != null, role = Role.Switch) { isOn ->
                    onChange(if (isOn) DEFAULT_REMINDER else null)
                }
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.remind_every_day),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Switch(checked = time != null, onCheckedChange = null)
        }
        if (showWarning) PermissionWarning()
        if (time != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { showDialog = true }
                    .padding(vertical = 14.dp)
            ) {
                Text(
                    stringResource(R.string.reminder_time),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "$time",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
    if (showDialog && time != null) {
        TimeDialog(
            initial = time,
            onDismiss = { showDialog = false },
            onConfirm = {
                showDialog = false
                onChange(it)
            }
        )
    }
}

private val DEFAULT_REMINDER = LocalTime.of(9, 0)

@Composable
private fun ColorPicker(selected: HabitColor, onSelect: (HabitColor) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectableGroup()
    ) {
        HabitColor.entries.forEach { color ->
            val description = stringResource(color.label)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .selectable(
                            selected = color == selected,
                            role = Role.RadioButton,
                            onClick = { onSelect(color) }
                        )
                        .semantics { contentDescription = description }
                        .border(
                            width = 2.5.dp,
                            color = if (color == selected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                Color.Transparent
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(30.dp).background(color.tint(), CircleShape))
                }
            }
        }
    }
}

@Composable
private fun IconPicker(selected: HabitIcon, color: HabitColor, onSelect: (HabitIcon) -> Unit) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HabitIcon.entries.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { icon ->
                    val isSelected = icon == selected
                    val description = stringResource(icon.label)
                    val background by animateColorAsState(
                        if (isSelected) color.fill() else MaterialTheme.colorScheme.surface,
                        label = "icon"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(background)
                            .border(
                                width = 2.dp,
                                color = if (isSelected) color.tint() else Color.Transparent,
                                shape = MaterialTheme.shapes.medium
                            )
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = { onSelect(icon) }
                            )
                            .semantics { contentDescription = description },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(icon.emoji, fontSize = 26.sp, lineHeight = 32.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_confirm_title)) },
        text = { Text(stringResource(R.string.delete_confirm_text)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
