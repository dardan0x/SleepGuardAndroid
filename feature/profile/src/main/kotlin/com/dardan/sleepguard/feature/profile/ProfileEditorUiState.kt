package com.dardan.sleepguard.feature.profile

import com.dardan.sleepguard.core.domain.profile.SleepProfile

/**
 * The profile editor: loading, then the page shown with the profile and what the text fields
 * hold. [closed] is due once the editor is done (Close, or Save once stored): the route leaves.
 */
public data class ProfileEditorUiState(
    val content: Content,
    val alert: ProfileEditorAlert? = null,
    val closed: Boolean = false
) {
    public sealed interface Content {
        public data object Loading : Content

        public data class Editing(val page: ProfilePage, val profile: SleepProfile, val texts: ProfileTexts) :
            Content
    }
}

/** The editor's four pages, in order (iOS's). */
public enum class ProfilePage {
    YOU,
    GOALS,
    HABITS,
    PERSONAL;

    public val isFirst: Boolean get() = this == entries.first()
    public val isLast: Boolean get() = this == entries.last()
}

public enum class ProfileEditorAlert {
    /** A change, or Save, wasn't stored. */
    SAVE_FAILED
}
