package com.shivansh.crashlytics_demo_app.ui

data class MainUiState(
    val status: String = "Tap a button to generate a test exception.",
    val nonFatalCount: Int = 0,
    val lastReportedAt: String = "NA"
)