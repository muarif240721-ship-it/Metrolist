/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.utils

import android.app.Application
import com.metrolist.shared.playback.PlaybackClientStats
import com.metrolist.shared.settings.Settings

/**
 * Crash reporting is intentionally disabled in the Muvibe distribution.
 * The upstream Sentry DSN belongs to the source project and must not receive Muvibe data.
 * This can be re-enabled only after MURK.DEV configures a separate reporting project.
 */
object SentryManager {
    @Suppress("UNUSED_PARAMETER")
    fun initialize(application: Application) = Unit

    suspend fun reportPlaybackClientStats() {
        PlaybackClientStats.takeReportOnLaunch()
    }

    @Suppress("UNUSED_PARAMETER")
    fun setEnabled(enabled: Boolean) {
        Settings.shared.sentryEnabled = false
    }
}
