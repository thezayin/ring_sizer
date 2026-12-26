package com.dynasty.ringsizer.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.core.designsystem.theme.RingSizerTheme
import com.dynasty.ringsizer.core.navigation.AppNavHost
import com.dynasty.ringsizer.core.navigation.Route
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val preferencesRepository: PreferencesRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by preferencesRepository.settings.collectAsStateWithLifecycle(
                initialValue = null
            )

            RingSizerTheme(themeMode = settings?.themeMode ?: AppThemeMode.SYSTEM) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    val loadedSettings = settings ?: return@Scaffold
                    val startDestination = if (loadedSettings.welcomeSeen) {
                        Route.Home
                    } else {
                        Route.Welcome
                    }

                    AppNavHost(
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}