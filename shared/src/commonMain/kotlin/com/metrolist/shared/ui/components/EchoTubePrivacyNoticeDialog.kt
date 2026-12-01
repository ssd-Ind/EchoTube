@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.privacy_notice_body
import com.metrolist.shared.generated.resources.privacy_notice_title
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

/** Displays EchoTube's local-only privacy and YouTube Music data handling notice. */
@Composable
fun EchoTubePrivacyNoticeDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(MetrolistIcons.Outlined.Security, contentDescription = null) },
        title = { Text(stringResource(Res.string.privacy_notice_title)) },
        text = { Text(stringResource(Res.string.privacy_notice_body)) },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.close))
            }
        },
    )
}
