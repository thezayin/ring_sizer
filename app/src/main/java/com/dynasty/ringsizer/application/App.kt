package com.dynasty.ringsizer.application

import android.app.Application
import com.dynasty.ringsizer.BuildConfig
import com.dynasty.ringsizer.core.analytics.di.analyticsModule
import com.dynasty.ringsizer.core.crashlytics.data.CrashContextSynchronizer
import com.dynasty.ringsizer.core.crashlytics.data.CrashlyticsTree
import com.dynasty.ringsizer.core.crashlytics.di.crashlyticsModule
import com.dynasty.ringsizer.core.database.di.databaseModule
import com.dynasty.ringsizer.core.datastore.data.ScreenConfigChangeDetector
import com.dynasty.ringsizer.core.datastore.di.dataStoreModule
import com.dynasty.ringsizer.core.messaging.data.NotificationDisplay
import com.dynasty.ringsizer.core.messaging.di.messagingModule
import com.dynasty.ringsizer.core.messaging.domain.repository.MessagingRepository
import com.dynasty.ringsizer.core.performance.di.performanceModule
import com.dynasty.ringsizer.core.remoteconfig.di.remoteConfigModule
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.calibration.presentation.di.calibrationModule
import com.dynasty.ringsizer.features.home.presentation.di.homeModule
import com.dynasty.ringsizer.features.measure.presentation.di.measureModule
import com.dynasty.ringsizer.features.onboarding.di.onboardingModule
import com.dynasty.ringsizer.features.result.presentation.di.resultModule
import com.dynasty.ringsizer.features.saved.presentation.di.savedModule
import com.dynasty.ringsizer.features.settings.presentation.di.settingsModule
import com.dynasty.ringsizer.features.tools.presentation.di.toolsModule
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class App : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        FirebaseApp.initializeApp(this)
        NotificationDisplay.ensureChannel(this)

        val koinApp = startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@App)
            modules(
                analyticsModule,
                crashlyticsModule,
                remoteConfigModule,
                performanceModule,
                messagingModule,
                dataStoreModule,
                databaseModule,
                onboardingModule,
                homeModule,
                measureModule,
                calibrationModule,
                resultModule,
                savedModule,
                toolsModule,
                settingsModule
            )
        }

        Timber.plant(koinApp.koin.get<CrashlyticsTree>())
        koinApp.koin.get<CrashContextSynchronizer>().start()

        applicationScope.launch {
            runCatching {
                koinApp.koin.get<ScreenConfigChangeDetector>().detectAndClearIfChanged()
            }.onFailure { e ->
                Timber.tag("App").w(e, "Screen config change check failed")
            }

            runCatching { koinApp.koin.get<MessagingRepository>().register() }
                .onFailure { e -> Timber.tag("App").w(e, "Failed to register FCM") }

            runCatching { koinApp.koin.get<RemoteConfig>().fetchAndActivate() }
                .onFailure { e -> Timber.tag("App").w(e, "Failed to fetch Remote Config") }
        }
    }
}