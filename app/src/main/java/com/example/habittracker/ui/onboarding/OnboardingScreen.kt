package com.example.habittracker.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.data.settings.UserSettings
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.ui.components.AppTextField
import com.example.habittracker.ui.components.DayRing
import com.example.habittracker.ui.components.PrimaryButton
import com.example.habittracker.ui.components.RingSegment
import com.example.habittracker.ui.theme.tint
import kotlinx.coroutines.delay

/** Бір ғана экран: идеяны көрсетеді және есімді сұрайды. Есім міндетті емес. */
@Composable
fun OnboardingScreen(onStart: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .clipToBounds(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Шеңбер экранның жоғарғы бөлігін алады, мәтін оның астынан басталады.
        val ringBottom = (maxHeight * 0.42f).coerceAtLeast(230.dp)
        IntroRing(Modifier.offset(x = 80.dp, y = ringBottom - RING_SIZE))
        BoxWithConstraints(
            Modifier
                .systemBarsPadding()
                .imePadding()
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(start = 24.dp, top = ringBottom, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom)
            ) {
                Text(
                    stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    stringResource(R.string.onboarding_text),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AppTextField(
                    label = stringResource(R.string.onboarding_name),
                    value = name,
                    onValueChange = { name = it.take(UserSettings.MAX_NAME_LENGTH) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onStart(name) })
                )
                PrimaryButton(stringResource(R.string.start), onClick = { onStart(name) })
            }
        }
    }
}

/** Бөліктер бірінен соң бірі боялып, қолданба идеясын сөзсіз түсіндіреді. */
@Composable
private fun IntroRing(modifier: Modifier) {
    val colors = HabitColor.entries.take(5)
    var filled by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (filled < colors.size) {
            delay(260)
            filled++
        }
    }
    DayRing(
        segments = colors.mapIndexed { index, color ->
            RingSegment(index.toLong(), color.tint(), if (index < filled) 1f else 0f)
        },
        strokeWidth = 56.dp,
        animated = true,
        modifier = modifier.requiredSize(RING_SIZE)
    )
}

private val RING_SIZE = 500.dp
