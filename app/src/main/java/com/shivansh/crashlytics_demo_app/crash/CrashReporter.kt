package com.shivansh.crashlytics_demo_app.crash

import com.google.firebase.crashlytics.FirebaseCrashlytics
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CrashReporter(
    private val crashlytics: FirebaseCrashlytics = FirebaseCrashlytics.getInstance()
) {

    init {
        crashlytics.setUserId("demo_user_001")
    }

    // Adds keys and a log line so the report shows where and why it happened
    fun addContext(action: String, isFatal: Boolean) {
        crashlytics.setCustomKey("screen", "MainScreen")
        crashlytics.setCustomKey("action", action)
        crashlytics.setCustomKey("is_fatal", isFatal)
        crashlytics.setCustomKey("triggered_at", currentTime())
        crashlytics.log("Action: $action (fatal=$isFatal)")
    }

    fun recordNonFatal(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }

    fun currentTime(): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date())
}