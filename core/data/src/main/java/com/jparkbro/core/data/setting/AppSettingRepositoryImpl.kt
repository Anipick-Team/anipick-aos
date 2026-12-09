package com.jparkbro.core.data.setting

import com.jparkbro.core.datastore.AppSettingDataStore
import com.jparkbro.core.model.setting.ThemeMode
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class AppSettingRepositoryImpl(
    private val appSettingDataStore: AppSettingDataStore,
) : AppSettingRepository {

    override val themeMode: Flow<ThemeMode> = appSettingDataStore.themeMode

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        appSettingDataStore.saveThemeMode(themeMode)
    }

    override val updatePromptDismissedDate: Flow<LocalDate?> = appSettingDataStore.updatePromptDismissedDate

    override suspend fun setUpdatePromptDismissedDate(date: LocalDate) {
        appSettingDataStore.saveUpdatePromptDismissedDate(date)
    }
}
