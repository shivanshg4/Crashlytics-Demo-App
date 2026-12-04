package com.shivansh.crashlytics_demo_app.ui
import androidx.lifecycle.ViewModel
import com.shivansh.crashlytics_demo_app.crash.CrashReporter

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(
    private val crashReporter: CrashReporter = CrashReporter()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Exception is not caught, so the app crashes (fatal)
    fun triggerFatal() {
        crashReporter.addContext(action = "fatal_crash", isFatal = true)
        readUserNameLength()
    }

    // Exception is caught and sent to Crashlytics, app keeps running (non-fatal)
    fun triggerNonFatal() {
        crashReporter.addContext(action = "non_fatal_exception", isFatal = false)
        try {
            readCartSize()
        } catch (e: NullPointerException) {
            crashReporter.recordNonFatal(e)
            onNonFatalReported("NullPointerException")
        }
    }

    // Extra: user typed text where a number was expected
    fun triggerNumberFormat() {
        crashReporter.addContext(action = "number_format_exception", isFatal = false)
        try {
            parseAge("abc")
        } catch (e: NumberFormatException) {
            crashReporter.recordNonFatal(e)
            onNonFatalReported("NumberFormatException")
        }
    }

    // Extra: code asked for an item from an empty list
    fun triggerIndexOutOfBounds() {
        crashReporter.addContext(action = "index_out_of_bounds", isFatal = false)
        try {
            getFirstOrder(emptyList())
        } catch (e: IndexOutOfBoundsException) {
            crashReporter.recordNonFatal(e)
            onNonFatalReported("IndexOutOfBoundsException")
        }
    }

    private fun onNonFatalReported(exceptionName: String) {
        _uiState.update {
            it.copy(
                status = "$exceptionName reported to Crashlytics as non-fatal",
                nonFatalCount = it.nonFatalCount + 1,
                lastReportedAt = crashReporter.currentTime()
            )
        }
    }

    // Null user name -> NullPointerException
    private fun readUserNameLength(): Int {
        val userName: String? = null
        return userName!!.length
    }

    // Null cart -> NullPointerException
    private fun readCartSize(): Int {
        val cartItems: List<String>? = null
        return cartItems!!.size
    }

    // "abc" is not a number -> NumberFormatException
    private fun parseAge(input: String): Int = input.toInt()

    // Empty list has no first item -> IndexOutOfBoundsException
    private fun getFirstOrder(orders: List<String>): String = orders[0]
}