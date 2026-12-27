package com.northfield.smokecurve.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.northfield.smokecurve.MainActivity
import com.northfield.smokecurve.R
import com.northfield.smokecurve.domain.CookPlanResult
import com.northfield.smokecurve.domain.CookStage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CookNotificationManager {

    const val CHANNEL_ID = "smokecurve_live_cook"
    const val NOTIFICATION_ID = 5601

    const val ACTION_WRAP_NOW = "com.northfield.smokecurve.ACTION_WRAP_NOW"
    const val ACTION_LOG_PROBE = "com.northfield.smokecurve.ACTION_LOG_PROBE"
    const val ACTION_START_REST = "com.northfield.smokecurve.ACTION_START_REST"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        val perm = Manifest.permission.POST_NOTIFICATIONS
        return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
    }

    fun showOrUpdate(
        context: Context,
        plan: CookPlanResult,
        stage: CookStage,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val serveTime = fmt.format(Date(plan.serveMillis))
        val wrapTime = fmt.format(Date(plan.wrapMillis))

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = context.getString(
            R.string.notif_cook_title,
            plan.input.cut.name.replace('_', ' '),
            serveTime,
        )
        val body = context.getString(
            R.string.notif_cook_body,
            stage.name.replace('_', ' '),
            plan.input.pitTempF,
            wrapTime,
            plan.input.wrapTempF,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_flame)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPending)
            .addAction(
                0,
                context.getString(R.string.notif_action_wrap),
                actionPendingIntent(context, ACTION_WRAP_NOW, 1),
            )
            .addAction(
                0,
                context.getString(R.string.notif_action_probe),
                actionPendingIntent(context, ACTION_LOG_PROBE, 2),
            )
            .addAction(
                0,
                context.getString(R.string.notif_action_rest),
                actionPendingIntent(context, ACTION_START_REST, 3),
            )

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
            } catch (_: SecurityException) {
                // Ignore if notification permission was revoked concurrently.
            }
        }
    }

    fun dismiss(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    private fun actionPendingIntent(
        context: Context,
        action: String,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, CookStageActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
