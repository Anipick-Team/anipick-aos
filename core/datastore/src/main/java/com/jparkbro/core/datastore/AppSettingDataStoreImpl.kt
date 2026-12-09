package com.jparkbro.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jparkbro.core.model.setting.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.appSettingDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_setting_preferences")

private object AppSettingKeys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val UPDATE_PROMPT_DISMISSED_DATE = stringPreferencesKey("update_prompt_dismissed_date")
}

class AppSettingDataStoreImpl(
    private val context: Context,
) : AppSettingDataStore {

    /** 저장된 값이 없거나 알 수 없는 값이면 [ThemeMode.SYSTEM]. */
    override val themeMode: Flow<ThemeMode> = context.appSettingDataStore.data.map { prefs ->
        prefs[AppSettingKeys.THEME_MODE]
            ?.let { name -> ThemeMode.entries.find { it.name == name } }
            ?: ThemeMode.SYSTEM
    }

    override suspend fun saveThemeMode(themeMode: ThemeMode) {
        context.appSettingDataStore.edit { prefs -> prefs[AppSettingKeys.THEME_MODE] = themeMode.name }
    }

    /** `yyyy-MM-dd`로 저장한다. 형식이 깨졌으면 null(= 오늘 아직 안 미룸). */
    override val updatePromptDismissedDate: Flow<LocalDate?> = context.appSettingDataStore.data.map { prefs ->
        prefs[AppSettingKeys.UPDATE_PROMPT_DISMISSED_DATE]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }

    override suspend fun saveUpdatePromptDismissedDate(date: LocalDate) {
        context.appSettingDataStore.edit { prefs ->
            prefs[AppSettingKeys.UPDATE_PROMPT_DISMISSED_DATE] = date.toString()
        }
    }
}
