package com.northfield.smokecurve

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.smokecurve.ui.InstrumentTab
import com.northfield.smokecurve.ui.SmokeCurveRoot
import com.northfield.smokecurve.ui.SmokeCurveViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SmokeCurveViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleShortcutIntent(intent)
        setContent {
            SmokeCurveRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.reconcileBillingOnResume()
    }

    private fun handleShortcutIntent(intent: Intent?) {
        val data = intent?.data?.toString() ?: return
        when {
            data.endsWith("cure") -> viewModel.selectTab(InstrumentTab.CURE_LAB)
            data.endsWith("timeline") -> viewModel.selectTab(InstrumentTab.TIMELINE)
        }
    }
}
