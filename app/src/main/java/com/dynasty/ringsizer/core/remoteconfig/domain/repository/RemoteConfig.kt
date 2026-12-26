package com.dynasty.ringsizer.core.remoteconfig.domain.repository

import com.dynasty.ringsizer.core.common.sizing.SizingConfig
import com.dynasty.ringsizer.core.remoteconfig.domain.model.RemoteConfigValues
import kotlinx.coroutines.flow.StateFlow

/**
 * Remote Config is the source of truth for values that may change without
 * a release — error margins, range thresholds, feature gates, the feedback
 * email. Defaults live in [RemoteConfigValues] and [SizingConfig].
 *
 * [values] is the raw Remote Config snapshot.
 * [sizingConfig] is [values] mapped into a validated [SizingConfig] —
 * features read this instead of mapping on their own.
 */
interface RemoteConfig {
    val values: StateFlow<RemoteConfigValues>
    val sizingConfig: StateFlow<SizingConfig>

    /**
     * Fetches and activates the latest Remote Config. Safe to call at app
     * start — failure leaves the current [values] untouched.
     *
     * @return true if new values were activated, false on failure or no-op.
     */
    suspend fun fetchAndActivate(): Boolean
}