package com.dardan.sleepguard.feature.briefing

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/**
 * The morning briefing over the app, as a sheet, when one is due; nothing otherwise. Swiping it
 * away closes it like Close does.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun BriefingRoute(viewModel: BriefingViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val showing = state as? BriefingUiState.Showing ?: return
    ModalBottomSheet(
        onDismissRequest = viewModel::onClose,
        // Opens fully; no half-open stop, like the app's other sheets.
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = SleepGuardTheme.palette.bgPrimary
    ) {
        BriefingScreen(showing, viewModel::onChip, viewModel::onClose)
    }
}
