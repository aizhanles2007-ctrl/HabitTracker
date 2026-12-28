package com.example.habittracker.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import com.example.habittracker.ui.theme.fill
import com.example.habittracker.ui.theme.onTint
import com.example.habittracker.ui.theme.tint

/** Барлық тізімге ортақ карточка. Прогресс артқан сайын әдет түсі солдан оңға қарай толады. */
@Composable
fun HabitCard(
    name: String,
    subtitle: String,
    color: HabitColor,
    icon: HabitIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float = 0f,
    trailing: @Composable () -> Unit
) {
    val surface = MaterialTheme.colorScheme.surface
    val fill = color.fill()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shownProgress by animateFloatAsState(progress, tween(durationMillis = 450), label = "fill")

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = fill.copy(alpha = 0.28f).compositeOver(surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .drawBehind {
                    val width = size.width * shownProgress
                    drawRect(
                        color = fill,
                        topLeft = Offset(if (isRtl) size.width - width else 0f, 0f),
                        size = size.copy(width = width)
                    )
                }
                .padding(start = 12.dp, top = 12.dp, end = 6.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HabitIconTile(icon, containerColor = surface.copy(alpha = 0.75f))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            trailing()
        }
    }
}

/** Жай әдеттің белгісі. */
@Composable
fun CheckCircle(
    isChecked: Boolean,
    color: Color,
    description: String,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .toggleable(value = isChecked, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
                .border(2.dp, color, CircleShape)
        )
        DoneBadge(isChecked, color)
    }
}

/** Өлшенетін әдеттің батырмасы: мақсатқа жеткенше «+», жеткен соң белгі. */
@Composable
fun StepButton(
    isDone: Boolean,
    color: Color,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_add),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        DoneBadge(isDone, color)
    }
}

@Composable
private fun DoneBadge(isVisible: Boolean, color: Color) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "check"
    )
    Box(
        modifier = Modifier
            .size(32.dp)
            .scale(scale)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.ic_check),
            contentDescription = null,
            tint = onTint,
            modifier = Modifier.size(20.dp)
        )
    }
}
