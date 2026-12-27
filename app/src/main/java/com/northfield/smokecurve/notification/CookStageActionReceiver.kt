package com.northfield.smokecurve.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import com.northfield.smokecurve.data.local.CookSessionEntity
import com.northfield.smokecurve.data.local.PreferencesStore
import com.northfield.smokecurve.data.local.ProbeLogEntity
import com.northfield.smokecurve.data.local.SmokeCurveDatabase
import com.northfield.smokecurve.domain.CookStage
import com.northfield.smokecurve.domain.CookTimelineEngine
import com.northfield.smokecurve.widget.SmokeCurveGlanceWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

class CookStageActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesStore(appContext)
                val snapshot = prefs.getSnapshot()
                val plan = CookTimelineEngine.calculate(snapshot.activePlan)
                var nextStage = snapshot.activeStage

                when (action) {
                    CookNotificationManager.ACTION_WRAP_NOW -> {
                        nextStage = CookStage.WRAPPED
                        prefs.updateActiveStage(nextStage)
                    }
                    CookNotificationManager.ACTION_START_REST -> {
                        nextStage = CookStage.RESTING
                        prefs.updateActiveStage(nextStage)
                    }
                    CookNotificationManager.ACTION_LOG_PROBE -> {
                        val db = SmokeCurveDatabase.getInstance(appContext)
                        val now = System.currentTimeMillis()
                        db.cookSessionDao().upsert(
                            CookSessionEntity(
                                cookId = snapshot.activeCookId,
                                title = "${snapshot.activePlan.cut.name.replace('_', ' ')} " +
                                    "${snapshot.activePlan.weightLbs}lb",
                                cutName = snapshot.activePlan.cut.name,
                                weightLbs = snapshot.activePlan.weightLbs,
                                pitTempF = snapshot.activePlan.pitTempF,
                                wrapTempF = snapshot.activePlan.wrapTempF,
                                wrapMethod = snapshot.activePlan.wrapMethod.name,
                                pitType = snapshot.activePlan.pitType.name,
                                restMinutes = snapshot.activePlan.restMinutes,
                                serveEpochMillis = snapshot.activePlan.serveEpochMillis,
                                currentStage = nextStage.name,
                                updatedAtMillis = now,
                            ),
                        )
                        db.probeLogDao().upsert(
                            ProbeLogEntity(
                                logId = UUID.randomUUID().toString(),
                                cookId = snapshot.activeCookId,
                                elapsedMinutes = plan.preStallMinutes,
                                internalTempF = snapshot.activePlan.wrapTempF.toDouble(),
                                pitTempF = snapshot.activePlan.pitTempF.toDouble(),
                                note = "Notification quick probe check",
                                recordedAtMillis = now,
                            ),
                        )
                    }
                }

                if (snapshot.liveNotificationEnabled) {
                    CookNotificationManager.showOrUpdate(appContext, plan, nextStage)
                }
                SmokeCurveGlanceWidget().updateAll(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
