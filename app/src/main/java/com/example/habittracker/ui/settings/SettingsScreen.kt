package com.example.habittracker.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.data.settings.ReminderConfig
import com.example.habittracker.data.settings.ThemeMode
import com.example.habittracker.data.settings.UserPreferences
import com.example.habittracker.data.settings.UserSettings
import com.example.habittracker.ui.components.AppTextField
import com.example.habittracker.ui.components.BackHeader
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.PermissionWarning
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.components.TimeDialog
import com.example.habittracker.ui.components.rememberNotificationPermission
import com.example.habittracker.ui.theme.Ink
import com.example.habittracker.ui.theme.Night
import com.example.habittracker.ui.theme.Blush
import java.time.LocalTime

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permission = rememberNotificationPermission()

    SettingsContent(
        config = config,
        user = user,
        version = remember {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        },
        showPermissionWarning =
            !permission.isGranted && (permission.wasDenied || config?.enabled == true),
        onBack = onBack,
        onNameChange = viewModel::setName,
        onThemeChange = viewModel::setTheme,
        onEnabledChange = { enabled ->
            if (enabled) {
                permission.runWhenGranted { viewModel.setEnabled(true) }
            } else {
                viewModel.setEnabled(false)
            }
        },
        onTimeChange = viewModel::setTime,
        onTest = viewModel::sendTestReminder
    )
}

@Composable
fun SettingsContent(
    config: ReminderConfig?,
    user: UserPreferences?,
    version: String,
    showPermissionWarning: Boolean,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onTest: () -> Unit
) {
    var showNameDialog by rememberSaveable { mutableStateOf(false) }
    var showTimeDialog by rememberSaveable { mutableStateOf(false) }

    if (config == null || user == null) {
        LoadingContent()
        return
    }

    CenteredContent(Modifier.systemBarsPadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BackHeader(stringResource(R.string.settings_title), onBack)
            SettingsCard {
                SettingsRow(
                    title = stringResource(R.string.your_name),
                    value = user.name.ifEmpty { stringResource(R.string.not_set) },
                    onClick = { showNameDialog = true }
                )
            }

            SectionTitle(stringResource(R.string.section_reminder))
            SettingsCard {
                ReminderSwitch(config.enabled, onEnabledChange)
                if (showPermissionWarning) PermissionWarning()
                if (config.enabled) {
                    Divider()
                    SettingsRow(
                        title = stringResource(R.string.reminder_time),
                        value = config.time.toString(),
                        onClick = { showTimeDialog = true }
                    )
                    Divider()
                    SettingsRow(
                        title = stringResource(R.string.reminder_test),
                        value = stringResource(R.string.send),
                        onClick = onTest
                    )
                }
            }

            SectionTitle(stringResource(R.string.section_theme))
            ThemePicker(user.theme, onThemeChange)

            SectionTitle(stringResource(R.string.section_about))
            AboutCard(version)
        }
    }

    if (showNameDialog) {
        NameDialog(
            initial = user.name,
            onDismiss = { showNameDialog = false },
            onConfirm = { name ->
                showNameDialog = false
                onNameChange(name)
            }
        )
    }
    if (showTimeDialog) {
        TimeDialog(
            initial = config.time,
            onDismiss = { showTimeDialog = false },
            onConfirm = { time ->
                showTimeDialog = false
                onTimeChange(time)
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .padding(top = 6.dp)
            .semantics { heading() }
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    SectionCard(contentPadding = PaddingValues(vertical = 4.dp), spacing = 0.dp) {
        Column(Modifier.padding(horizontal = 18.dp)) { content() }
    }
}

@Composable
private fun Divider() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

@Composable
private fun SettingsRow(title: String, value: String, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
            .heightIn(min = 60.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            value,
            style = MaterialTheme.typography.labelLarge,
            color = if (onClick == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Composable
private fun ReminderSwitch(isEnabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isEnabled, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.reminder_text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = isEnabled, onCheckedChange = null)
    }
}

@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Row(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemeMode.entries.forEach { mode ->
            val brush = when (mode) {
                // Екі тақырып бір карточкада: жүйе қайсысын қосса, сол қолданылады.
                ThemeMode.SYSTEM -> Brush.linearGradient(
                    0.5f to Blush,
                    0.5f to Color(0xFFE0A9BC),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
                ThemeMode.LIGHT -> SolidColor(Blush)
                ThemeMode.DARK -> SolidColor(Night)
            }
            val label = when (mode) {
                ThemeMode.SYSTEM -> R.string.theme_system
                ThemeMode.LIGHT -> R.string.theme_light
                ThemeMode.DARK -> R.string.theme_dark
            }
            val colors = MaterialTheme.colorScheme
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 88.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(brush)
                    .border(
                        width = if (mode == selected) 3.dp else 1.dp,
                        color = if (mode == selected) colors.primary else colors.outlineVariant,
                        shape = MaterialTheme.shapes.medium
                    )
                    .selectable(
                        selected = mode == selected,
                        role = Role.RadioButton,
                        onClick = { onSelect(mode) }
                    )
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 10.sp,
                        maxFontSize = MaterialTheme.typography.labelMedium.fontSize
                    ),
                    color = if (mode == ThemeMode.DARK) Color.White else Ink
                )
            }
        }
    }
}

@Composable
private fun AboutCard(version: String) {
    val uriHandler = LocalUriHandler.current
    SettingsCard {
        SettingsRow(stringResource(R.string.version), version)
        Divider()
        SettingsRow(
            title = stringResource(R.string.quotes),
            value = stringResource(R.string.quotes_provider),
            // Браузер жоқ телефонда openUri қате береді, қолданба құламауы керек.
            onClick = { runCatching { uriHandler.openUri("https://zenquotes.io/") } }
        )
    }
}

@Composable
private fun NameDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.your_name)) },
        text = {
            AppTextField(
                label = stringResource(R.string.onboarding_name),
                value = name,
                onValueChange = { name = it.take(UserSettings.MAX_NAME_LENGTH) }
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
