package com.dardan.sleepguard.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.core.domain.profile.SleepProfile.Alcohol
import com.dardan.sleepguard.core.domain.profile.SleepProfile.BiologicalSex
import com.dardan.sleepguard.core.domain.profile.SleepProfile.Caffeine
import com.dardan.sleepguard.core.domain.profile.SleepProfile.Frequency
import com.dardan.sleepguard.core.domain.profile.SleepProfile.Goal
import com.dardan.sleepguard.core.domain.profile.SleepProfile.Occupation
import com.dardan.sleepguard.core.domain.profile.SleepProfile.Stress
import com.dardan.sleepguard.feature.profile.ProfileEditorUiState.Content

/** The page's title and fields (iOS's four pages). */
@Composable
internal fun ProfilePageContent(editing: Content.Editing, actions: ProfileEditorActions) {
    val profile = editing.profile
    when (editing.page) {
        ProfilePage.YOU -> ProfilePageColumn(stringResource(R.string.profile_step_you), spacing = 20) {
            TextInput(ProfileTextField.FIRST_NAME, R.string.profile_field_first_name, editing, actions)
            TextInput(ProfileTextField.BIRTH_YEAR, R.string.profile_field_birth_year, editing, actions, number = true)
            Choice(R.string.profile_field_biological_sex, SEXES, profile.biologicalSex, actions) {
                copy(biologicalSex = it)
            }
            TextInput(ProfileTextField.HEIGHT, R.string.profile_field_height, editing, actions, number = true)
            TextInput(ProfileTextField.WEIGHT, R.string.profile_field_weight, editing, actions, number = true)
        }

        ProfilePage.GOALS -> ProfilePageColumn(stringResource(R.string.profile_step_goals), spacing = 20) {
            BedtimeField(profile.targetBedtime) { time -> actions.onChanged { it.copy(targetBedtime = time) } }
            SleepHoursField(profile.targetSleepHours) { hours ->
                actions.onChanged { it.copy(targetSleepHours = hours) }
            }
            Choice(R.string.profile_field_primary_goal, GOALS, profile.goal, actions) { copy(goal = it) }
        }

        ProfilePage.HABITS -> ProfilePageColumn(stringResource(R.string.profile_step_habits), spacing = 24) {
            Choice(R.string.profile_field_caffeine, CAFFEINE, profile.caffeine, actions) { copy(caffeine = it) }
            Choice(R.string.profile_field_alcohol, ALCOHOL, profile.alcohol, actions) { copy(alcohol = it) }
            Choice(R.string.profile_field_exercise, FREQUENCIES, profile.exercise, actions) { copy(exercise = it) }
            Choice(R.string.profile_field_stress, STRESS, profile.stress, actions) { copy(stress = it) }
            Choice(R.string.profile_field_screens, FREQUENCIES, profile.screensBeforeBed, actions) {
                copy(screensBeforeBed = it)
            }
        }

        ProfilePage.PERSONAL -> ProfilePageColumn(stringResource(R.string.profile_step_personal), spacing = 24) {
            TextInput(ProfileTextField.HOBBIES, R.string.profile_field_hobbies, editing, actions)
            Choice(R.string.profile_field_occupation, OCCUPATIONS, profile.occupation, actions) {
                copy(occupation = it)
            }
        }
    }
}

@Composable
private fun TextInput(
    field: ProfileTextField,
    title: Int,
    editing: Content.Editing,
    actions: ProfileEditorActions,
    number: Boolean = false
) {
    ProfileTextInput(stringResource(title), editing.texts[field], { actions.onTextChanged(field, it) }, number)
}

@Composable
private fun <T> Choice(
    title: Int,
    options: List<Pair<Int, T>>,
    selected: T,
    actions: ProfileEditorActions,
    set: SleepProfile.(T) -> SleepProfile
) {
    ProfileChoice(
        stringResource(title),
        options.map { (label, value) -> stringResource(label) to value },
        selected,
        onSelect = { value -> actions.onChanged { it.set(value) } }
    )
}

private val SEXES = listOf(
    R.string.profile_sex_unspecified to BiologicalSex.UNSPECIFIED,
    R.string.profile_sex_female to BiologicalSex.FEMALE,
    R.string.profile_sex_male to BiologicalSex.MALE
)
private val GOALS = listOf(
    R.string.profile_goal_snore_less to Goal.SNORE_LESS,
    R.string.profile_goal_sleep_deeper to Goal.SLEEP_DEEPER,
    R.string.profile_goal_more_consistent to Goal.MORE_CONSISTENT,
    R.string.profile_goal_wake_refreshed to Goal.WAKE_REFRESHED
)
private val CAFFEINE = listOf(
    R.string.profile_caffeine_none to Caffeine.NONE,
    R.string.profile_caffeine_light to Caffeine.LIGHT,
    R.string.profile_caffeine_moderate to Caffeine.MODERATE,
    R.string.profile_caffeine_heavy to Caffeine.HEAVY
)
private val ALCOHOL = listOf(
    R.string.profile_alcohol_none to Alcohol.NONE,
    R.string.profile_alcohol_occasional to Alcohol.OCCASIONAL,
    R.string.profile_alcohol_regular to Alcohol.REGULAR
)
private val FREQUENCIES = listOf(
    R.string.profile_frequency_rarely to Frequency.RARELY,
    R.string.profile_frequency_sometimes to Frequency.SOMETIMES,
    R.string.profile_frequency_often to Frequency.OFTEN
)
private val STRESS = listOf(
    R.string.profile_stress_low to Stress.LOW,
    R.string.profile_stress_medium to Stress.MEDIUM,
    R.string.profile_stress_high to Stress.HIGH
)
private val OCCUPATIONS = listOf(
    R.string.profile_occupation_desk to Occupation.DESK,
    R.string.profile_occupation_active to Occupation.ACTIVE,
    R.string.profile_occupation_shift to Occupation.SHIFT,
    R.string.profile_occupation_other to Occupation.OTHER
)
