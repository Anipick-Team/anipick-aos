package com.jparkbro.anipick.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.isFlexibleUpdateAllowed
import com.google.android.play.core.ktx.requestAppUpdateInfo
import com.jparkbro.core.data.setting.AppSettingRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * "업데이트 안내"는 하루 한 번까지만 묻는다. "나중에"를 누르면 그날 날짜를 DataStore에 저장하고 같은 날에는 띄우지 않는다.
 * "설치 준비 완료"는 이미 다운로드된 업데이트라 앱으로 돌아올 때마다 다시 묻는다 (Play 권장).
 */
class UpdateViewModel(
    private val appUpdateManager: AppUpdateManager,
    private val appSettingRepository: AppSettingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(UpdateState())
    val state = _state.asStateFlow()

    private val _events = Channel<UpdateEvent>()
    val events = _events.receiveAsFlow()

    // 다운로드 진행 상태 감지 listener - onCleared()에서 해제
    private val installStateListener = InstallStateUpdatedListener { installState ->
        if (installState.installStatus() == InstallStatus.DOWNLOADED) {
            _state.update { it.copy(appUpdate = AppUpdateUiState.ReadyToInstall) }
        }
    }

    init {
        appUpdateManager.registerListener(installStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        appUpdateManager.unregisterListener(installStateListener)
    }

    /** 앱 시작 시 업데이트 유무 확인 */
    fun checkForUpdate() {
        viewModelScope.launch {
            runCatching { appUpdateManager.requestAppUpdateInfo() }
                .onSuccess { info ->
                    val isAvailable = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    when {
                        // 다운로드가 끝난 채로 다시 열면 업데이트 안내 대신 재시작을 묻는다
                        info.installStatus() == InstallStatus.DOWNLOADED ->
                            _state.update { it.copy(appUpdate = AppUpdateUiState.ReadyToInstall) }
                        isAvailable && info.isFlexibleUpdateAllowed ->
                            showUnlessDismissedToday(AppUpdateUiState.UpdateAvailable(info))
                    }
                }
        }
    }

    /** onResume 시 호출 - 백그라운드 다운로드 완료 여부 재확인 */
    fun checkDownloadedUpdate() {
        viewModelScope.launch {
            runCatching { appUpdateManager.requestAppUpdateInfo() }
                .onSuccess { info ->
                    if (info.installStatus() == InstallStatus.DOWNLOADED) {
                        _state.update { it.copy(appUpdate = AppUpdateUiState.ReadyToInstall) }
                    }
                }
        }
    }

    fun onAction(action: UpdateAction) {
        when (action) {
            UpdateAction.OnUpdateConfirmed -> {
                val current = _state.value.appUpdate
                if (current is AppUpdateUiState.UpdateAvailable) {
                    viewModelScope.launch { _events.send(UpdateEvent.StartUpdateFlow(current.info)) }
                }
                _state.update { it.copy(appUpdate = AppUpdateUiState.Idle) }
            }
            UpdateAction.OnUpdateDismissed -> dismissForToday()
            UpdateAction.OnInstallConfirmed -> {
                viewModelScope.launch { _events.send(UpdateEvent.CompleteUpdate) }
                _state.update { it.copy(appUpdate = AppUpdateUiState.Idle) }
            }
            UpdateAction.OnInstallDismissed -> {
                _state.update { it.copy(appUpdate = AppUpdateUiState.Idle) }
            }
        }
    }

    /** 오늘 "업데이트 안내"를 미룬 적이 없을 때만 띄운다. 저장값을 못 읽으면 띄운다. */
    private suspend fun showUnlessDismissedToday(prompt: AppUpdateUiState.UpdateAvailable) {
        val dismissedDate = runCatching { appSettingRepository.updatePromptDismissedDate.first() }.getOrNull()
        if (dismissedDate == LocalDate.now()) return
        _state.update { it.copy(appUpdate = prompt) }
    }

    /** "업데이트 안내"를 닫고 오늘 날짜를 저장한다. 저장에 실패해도 닫는다. */
    private fun dismissForToday() {
        _state.update { it.copy(appUpdate = AppUpdateUiState.Idle) }
        viewModelScope.launch {
            runCatching { appSettingRepository.setUpdatePromptDismissedDate(LocalDate.now()) }
        }
    }
}
