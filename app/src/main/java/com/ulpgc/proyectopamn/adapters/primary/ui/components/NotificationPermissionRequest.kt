package com.ulpgc.proyectopamn.adapters.primary.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.ulpgc.proyectopamn.R

/**
 * Desde Android 13 hay que pedir permiso para enseñar notificaciones.
 *
 * Primero se explica para qué sirve y el usuario decide (regla de oro 7: control del usuario).
 * Se pregunta una sola vez: si dice "Ahora no", no se le vuelve a molestar en cada arranque.
 */
@Composable
fun NotificationPermissionRequest() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var showDialog by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED && !prefs.getBoolean(KEY_ASKED, false)
        )
    }
    // La respuesta la guarda Android; la app no necesita hacer nada con ella.
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    if (!showDialog) return
    val close = {
        showDialog = false
        prefs.edit { putBoolean(KEY_ASKED, true) }
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.notification_permission_title)) },
        text = { Text(stringResource(R.string.notification_permission_message)) },
        confirmButton = {
            TextButton(onClick = {
                close()
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }) { Text(stringResource(R.string.notification_permission_accept)) }
        },
        dismissButton = {
            TextButton(onClick = close) { Text(stringResource(R.string.notification_permission_later)) }
        },
    )
}

private const val PREFS_NAME = "notifications"
private const val KEY_ASKED = "permission_asked"
