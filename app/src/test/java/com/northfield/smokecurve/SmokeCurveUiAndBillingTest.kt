package com.northfield.smokecurve

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.northfield.smokecurve.data.billing.BillingState
import com.northfield.smokecurve.data.local.PrefToggle
import com.northfield.smokecurve.ui.SmokeCurveRoot
import com.northfield.smokecurve.ui.SmokeCurveViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h915dp")
class SmokeCurveUiAndBillingTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `cold start renders thermal curve, updates pit temp, and navigates tabs`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = SmokeCurveViewModel(app)

        composeRule.setContent {
            SmokeCurveRoot(viewModel = vm)
        }

        composeRule.onNodeWithTag("txt_serve_eta").assertIsDisplayed()
        composeRule.onNodeWithTag("thermal_curve_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_pit_temp_value").performScrollTo().assertTextContains("250°F")

        composeRule.onNodeWithTag("btn_pit_temp_plus").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_pit_temp_value").performScrollTo().assertTextContains("255°F")

        composeRule.onNodeWithTag("tab_cure").performClick()
        composeRule.onNodeWithTag("txt_cure_powder_grams").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("txt_cure_safety_status").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("tab_wood_ai").performClick()
        composeRule.onNodeWithTag("btn_ai_unlock_pro").performScrollTo().performClick()
        composeRule.onNodeWithTag("sheet_paywall_root").assertIsDisplayed()
    }

    @Test
    fun `debug pro preview unlocks bark ai offline advisor`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = SmokeCurveViewModel(app)
        vm.setPreferenceToggle(PrefToggle.DEBUG_PRO_PREVIEW, true)

        composeRule.setContent {
            SmokeCurveRoot(viewModel = vm)
        }

        composeRule.onNodeWithTag("tab_wood_ai").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            ShadowLooper.idleMainLooper()
            vm.uiState.value.billingState.isProUnlocked
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_run_ai_analysis").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            vm.uiState.value.aiAdvice != null
        }
        composeRule.onNodeWithTag("card_ai_result").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `pending purchase never grants pro entitlement`() {
        val pendingOnly = BillingState(
            hasActiveSub = false,
            hasLifetime = false,
            hasPendingPurchase = true,
            debugPreviewEnabled = false,
        )
        assertFalse(pendingOnly.isProUnlocked)

        val lifetime = BillingState(hasLifetime = true)
        assertTrue(lifetime.isProUnlocked)
    }
}
