package com.shadowhokageforge.hevyclone.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.DEFAULT_REST_SECONDS
import com.shadowhokageforge.hevyclone.domain.model.REST_TIMER_OPTIONS
import com.shadowhokageforge.hevyclone.domain.model.RootTab
import com.shadowhokageforge.hevyclone.domain.model.UserPrefs
import com.shadowhokageforge.hevyclone.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.abs

private val Context.dataStore by preferencesDataStore(name = "hevy_prefs")

/** The prototype's 4 exposed editor props (ui-spec.md §1): unit, start tab, default rest, PR badges. */
class DataStorePreferencesRepository(private val context: Context) : PreferencesRepository {

    private object Keys {
        val UNIT = stringPreferencesKey("unit")
        val START_TAB = stringPreferencesKey("start_tab")
        val DEFAULT_REST = intPreferencesKey("default_rest_seconds")
        val SHOW_PR_BADGES = booleanPreferencesKey("show_pr_badges")
    }

    override val prefs: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            unit = p[Keys.UNIT]?.let { runCatching { WeightUnit.valueOf(it) }.getOrNull() } ?: WeightUnit.KG,
            startTab = p[Keys.START_TAB]?.let { runCatching { RootTab.valueOf(it) }.getOrNull() } ?: RootTab.HISTORY,
            defaultRestSeconds = p[Keys.DEFAULT_REST]?.let { clampToNearestOption(it) } ?: DEFAULT_REST_SECONDS,
            showPrBadges = p[Keys.SHOW_PR_BADGES] ?: true,
        )
    }

    override suspend fun setUnit(unit: WeightUnit) {
        context.dataStore.edit { it[Keys.UNIT] = unit.name }
    }

    override suspend fun setStartTab(tab: RootTab) {
        context.dataStore.edit { it[Keys.START_TAB] = tab.name }
    }

    override suspend fun setDefaultRestSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_REST] = clampToNearestOption(seconds) }
    }

    override suspend fun setShowPrBadges(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_PR_BADGES] = show }
    }

    private fun clampToNearestOption(seconds: Int): Int =
        if (seconds in REST_TIMER_OPTIONS) seconds else REST_TIMER_OPTIONS.minBy { abs(it - seconds) }
}
