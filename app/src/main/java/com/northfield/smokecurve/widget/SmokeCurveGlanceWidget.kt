package com.northfield.smokecurve.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.smokecurve.MainActivity
import com.northfield.smokecurve.R
import com.northfield.smokecurve.data.local.PreferencesStore
import com.northfield.smokecurve.domain.CookTimelineEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmokeCurveGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = PreferencesStore(context).getSnapshot()
        val plan = CookTimelineEngine.calculate(snapshot.activePlan)
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val serveTime = timeFmt.format(Date(plan.serveMillis))
        val wrapTime = timeFmt.format(Date(plan.wrapMillis))
        val cutLabel = plan.input.cut.name.replace('_', ' ')
        val stageLabel = snapshot.activeStage.name.replace('_', ' ')
        val etaText = context.getString(R.string.widget_eta_fmt, serveTime)
        val wrapText = context.getString(R.string.widget_wrap_fmt, wrapTime)

        provideContent {
            GlanceTheme {
                WidgetContent(
                    appName = context.getString(R.string.app_name),
                    cutLabel = cutLabel,
                    stageLabel = stageLabel,
                    pitTempLabel = "${plan.input.pitTempF}°F",
                    etaText = etaText,
                    wrapText = wrapText,
                )
            }
        }
    }
}

@Composable
private fun WidgetContent(
    appName: String,
    cutLabel: String,
    stageLabel: String,
    pitTempLabel: String,
    etaText: String,
    wrapText: String,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = appName,
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = pitTempLabel,
                style = TextStyle(
                    color = GlanceTheme.colors.secondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = etaText,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = "$cutLabel • $stageLabel",
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 12.sp,
            ),
        )
        Text(
            text = wrapText,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

class SmokeCurveGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmokeCurveGlanceWidget()
}
