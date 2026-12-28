package com.example.habittracker.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.habittracker.HabitApp
import com.example.habittracker.R

/** Хабарлама рұқсаты: баптау, әдет формасы және фокус экраны бірдей қолданады. */
class NotificationPermission(isGranted: Boolean) {
    var isGranted by mutableStateOf(isGranted)
        internal set
    var wasDenied by mutableStateOf(false)
        internal set
    internal var ask: () -> Unit = {}
    internal var onGranted: () -> Unit = {}

    /** Рұқсат бар болса бірден, жоқ болса сұрап алып орындайды. */
    fun runWhenGranted(action: () -> Unit) {
        if (isGranted) {
            action()
        } else {
            onGranted = action
            ask()
        }
    }
}

@Composable
fun rememberNotificationPermission(): NotificationPermission {
    val context = LocalContext.current
    val helper = (context.applicationContext as HabitApp).container.notificationHelper
    val permission = remember { NotificationPermission(helper.canNotify()) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        permission.isGranted = helper.canNotify()
        permission.wasDenied = !permission.isGranted
        if (permission.isGranted) permission.onGranted()
    }
    permission.ask = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permission.wasDenied = true
        }
    }
    // Пайдаланушы рұқсатты телефон баптауынан өзгертіп оралуы мүмкін.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { permission.isGranted = helper.canNotify() }
    return permission
}

@Composable
fun PermissionWarning() {
    val context = LocalContext.current
    Text(
        stringResource(R.string.permission_denied),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error
    )
    TextButton(onClick = { openNotificationSettings(context) }) {
        Text(stringResource(R.string.open_settings))
    }
}

private fun openNotificationSettings(context: Context) = context.startActivity(
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
)
