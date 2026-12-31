package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.railDataStore: DataStore<Preferences> by preferencesDataStore(name = "rail_bharat_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val TOTAL_KM = floatPreferencesKey("total_km_driven")
        val RUNS_COMPLETED = intPreferencesKey("runs_completed")
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_GRADE = stringPreferencesKey("best_grade")
        val PERFECT_STOPS = intPreferencesKey("perfect_stops")
        val LANGUAGE = stringPreferencesKey("pa_language")
        val WEATHER = stringPreferencesKey("preferred_weather")
        val AUDIO_MUTED = booleanPreferencesKey("audio_muted")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val PA_VOLUME = floatPreferencesKey("pa_volume")
    }

    val careerStats: Flow<CareerStats> = context.railDataStore.data.map { prefs ->
        val langName = prefs[Keys.LANGUAGE] ?: AnnouncementLanguage.BILINGUAL.name
        val weatherName = prefs[Keys.WEATHER] ?: WeatherCondition.MONSOON.name
        CareerStats(
            totalKmDriven = prefs[Keys.TOTAL_KM] ?: 0f,
            runsCompleted = prefs[Keys.RUNS_COMPLETED] ?: 0,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            bestGrade = prefs[Keys.BEST_GRADE] ?: "—",
            perfectStops = prefs[Keys.PERFECT_STOPS] ?: 0,
            preferredLanguage = runCatching { AnnouncementLanguage.valueOf(langName) }
                .getOrDefault(AnnouncementLanguage.BILINGUAL),
            preferredWeather = runCatching { WeatherCondition.valueOf(weatherName) }
                .getOrDefault(WeatherCondition.MONSOON),
            audioMuted = prefs[Keys.AUDIO_MUTED] ?: false,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.85f,
            paVolume = prefs[Keys.PA_VOLUME] ?: 0.95f,
        )
    }

    suspend fun recordRun(summary: RunSummary) {
        context.railDataStore.edit { prefs ->
            val currentKm = prefs[Keys.TOTAL_KM] ?: 0f
            val currentRuns = prefs[Keys.RUNS_COMPLETED] ?: 0
            val currentBestScore = prefs[Keys.BEST_SCORE] ?: 0
            val currentPerfect = prefs[Keys.PERFECT_STOPS] ?: 0
            val newPerfect = summary.stopResults.count { kotlin.math.abs(it.errorMeters) <= 12f }

            prefs[Keys.TOTAL_KM] = currentKm + summary.distanceDrivenKm
            prefs[Keys.RUNS_COMPLETED] = currentRuns + 1
            prefs[Keys.PERFECT_STOPS] = currentPerfect + newPerfect
            if (summary.overallScore >= currentBestScore) {
                prefs[Keys.BEST_SCORE] = summary.overallScore
                prefs[Keys.BEST_GRADE] = summary.grade
            }
        }
    }

    suspend fun setLanguage(language: AnnouncementLanguage) {
        context.railDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setWeather(weather: WeatherCondition) {
        context.railDataStore.edit { it[Keys.WEATHER] = weather.name }
    }

    suspend fun setAudioMuted(muted: Boolean) {
        context.railDataStore.edit { it[Keys.AUDIO_MUTED] = muted }
    }

    suspend fun setVolumes(sfxVolume: Float, paVolume: Float) {
        context.railDataStore.edit {
            it[Keys.SFX_VOLUME] = sfxVolume.coerceIn(0f, 1f)
            it[Keys.PA_VOLUME] = paVolume.coerceIn(0f, 1f)
        }
    }
}
