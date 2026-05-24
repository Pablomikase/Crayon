package com.pdaa.crayon.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.pdaa.crayon.common.theme.CrayonIconSizes
import com.pdaa.crayon.common.theme.CrayonShapes
import com.pdaa.crayon.common.theme.CrayonSpacing
import timber.log.Timber

private const val PREFS_NAME = "notification_prefs"
private const val KEY_PERMISSION_ASKED = "permission_asked"

@Composable
fun NotificationPermissionRequest() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current

    val alreadyGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED

    if (alreadyGranted) return

    val alreadyAsked = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_PERMISSION_ASKED, false)

    if (alreadyAsked) return

    var showDialog by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        Timber.d("POST_NOTIFICATIONS permission granted: $granted")
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PERMISSION_ASKED, true)
            .apply()
    }

    LaunchedEffect(Unit) {
        showDialog = true
    }

    if (showDialog) {
        NotificationRationaleDialog(
            onAccept = {
                showDialog = false
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            onDismiss = {
                showDialog = false
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_PERMISSION_ASKED, true)
                    .apply()
            },
        )
    }
}

@Composable
private fun NotificationRationaleDialog(onAccept: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = CrayonShapes.dialogCard,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(CrayonSpacing.lg)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "\uD83D\uDD14\u2728",
                    fontSize = CrayonIconSizes.medium,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(CrayonSpacing.md))

                Text(
                    text = "\uD83C\uDFA8\uD83C\uDF1F\uD83D\uDD8D\uFE0F\uD83E\uDD81\uD83D\uDC31\uD83C\uDF08",
                    fontSize = CrayonIconSizes.headline,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(CrayonSpacing.lg))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text(
                            text = "\uD83D\uDE45",
                            fontSize = CrayonIconSizes.chip,
                        )
                    }

                    Spacer(modifier = Modifier.width(CrayonSpacing.md))

                    Button(onClick = onAccept) {
                        Text(
                            text = "\uD83D\uDE4B\u2728",
                            fontSize = CrayonIconSizes.chip,
                        )
                    }
                }
            }
        }
    }
}
