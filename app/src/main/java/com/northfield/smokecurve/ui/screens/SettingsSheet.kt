package com.northfield.smokecurve.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.smokecurve.R
import com.northfield.smokecurve.data.local.AppPreferences
import com.northfield.smokecurve.data.remote.CloudAuthState

private const val PRIVACY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSheet(
    preferences: AppPreferences,
    cloudAuthState: CloudAuthState,
    onToggleCelsius: (Boolean) -> Unit,
    onToggleMetric: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_settings_root")
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            SettingSwitchRow(
                label = stringResource(R.string.settings_celsius),
                checked = preferences.useCelsius,
                testTag = "switch_celsius",
                onCheckedChange = onToggleCelsius,
            )
            SettingSwitchRow(
                label = stringResource(R.string.settings_metric),
                checked = preferences.useMetricWeight,
                testTag = "switch_metric",
                onCheckedChange = onToggleMetric,
            )
            SettingSwitchRow(
                label = stringResource(R.string.settings_dynamic_color),
                checked = preferences.useDynamicColor,
                testTag = "switch_dynamic_color",
                onCheckedChange = onToggleDynamicColor,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_cloud_section),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val accountLabel = cloudAuthState.email
                        ?: cloudAuthState.displayName
                        ?: cloudAuthState.statusMessage
                        ?: stringResource(R.string.settings_signed_out)
                    Text(
                        text = accountLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (cloudAuthState.uid == null) {
                            Button(
                                onClick = { activity?.let { onGoogleSignIn(it) } },
                                modifier = Modifier.testTag("btn_google_signin"),
                            ) {
                                Text(stringResource(R.string.settings_sign_in_google))
                            }
                        } else {
                            OutlinedButton(onClick = onSignOut) {
                                Text(stringResource(R.string.settings_sign_out))
                            }
                        }
                        OutlinedButton(
                            onClick = onSyncNow,
                            enabled = !cloudAuthState.isSyncing,
                            modifier = Modifier.testTag("btn_cloud_sync_now"),
                        ) {
                            Text(stringResource(R.string.settings_sync_now))
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_privacy_policy))
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("btn_close_settings"),
            ) {
                Text(stringResource(R.string.btn_close))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
