package com.dardan.sleepguard.adapter.audio

/**
 * Which of YAMNet's classes count as snoring and as sleep talking: the iOS app's
 * classes (SoundClassLabels), each mapped to YAMNet's own names. Listed by index, with
 * the name the model gives it; `YamnetClassesTest` checks both against the model file.
 *
 * Matched by name, not by substring as on iOS: a substring would also take in
 * "Speech synthesizer", crowd "Hubbub" and "Whimper (dog)", and miss "Babbling".
 */
internal object YamnetClasses {
    const val COUNT = 521

    val snore: Map<Int, String> = mapOf(38 to "Snoring")

    /** Voice sounds a sleeper makes, plus baby sounds (counted as talking), as on iOS. */
    val speech: Map<Int, String> = mapOf(
        0 to "Speech",
        1 to "Child speech, kid speaking",
        2 to "Conversation",
        3 to "Narration, monologue",
        4 to "Babbling",
        6 to "Shout",
        9 to "Yell",
        10 to "Children shouting",
        11 to "Screaming",
        12 to "Whispering",
        13 to "Laughter",
        14 to "Baby laughter",
        15 to "Giggle",
        17 to "Belly laugh",
        20 to "Baby cry, infant cry",
        21 to "Whimper",
        22 to "Wail, moan",
        23 to "Sigh",
        33 to "Groan",
        34 to "Grunt",
        39 to "Gasp"
    )

    data class Confidences(val snore: Float, val speech: Float)

    /** The highest score among the snore classes and among the speech classes. */
    fun confidences(scores: FloatArray): Confidences = Confidences(
        snore = snore.keys.maxOf { scores[it] },
        speech = speech.keys.maxOf { scores[it] }
    )
}
