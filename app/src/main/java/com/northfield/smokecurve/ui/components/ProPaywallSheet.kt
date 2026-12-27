package com.northfield.smokecurve.ui.components

import android.app.Activity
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
import com.northfield.smokecurve.BuildConfig
import com.northfield.smokecurve.R
import com.northfield.smokecurve.data.billing.BillingState
import com.northfield.smokecurve.data.billing.ProProduct
import com.northfield.smokecurve.ui.theme.TabularTelemetryStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    billingState: BillingState,
    debugPreviewEnabled: Boolean,
    onSelectProduct: (Activity, ProProduct) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPreview: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_paywall_root")
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            billingState.statusMessage?.let { status ->
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            PlanOptionCard(
                title = stringResource(R.string.paywall_yearly),
                price = billingState.productPrices[ProProduct.YEARLY.productId]
                    ?: ProProduct.YEARLY.fallbackPrice,
                highlighted = true,
                buttonTag = "btn_buy_yearly",
                onClick = { activity?.let { onSelectProduct(it, ProProduct.YEARLY) } },
            )
            PlanOptionCard(
                title = stringResource(R.string.paywall_monthly),
                price = billingState.productPrices[ProProduct.MONTHLY.productId]
                    ?: ProProduct.MONTHLY.fallbackPrice,
                highlighted = false,
                buttonTag = "btn_buy_monthly",
                onClick = { activity?.let { onSelectProduct(it, ProProduct.MONTHLY) } },
            )
            PlanOptionCard(
                title = stringResource(R.string.paywall_lifetime),
                price = billingState.productPrices[ProProduct.LIFETIME.productId]
                    ?: ProProduct.LIFETIME.fallbackPrice,
                highlighted = false,
                buttonTag = "btn_buy_lifetime",
                onClick = { activity?.let { onSelectProduct(it, ProProduct.LIFETIME) } },
            )

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_restore_purchases"),
            ) {
                Text(text = stringResource(R.string.paywall_restore))
            }

            if (BuildConfig.DEBUG) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.paywall_debug_preview),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = debugPreviewEnabled,
                            onCheckedChange = onToggleDebugPreview,
                            modifier = Modifier.testTag("switch_debug_pro_preview"),
                        )
                    }
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("btn_close_paywall"),
            ) {
                Text(text = stringResource(R.string.btn_close))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    highlighted: Boolean,
    buttonTag: String,
    onClick: () -> Unit,
) {
    val borderColor = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = price,
                    style = TabularTelemetryStyle.copy(
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Button(
                onClick = onClick,
                modifier = Modifier.testTag(buttonTag),
            ) {
                Text(text = price)
            }
        }
    }
}
