package com.dardan.sleepguard.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.feature.profile.ProfileEditorUiState.Content
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The profile editor, as on iOS: four pages with Skip, Continue and Back; each change is stored
 * as it is made, so Close (or swiping the sheet away) keeps it. Save Profile also marks the
 * profile completed, then closes. A write that fails is an alert.
 */
public class ProfileEditorViewModel(
    // Plain reads and writes: the ports themselves (domain-layer.md).
    private val profiles: ProfileStore,
    private val preferences: PreferencesStore
) : ViewModel() {
    private val state = MutableStateFlow(ProfileEditorUiState(Content.Loading))
    public val uiState: StateFlow<ProfileEditorUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = profiles.observe().first()
            state.update { it.copy(content = Content.Editing(ProfilePage.YOU, profile, ProfileTexts.of(profile))) }
        }
    }

    /** A choice, the bedtime or the hours of sleep. */
    public fun onChanged(change: (SleepProfile) -> SleepProfile) {
        if (!isEditing) return
        edit { it.copy(profile = change(it.profile)) }
        store(change)
    }

    public fun onTextChanged(field: ProfileTextField, text: String) {
        if (!isEditing) return
        edit { it.copy(profile = field.write(text, it.profile), texts = it.texts.with(field, text)) }
        store { field.write(text, it) }
    }

    /** Continue and Skip: both go to the next page (the changes are already kept). */
    public fun onNext(): Unit = edit { it.copy(page = ProfilePage.entries[minOf(it.page.ordinal + 1, LAST)]) }

    public fun onBack(): Unit = edit { it.copy(page = ProfilePage.entries[maxOf(it.page.ordinal - 1, 0)]) }

    public fun onSave() {
        viewModelScope.launch {
            suspendRunCatching { preferences.update { it.copy(hasCompletedProfile = true) } }
                .onSuccess { state.update { it.copy(closed = true) } }
                .onFailure { state.update { it.copy(alert = ProfileEditorAlert.SAVE_FAILED) } }
        }
    }

    public fun onClose() {
        state.update { it.copy(closed = true) }
    }

    public fun onAlertDismissed() {
        state.update { it.copy(alert = null) }
    }

    private val isEditing: Boolean get() = state.value.content is Content.Editing

    private fun edit(change: (Content.Editing) -> Content.Editing) = state.update {
        val editing = it.content as? Content.Editing ?: return@update it
        it.copy(content = change(editing))
    }

    private fun store(change: (SleepProfile) -> SleepProfile) {
        viewModelScope.launch {
            suspendRunCatching { profiles.update(change) }
                .onFailure { state.update { it.copy(alert = ProfileEditorAlert.SAVE_FAILED) } }
        }
    }

    private companion object {
        val LAST = ProfilePage.entries.lastIndex
    }
}
