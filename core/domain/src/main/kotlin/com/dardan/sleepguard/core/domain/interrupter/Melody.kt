package com.dardan.sleepguard.core.domain.interrupter

/**
 * A sound the Snore Interrupter can play: one of the built-in melodies, or a recording someone
 * made (SleepCore's `Melody`). A built-in has no stored name: the screen names it from its id,
 * so the name is translated.
 */
public data class Melody(
    val id: Int,
    /** A built-in's resource name (no extension), or a recording's file name. */
    val filename: String,
    /** The name someone's recording was saved with; `null` for a built-in. */
    val customName: String? = null
) {
    val isCustom: Boolean get() = customName != null

    public companion object {
        /** The melodies that ship with the app, in picker order (SleepGuard's ids). */
        public val builtIn: List<Melody> = listOf(
            Melody(1, "3dabrar-funny-alarm-317531"),
            Melody(2, "freesound_community-clapping-29511"),
            Melody(3, "freesound_community-909-snare-clap-89488"),
            Melody(4, "dragon-studio-bird-chittering-sfx-364487"),
            Melody(5, "dragon-studio-cute-cat-meow-472372"),
            Melody(6, "universfield-attention-chime-123107"),
            Melody(7, "female_voice_baby_stop"),
            Melody(8, "Male_Voice_Saying_Stop"),
            Melody(9, "freesound_community-accoustic-guitar-gloomy-calm-song-30116"),
            Melody(10, "freesound_community-squeaky-toy-1-6059"),
            Melody(11, "lucadialessandro-funny-cartoon-sound-397415")
        )

        /** Attention Chime: the choice before someone picks one. */
        public const val DEFAULT_ID: Int = 6

        /**
         * The melody for a stored id. A missing or deleted one falls back to the default, so the
         * interrupter always has something to play.
         */
        public fun resolve(id: Int, custom: List<Melody>): Melody = builtIn.firstOrNull { it.id == id }
            ?: custom.firstOrNull { it.id == id }
            ?: builtIn.first { it.id == DEFAULT_ID }
    }
}
