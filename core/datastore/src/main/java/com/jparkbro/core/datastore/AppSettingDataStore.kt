package com.jparkbro.core.datastore

import com.jparkbro.core.model.setting.ThemeMode
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** 로그인 여부와 상관없는 기기 단위 앱 설정을 저장한다. 로그아웃해도 지우지 않는다. */
interface AppSettingDataStore {
    val themeMode: Flow<ThemeMode>

    suspend fun saveThemeMode(themeMode: ThemeMode)

    /** 인앱 "업데이트 안내"에서 마지막으로 "나중에"를 누른 날. 없으면 null. */
    val updatePromptDismissedDate: Flow<LocalDate?>

    suspend fun saveUpdatePromptDismissedDate(date: LocalDate)
}
