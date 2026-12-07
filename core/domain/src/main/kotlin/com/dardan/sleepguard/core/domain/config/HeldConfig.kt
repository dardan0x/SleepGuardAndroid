package com.dardan.sleepguard.core.domain.config

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.scan

/**
 * These values, frozen while [held] is true (iOS's `holdRemoteUpdates`, held through a night so
 * a flag never changes partway through it). Values that arrive meanwhile wait: the latest is
 * shown when the hold ends. The first value shows even during a hold, so there is always one.
 */
public fun Flow<AppConfig>.heldWhile(held: Flow<Boolean>): Flow<AppConfig> =
    combine(this, held) { config, isHeld -> config to isHeld }
        .scan<Pair<AppConfig, Boolean>, AppConfig?>(null) { shown, (config, isHeld) ->
            if (isHeld && shown != null) shown else config
        }
        .filterNotNull()
        .distinctUntilChanged()
