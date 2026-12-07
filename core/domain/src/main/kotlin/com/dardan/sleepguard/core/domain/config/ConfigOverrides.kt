package com.dardan.sleepguard.core.domain.config

/**
 * Local values set in a debug build's Debug Config screen (iOS's debug overrides). Each one set
 * here takes the place of the remote value; one left unset (`null`, or a flag absent from
 * [flags]) leaves the remote value in effect.
 */
public data class ConfigOverrides(
    val flags: Map<FeatureFlag, Boolean> = emptyMap(),
    val tabs: List<TabSetting>? = null,
    val learn: LearnTab? = null,
    val updateGate: UpdateGate? = null
) {
    /** [config] with these values in place of its own (iOS: override, then remote, then default). */
    public fun applyTo(config: AppConfig): AppConfig = AppConfig(
        flags = config.flags + flags,
        tabs = tabs ?: config.tabs,
        learn = learn ?: config.learn,
        updateGate = updateGate ?: config.updateGate
    )

    public companion object {
        /** Nothing overridden: the remote values as they are. */
        public val NONE: ConfigOverrides = ConfigOverrides()
    }
}
