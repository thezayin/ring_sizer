package com.dynasty.ringsizer.core.datastore.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.datastore.domain.model.AppSettings
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.io.IOException

private val Context.ringSizerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ring_sizer_preferences"
)

class PreferencesRepositoryImpl(
    private val context: Context
) : PreferencesRepository {

    private val dataStore = context.ringSizerDataStore

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { e ->
            if (e is IOException) {
                Timber.tag("PreferencesRepo").w(e, "Settings read failed, using defaults")
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs ->
            AppSettings(
                welcomeSeen = prefs[Keys.WELCOME_SEEN] ?: false,
                defaultSizeSystem = prefs[Keys.DEFAULT_SIZE_SYSTEM]
                    ?.let { runCatching { SizeSystem.valueOf(it) }.getOrNull() }
                    ?: SizeSystem.US,
                units = prefs[Keys.UNITS]
                    ?.let { runCatching { MeasurementUnit.valueOf(it) }.getOrNull() }
                    ?: MeasurementUnit.MM,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?: AppThemeMode.SYSTEM,
                lastResultTab = prefs[Keys.LAST_RESULT_TAB]
                    ?.let { runCatching { SizeSystem.valueOf(it) }.getOrNull() }
                    ?: SizeSystem.US,
                skipPaperStripSteps = prefs[Keys.SKIP_PAPER_STRIP_STEPS] ?: false,
                lastCircleDiameterMm = prefs[Keys.LAST_CIRCLE_DIAMETER_MM]
                    ?: RingSizingMath.DEFAULT_DIAMETER_MM
            )
        }

    override val calibration: Flow<CalibrationData> = dataStore.data
        .catch { e ->
            if (e is IOException) {
                Timber.tag("PreferencesRepo").w(e, "Calibration read failed, using defaults")
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs ->
            val reference = prefs[Keys.CAL_REFERENCE_TYPE]
                ?.let { runCatching { CalibrationReference.valueOf(it) }.getOrNull() }
                ?: CalibrationReference.PAYMENT_CARD

            CalibrationData(
                pxPerMm = prefs[Keys.CAL_PX_PER_MM],
                referenceType = reference,
                referenceSizeMm = prefs[Keys.CAL_REFERENCE_SIZE_MM] ?: reference.widthMm,
                calibratedAtMillis = prefs[Keys.CAL_TIMESTAMP_MILLIS],
                screenWidthPx = prefs[Keys.CAL_SCREEN_WIDTH_PX] ?: 0,
                screenDensityDpi = prefs[Keys.CAL_SCREEN_DENSITY_DPI] ?: 0
            )
        }

    override suspend fun setWelcomeSeen(seen: Boolean) {
        dataStore.edit { it[Keys.WELCOME_SEEN] = seen }
    }

    override suspend fun setDefaultSizeSystem(system: SizeSystem) {
        dataStore.edit {
            it[Keys.DEFAULT_SIZE_SYSTEM] = system.name
            it[Keys.LAST_RESULT_TAB] = system.name
        }
    }

    override suspend fun setUnits(units: MeasurementUnit) {
        dataStore.edit { it[Keys.UNITS] = units.name }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setLastResultTab(system: SizeSystem) {
        dataStore.edit { it[Keys.LAST_RESULT_TAB] = system.name }
    }

    override suspend fun setSkipPaperStripSteps(skip: Boolean) {
        dataStore.edit { it[Keys.SKIP_PAPER_STRIP_STEPS] = skip }
    }

    override suspend fun setLastCircleDiameterMm(diameterMm: Double) {
        dataStore.edit { it[Keys.LAST_CIRCLE_DIAMETER_MM] = diameterMm }
    }

    override suspend fun saveCalibration(data: CalibrationData) {
        dataStore.edit { prefs ->
            data.pxPerMm?.let { prefs[Keys.CAL_PX_PER_MM] = it }
            prefs[Keys.CAL_REFERENCE_TYPE] = data.referenceType.name
            prefs[Keys.CAL_REFERENCE_SIZE_MM] = data.referenceSizeMm
            data.calibratedAtMillis?.let { prefs[Keys.CAL_TIMESTAMP_MILLIS] = it }
            prefs[Keys.CAL_SCREEN_WIDTH_PX] = data.screenWidthPx
            prefs[Keys.CAL_SCREEN_DENSITY_DPI] = data.screenDensityDpi
        }
    }

    override suspend fun clearCalibration() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.CAL_PX_PER_MM)
            prefs.remove(Keys.CAL_REFERENCE_TYPE)
            prefs.remove(Keys.CAL_REFERENCE_SIZE_MM)
            prefs.remove(Keys.CAL_TIMESTAMP_MILLIS)
            prefs.remove(Keys.CAL_SCREEN_WIDTH_PX)
            prefs.remove(Keys.CAL_SCREEN_DENSITY_DPI)
        }
    }

    override suspend fun getScreenChangeWarnedDensity(): Int {
        return runCatching {
            dataStore.data.first()[Keys.SCREEN_CHANGE_WARNED_DENSITY] ?: 0
        }.getOrDefault(0)
    }

    override suspend fun setScreenChangeWarnedDensity(densityDpi: Int) {
        dataStore.edit { it[Keys.SCREEN_CHANGE_WARNED_DENSITY] = densityDpi }
    }

    private object Keys {
        val WELCOME_SEEN = booleanPreferencesKey("welcome_seen")
        val DEFAULT_SIZE_SYSTEM = stringPreferencesKey("default_size_system")
        val UNITS = stringPreferencesKey("units")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_RESULT_TAB = stringPreferencesKey("last_result_tab")
        val SKIP_PAPER_STRIP_STEPS = booleanPreferencesKey("skip_paper_strip_steps")
        val LAST_CIRCLE_DIAMETER_MM = doublePreferencesKey("last_circle_diameter_mm")

        val CAL_PX_PER_MM = doublePreferencesKey("cal_px_per_mm")
        val CAL_REFERENCE_TYPE = stringPreferencesKey("cal_reference_type")
        val CAL_REFERENCE_SIZE_MM = doublePreferencesKey("cal_reference_size_mm")
        val CAL_TIMESTAMP_MILLIS = longPreferencesKey("cal_timestamp_millis")
        val CAL_SCREEN_WIDTH_PX = intPreferencesKey("cal_screen_width_px")
        val CAL_SCREEN_DENSITY_DPI = intPreferencesKey("cal_screen_density_dpi")

        val SCREEN_CHANGE_WARNED_DENSITY = intPreferencesKey("screen_change_warned_density")
    }
}