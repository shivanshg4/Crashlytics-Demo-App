package com.shivansh.crashlytics_demo_app

import androidx.lifecycle.ViewModel
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainViewModel : ViewModel() {

    private val crashlytics = FirebaseCrashlytics.getInstance()

    private val _status = MutableStateFlow("Ready")
    val status: StateFlow<String> = _status

    fun generateFatalCrash() {
        crashlytics.log("Fatal crash button clicked")
        crashlytics.setCustomKey("screen", "MainScreen")
        crashlytics.setCustomKey("action", "fatal_crash")

        val name: String? = null
        name!!.length
    }

    fun generateNonFatalException() {
        crashlytics.log("Non-fatal button clicked")
        crashlytics.setCustomKey("screen", "MainScreen")
        crashlytics.setCustomKey("action", "non_fatal")

        try {
            val name: String? = null
            name!!.length
        } catch (e: NullPointerException) {
            crashlytics.recordException(e)
            _status.value = "Non-fatal exception reported"
        }
    }
}