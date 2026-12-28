package com.example.habittracker.ui.focus

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.R
import com.example.habittracker.data.local.FocusSessionEntity
import com.example.habittracker.data.settings.FocusConfig
import com.example.habittracker.focus.FocusSound
import com.example.habittracker.focus.FocusState
import com.example.habittracker.ui.components.AppTextField
import com.example.habittracker.ui.components.CenteredContent
import com.example.habittracker.ui.components.DayRing
import com.example.habittracker.ui.components.LoadingContent
import com.example.habittracker.ui.components.PrimaryButton
import com.example.habittracker.ui.components.RingSegment
import com.example.habittracker.ui.components.ScreenTitle
import com.example.habittracker.ui.components.SectionCard
import com.example.habittracker.ui.components.SegmentedSwitch
import com.example.habittracker.ui.components.dayAndMonth
import com.example.habittracker.ui.components.rememberNotificationPermission
import com.example.habittracker.ui.theme.tint
import java.time.LocalDate

private val DURATIONS = listOf(5, 10, 15, 25, 30, 45, 60, 90)
private const val MAX_MEMO_LENGTH = 60

@Composable
fun FocusScreen(viewModel: FocusViewModel = viewModel(factory = FocusViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermission()
    val resolver = LocalContext.current.contentResolver

    val soundPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            // Телефон қайта қосылса да файлға рұқсат сақталады.
            runCatching {
                resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.change { it.copy(sound = FocusSound.CUSTOM, customSoundUri = uri.toString()) }
        }
    }

    FocusContent(
        state = state,
        onChange = viewModel::change,
        onPickSound = { soundPicker.launch(arrayOf("audio/*")) },
        onStart = {
            // Таймер рұқсатсыз да жүреді, рұқсат тек аяқталғанын хабарлау үшін керек.
            if (!permission.isGranted && !permission.wasDenied) permission.runWhenGranted { }
            viewModel.start()
        },
        onPause = viewModel::pause,
        onResume = viewModel::resume,
        onStop = viewModel::stop
    )
}

@Composable
fun FocusContent(
    state: FocusUiState,
    onChange: ((FocusConfig) -> FocusConfig) -> Unit,
    onPickSound: () -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    val config = state.config
    if (config == null) {
        LoadingContent()
        return
    }

    CenteredContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ScreenTitle(stringResource(R.string.tab_focus))
            TimerRing(state, config, Modifier.align(Alignment.CenterHorizontally))
            TimerButtons(state.timer.status, onStart, onPause, onResume, onStop)
            // Сессия жүріп тұрғанда баптау жасырылады: экранда таймер ғана қалады.
            if (!state.timer.isActive) {
                TimeSection(config, onChange)
                SoundSection(config, onChange, onPickSound)
                if (state.habits.isNotEmpty()) HabitSection(state, config, onChange)
                MemoField(config, onChange)
                if (state.recent.isNotEmpty()) RecentSessions(state.recent)
            }
        }
    }
}

