package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.detection.DetectionStateMachine
import com.dardan.sleepguard.core.domain.detection.SnoreClassifier

/** A [RecordingSession]'s detection settings ([NightRecorder] takes them from the stored preferences). */
public data class RecordingSettings(
    val sensitivity: DetectionSensitivity = DetectionSensitivity.MEDIUM,
    val detectSleepTalking: Boolean = true
) {
    internal val detection: DetectionStateMachine.Settings
        get() = DetectionStateMachine.Settings(
            minEventDuration = sensitivity.minEventDuration,
            highConfidenceGate = SnoreClassifier.preset(sensitivity).highConfidenceGate,
            detectSleepTalking = detectSleepTalking
        )
}
