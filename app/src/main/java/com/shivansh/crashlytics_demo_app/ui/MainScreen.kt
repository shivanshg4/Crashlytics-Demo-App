package com.shivansh.crashlytics_demo_app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shivansh.crashlytics_demo_app.ui.theme.CrashlyticsDemoAppTheme

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    MainScreenContent(
        state = state,
        onFatalClick = viewModel::triggerFatal,
        onNonFatalClick = viewModel::triggerNonFatal,
        onNumberFormatClick = viewModel::triggerNumberFormat,
        onIndexOutOfBoundsClick = viewModel::triggerIndexOutOfBounds
    )
}

@Composable
fun MainScreenContent(
    state: MainUiState,
    onFatalClick: () -> Unit,
    onNonFatalClick: () -> Unit,
    onNumberFormatClick: () -> Unit,
    onIndexOutOfBoundsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Crashlytics Demo", style = MaterialTheme.typography.headlineSmall)

        Button(modifier = Modifier.fillMaxWidth(), onClick = onFatalClick) {
            Text("Generate Fatal Crash")
        }

        Button(modifier = Modifier.fillMaxWidth(), onClick = onNonFatalClick) {
            Text("Generate Non-Fatal Exception")
        }

        Text("Extra non-fatal scenarios", style = MaterialTheme.typography.titleMedium)

        FilledTonalButton(modifier = Modifier.fillMaxWidth(), onClick = onNumberFormatClick) {
            Text("Invalid number input")
        }

        FilledTonalButton(modifier = Modifier.fillMaxWidth(), onClick = onIndexOutOfBoundsClick) {
            Text("Empty list access")
        }

        Text(state.status)
        Text("Non-fatal reports sent: ${state.nonFatalCount}")
        Text("Last reported at: ${state.lastReportedAt}")
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    CrashlyticsDemoAppTheme{
        MainScreenContent(
            state = MainUiState(),
            onFatalClick = {},
            onNonFatalClick = {},
            onNumberFormatClick = {},
            onIndexOutOfBoundsClick = {}
        )
    }
}