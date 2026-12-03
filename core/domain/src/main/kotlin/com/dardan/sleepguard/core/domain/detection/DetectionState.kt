package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.model.SnoreIntensity

/** A snore classifier's verdict for one sample. Ported from SleepCore's `DetectionState`. */
public enum class DetectionState { NONE, QUIET, LIGHT, LOUD, EPIC }

/** The intensity an event at this state gets; [DetectionState.NONE] counts as quiet. */
internal val DetectionState.intensity: SnoreIntensity
    get() = when (this) {
        DetectionState.NONE, DetectionState.QUIET -> SnoreIntensity.QUIET
        DetectionState.LIGHT -> SnoreIntensity.LIGHT
        DetectionState.LOUD -> SnoreIntensity.LOUD
        DetectionState.EPIC -> SnoreIntensity.EPIC
    }