@Composable
private fun TimerRing(state: FocusUiState, config: FocusConfig, modifier: Modifier = Modifier) {
    val timer = state.timer
    val isIdle = timer.status == FocusState.Status.IDLE
    val seconds = when {
        !isIdle -> timer.shownSeconds
        config.isStopwatch -> 0
        else -> config.minutes * 60
    }
    val color = state.habit?.color?.tint() ?: MaterialTheme.colorScheme.primary
    val fontSize = with(LocalDensity.current) { 54.dp.toSp() }

    Box(modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        DayRing(
            segments = listOf(RingSegment(0, color, timer.progress)),
            strokeWidth = 16.dp,
            animated = true,
            modifier = Modifier.size(240.dp)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "%02d:%02d".format(seconds / 60, seconds % 60),
                style = MaterialTheme.typography.displayMedium
                    .copy(fontSize = fontSize, lineHeight = fontSize)
            )
            Text(
                when (timer.status) {
                    FocusState.Status.FINISHED -> stringResource(R.string.focus_finished)
                    FocusState.Status.PAUSED -> stringResource(R.string.focus_paused)
                    else -> stringResource(R.string.focus_today, state.todayMinutes)
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimerButtons(
    status: FocusState.Status,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    when (status) {
        FocusState.Status.IDLE, FocusState.Status.FINISHED ->
            PrimaryButton(stringResource(R.string.start), onClick = onStart)

        FocusState.Status.RUNNING, FocusState.Status.PAUSED ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                ) {
                    Text(
                        stringResource(R.string.focus_stop),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                val isRunning = status == FocusState.Status.RUNNING
                PrimaryButton(
                    text = stringResource(
                        if (isRunning) R.string.focus_pause else R.string.focus_resume
                    ),
                    onClick = if (isRunning) onPause else onResume,
                    modifier = Modifier.weight(1f)
                )
            }
    }
}

@Composable
private fun Section(@StringRes title: Int, content: @Composable () -> Unit) {
    SectionCard(spacing = 12.dp) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun TimeSection(config: FocusConfig, onChange: ((FocusConfig) -> FocusConfig) -> Unit) {
    Section(R.string.focus_time) {
        SegmentedSwitch(
            labels = listOf(
                stringResource(R.string.focus_countdown),
                stringResource(R.string.focus_stopwatch)
            ),
            selectedIndex = if (config.isStopwatch) 1 else 0,
            onSelect = { index -> onChange { it.copy(isStopwatch = index == 1) } }
        )
        if (!config.isStopwatch) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DURATIONS.forEach { minutes ->
                    ChoiceChip("$minutes", isSelected = minutes == config.minutes) {
                        onChange { it.copy(minutes = minutes) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundSection(
    config: FocusConfig,
    onChange: ((FocusConfig) -> FocusConfig) -> Unit,
    onPickSound: () -> Unit
) {
    Section(R.string.focus_sound) {
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FocusSound.entries.forEach { sound ->
                ChoiceChip(stringResource(sound.label), isSelected = sound == config.sound) {
                    if (sound == FocusSound.CUSTOM) {
                        onPickSound()
                    } else {
                        onChange { it.copy(sound = sound) }
                    }
                }
            }
        }
    }
}

private val FocusSound.label: Int
    get() = when (this) {
        FocusSound.SILENT -> R.string.sound_silent
        FocusSound.RAIN -> R.string.sound_rain
        FocusSound.OCEAN -> R.string.sound_ocean
        FocusSound.WIND -> R.string.sound_wind
        FocusSound.FOREST -> R.string.sound_forest
        FocusSound.FIRE -> R.string.sound_fire
        FocusSound.STORM -> R.string.sound_storm
        FocusSound.NIGHT -> R.string.sound_night
        FocusSound.TICK -> R.string.sound_tick
        FocusSound.CUSTOM -> R.string.sound_custom
    }

@Composable
private fun HabitSection(
    state: FocusUiState,
    config: FocusConfig,
    onChange: ((FocusConfig) -> FocusConfig) -> Unit
) {
    Section(R.string.focus_habit) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChoiceChip(stringResource(R.string.focus_no_habit), isSelected = state.habit == null) {
                onChange { it.copy(habitId = null) }
            }
            state.habits.forEach { habit ->
                ChoiceChip(
                    "${habit.icon.emoji} ${habit.name}",
                    isSelected = habit.id == config.habitId
                ) {
                    onChange { it.copy(habitId = habit.id) }
                }
            }
        }
    }
}

@Composable
private fun MemoField(config: FocusConfig, onChange: ((FocusConfig) -> FocusConfig) -> Unit) {
    // Мәтін жергілікті күйде тұрады: DataStore кешіксе де, курсор секірмейді.
    var memo by rememberSaveable { mutableStateOf(config.memo) }
    AppTextField(
        label = stringResource(R.string.focus_memo),
        value = memo,
        onValueChange = { value ->
            memo = value.take(MAX_MEMO_LENGTH)
            onChange { it.copy(memo = memo) }
        },
        placeholder = stringResource(R.string.focus_memo_hint),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
    )
}

@Composable
private fun ChoiceChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = if (isSelected) colors.onPrimary else colors.onSurface,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) colors.primary else colors.surfaceVariant)
            .selectable(isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
    )
}

@Composable
private fun RecentSessions(sessions: List<FocusSessionEntity>) {
    Section(R.string.focus_recent) {
        sessions.forEach { session ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val title = listOfNotNull(
                    session.memo.ifEmpty { null },
                    session.habitName
                ).joinToString(" · ").ifEmpty { stringResource(R.string.tab_focus) }
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        dayAndMonth(LocalDate.parse(session.date)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    stringResource(R.string.minutes_count, session.minutes),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
