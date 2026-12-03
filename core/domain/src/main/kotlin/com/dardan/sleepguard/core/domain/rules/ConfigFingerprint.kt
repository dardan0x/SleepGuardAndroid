package com.dardan.sleepguard.core.domain.rules

/**
 * FNV-1a (64-bit) over the config's JSON with sorted keys, byte for byte what
 * SleepCore hashes: Swift's `JSONEncoder` with `.sortedKeys`, which writes no
 * spaces and whole doubles without a fraction (`1`, not `1.0`). Unlike
 * `hashCode`, it is the same on every run, so it can be stored.
 */
internal object ConfigFingerprint {
    private const val OFFSET_BASIS = -0x340d631b7bdddcdbL // 0xCBF29CE484222325
    private const val PRIME = 0x100000001b3L
    private const val BYTE_MASK = 0xFF

    fun of(config: SleepScoreConfig): Long = json(config).toByteArray(Charsets.UTF_8)
        .fold(OFFSET_BASIS) { hash, byte -> (hash xor (byte.toInt() and BYTE_MASK).toLong()) * PRIME }

    fun json(config: SleepScoreConfig): String = config.fields().toSortedMap().entries
        .joinToString(separator = ",", prefix = "{", postfix = "}") { (key, value) -> "\"$key\":${number(value)}" }

    private fun number(value: Number): String = when (value) {
        is Double -> if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
        else -> value.toString()
    }
}
