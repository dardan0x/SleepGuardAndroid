package com.dardan.sleepguard.feature.update

/** The update gate over the app (iOS's `UpdateGateView`). */
public sealed interface UpdateGateUiState {
    /** The app is current, or the recommended update was put off. */
    public data object Hidden : UpdateGateUiState

    /** Below the recommended version: Update Now or Not Now. */
    public data class Recommended(val version: String) : UpdateGateUiState

    /** Below the minimum version: Update Now, and nothing else. */
    public data object Required : UpdateGateUiState
}
