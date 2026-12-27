package com.northfield.smokecurve

import android.app.Application
import com.northfield.smokecurve.notification.CookNotificationManager

class SmokeCurveApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CookNotificationManager.ensureChannel(this)
    }
}
