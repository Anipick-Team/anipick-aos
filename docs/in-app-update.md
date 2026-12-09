# 인앱 업데이트 (Play In-App Updates)

Play 스토어에 새 버전이 있으면 **앱 시작 시 컨펌 다이얼로그 → 수락하면 백그라운드 다운로드 → 다운로드가 끝나면 재시작 컨펌 → 설치**하는 구조. FLEXIBLE 방식만 쓴다.

이 문서는 다른 프로젝트에 그대로 옮겨 심을 수 있게 쓴다. 코드의 `{pkg}`는 앱 패키지로 바꾼다. 기준 구현은 AniPick(`com.jparkbro.anipick.update`)이다.

**흐름은 모든 앱이 같게, 확인 UI는 앱마다 그 앱의 것으로.** 아래 "공통 / 앱마다"를 먼저 본다. 이 문서의 `AppDialog`는 AniPick의 확인 UI일 뿐이고, 다른 앱에서는 그 앱의 표준 확인 컴포넌트로 바꾼다 (5장 "확인 UI 고르기").

## 한눈에 보기

```
onCreate (savedInstanceState == null) ── checkForUpdate()
   │  UPDATE_AVAILABLE && isFlexibleUpdateAllowed
   ▼
State = UpdateAvailable(info) ──▶ 다이얼로그 "업데이트 안내"  [업데이트] [나중에 → Idle, 오늘 날짜 저장]
   │ 업데이트
   ▼
Event.StartUpdateFlow(info) ──▶ Activity: startUpdateFlowForResult(FLEXIBLE)
   │  Play 시스템 화면에서 동의 → 백그라운드 다운로드 (앱은 계속 사용 가능)
   ▼
InstallStateUpdatedListener: DOWNLOADED ──┐
onResume ── checkDownloadedUpdate(): DOWNLOADED ──┤
                                           ▼
State = ReadyToInstall ──▶ 다이얼로그 "설치 준비 완료"  [재시작] [나중에 → Idle, 다음 onResume에 다시 뜸]
   │ 재시작
   ▼
Event.CompleteUpdate ──▶ Activity: appUpdateManager.completeUpdate() → 앱 재시작·설치
```

"업데이트 안내"는 **오늘 "나중에"를 누른 적이 없을 때만** 뜬다 (하루 한 번). "설치 준비 완료"는 미뤄도 앱으로 돌아올 때마다 다시 뜬다.

## 정해 둔 것

- **FLEXIBLE만 쓴다.** IMMEDIATE(전체 화면, 끝날 때까지 앱 사용 불가)는 쓰지 않는다. 강제 업데이트가 필요해지면 맨 아래 "확장"을 본다.
- **Play 화면을 바로 띄우지 않고 앱 안의 확인 UI(AniPick은 다이얼로그)로 먼저 묻는다.** 다운로드 후 재시작도 한 번 더 묻는다. 컨펌 없이 업데이트·재시작하지 않는다.
- **판단·상태는 ViewModel, 실행은 Activity.** `startUpdateFlowForResult()`는 Activity에 묶인 `ActivityResultLauncher`가 필요하고 `completeUpdate()`는 앱을 재시작시키므로, ViewModel은 Event만 보내고 Activity가 호출한다.
- **다이얼로그는 MainActivity 최상위 `Box` 안, NavDisplay 위에 띄운다.** 어느 화면에 있든 뜬다.
- **회전 · 화면 모드 변경으로 다시 묻지 않는다.** `checkForUpdate()`는 `savedInstanceState == null`일 때만 부른다. ViewModel은 살아 있으니 떠 있던 다이얼로그는 유지된다.
- **"업데이트 안내"를 미루면 그날은 다시 묻지 않는다.** 날짜를 기기 설정 DataStore에 저장하고 다음 날 첫 실행 때 다시 묻는다 (3장).
- **"설치 준비 완료"를 미루면 앱으로 돌아올 때(`onResume`)마다 다시 묻는다.** 이미 다운로드된 업데이트는 설치를 계속 유도하라는 Play 권장 동작이라 날짜 제한을 걸지 않는다.
- **실패는 조용히 무시한다 (`runCatching`).** 업데이트 확인 실패가 앱 사용을 막으면 안 된다. Play에서 설치하지 않은 빌드(Android Studio 디버그 설치 등)는 여기서 실패하거나 `UPDATE_NOT_AVAILABLE`이 온다.
- **app 모듈에만 둔다.** feature 모듈은 이 기능을 모른다.
- 문구는 Compose에 한국어 리터럴로 쓴다.

## 공통 / 앱마다

여러 앱에 옮겨 심을 때 **흐름 · 상태 · 규칙은 고정**하고, **화면에 보이는 부분은 그 앱의 디자인 시스템**을 따른다. 사용자는 앱끼리 비교하지 않지만, 한 앱 안에서 확인 UI가 섞이면 바로 어색하다.

| 공통 (바꾸지 않음) | 앱마다 (그 앱 것을 씀) |
|---|---|
| 상태 세 개 (대기 / 새 버전 있음 / 설치 준비 완료)를 sealed 하나로, Action 4개 · Event 2개의 역할 (이름은 앱 규칙에 맞춰도 된다) | 확인 UI 컴포넌트 (다이얼로그 / 바텀시트 등) |
| FLEXIBLE만, 확인 없이 업데이트 · 재시작하지 않음 | 문구 위치 (Compose 리터럴 / `strings.xml`) |
| 판단은 ViewModel, Play 호출은 Activity (Event) | ViewModel 기반 클래스 (MVI 베이스 등), DI (Koin / Hilt) |
| 확인 실패는 조용히 무시, `onResume`에서 다운로드 완료 재확인 | 이벤트 수집 헬퍼, 예외 처리 헬퍼 |
| `savedInstanceState == null`일 때만 확인, "업데이트 안내" 미루기는 하루 한 번 (날짜 저장), "설치 준비 완료"는 `onResume`마다 | 날짜를 저장할 DataStore · Repository |
| 7장 확인 시나리오 | 버튼 · 색 · 모양 |

예: 구독캘린더(`../subcalendar/docs/subcal/in-app-update.md`)는 같은 흐름을 `SubCalBottomSheet` · `MviViewModel` · `strings.xml`로 옮겼다.

## 파일 구성

```
app/src/main/java/{pkg}/
├── update/
│   ├── AppUpdateUiState.kt   # Idle / UpdateAvailable(info) / ReadyToInstall
│   ├── UpdateState.kt
│   ├── UpdateAction.kt       # 다이얼로그 버튼 4개
│   ├── UpdateEvent.kt        # Activity가 실행할 것 2개
│   └── UpdateViewModel.kt
├── di/AppModule.kt           # AppUpdateManager single + UpdateViewModel 등록
└── MainActivity.kt           # 런처, 확인 호출, Event 처리, 다이얼로그
```

## 1. 의존성

`gradle/libs.versions.toml`

```toml
[versions]
appUpdate = "2.1.0"

[libraries]
# 앱 업데이트
app-update = { module = "com.google.android.play:app-update", version.ref = "appUpdate" }
app-update-ktx = { module = "com.google.android.play:app-update-ktx", version.ref = "appUpdate" }
```

`app/build.gradle.kts`

```kotlin
// In App Update
implementation(libs.app.update)
implementation(libs.app.update.ktx)
```

`-ktx`는 `requestAppUpdateInfo()`(suspend)와 `isFlexibleUpdateAllowed` 확장 때문에 쓴다.

## 2. State / Action / Event

```kotlin
// AppUpdateUiState.kt
sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data class UpdateAvailable(val info: AppUpdateInfo) : AppUpdateUiState
    data object ReadyToInstall : AppUpdateUiState
}

// UpdateState.kt
data class UpdateState(
    val appUpdate: AppUpdateUiState = AppUpdateUiState.Idle,
)

// UpdateAction.kt
sealed interface UpdateAction {
    data object OnUpdateConfirmed : UpdateAction   // 유저 "업데이트" 수락
    data object OnUpdateDismissed : UpdateAction   // 유저 "나중에" 선택
    data object OnInstallConfirmed : UpdateAction  // 다운로드 완료 후 "재시작" 수락
    data object OnInstallDismissed : UpdateAction  // 다운로드 완료 후 "나중에" 선택
}

// UpdateEvent.kt
sealed interface UpdateEvent {
    /** Activity가 startUpdateFlowForResult()를 직접 호출해야 해서 Event로 전달 */
    data class StartUpdateFlow(val info: AppUpdateInfo) : UpdateEvent
    /** 다운로드 완료 후 재시작 확정 - appUpdateManager.completeUpdate() 호출 요청 */
    data object CompleteUpdate : UpdateEvent
}
```

다이얼로그 두 개가 동시에 뜨지 않도록 상태를 Boolean 여러 개가 아니라 sealed interface 하나로 둔다.

## 3. ViewModel

```kotlin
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
```

- 리스너는 Activity가 아니라 ViewModel 생명주기에 건다. 회전해도 등록이 유지되고, 해제를 빼먹을 일이 없다.
- 버튼을 누르면 상태를 바로 `Idle`로 돌려 다이얼로그를 즉시 닫는다.
- **하루 한 번**: "나중에"(바깥 터치 · 뒤로 포함)를 누르면 그날 날짜를 `AppSettingRepository` → `AppSettingDataStore`(`app_setting_preferences`의 `update_prompt_dismissed_date`, `yyyy-MM-dd`)에 저장한다. 같은 날에는 "업데이트 안내"를 띄우지 않고, 다음 날 첫 실행 때 다시 묻는다. 기기 단위 설정이라 로그아웃해도 지우지 않는다.
- "설치 준비 완료"의 "나중에"는 날짜를 저장하지 않는다. 다음 `onResume`에 다시 묻는다.
- "업데이트"를 눌렀을 때는 날짜를 저장하지 않는다. 그래야 같은 날 다운로드가 끝났을 때 재시작을 물을 수 있다.
- 다운로드가 끝난 채로 앱을 열면 "업데이트 안내" 대신 "설치 준비 완료"를 띄운다.

## 4. DI (Koin)

```kotlin
val appModule = module {
    single<AppUpdateManager> { AppUpdateManagerFactory.create(androidContext()) }
    viewModelOf(::UpdateViewModel) // AppSettingRepository는 dataModule에서 주입
}
```

ViewModel과 Activity가 **같은 `AppUpdateManager` 인스턴스**를 써야 하므로 `single`로 둔다. Hilt 프로젝트면 `@Provides @Singleton fun appUpdateManager(@ApplicationContext context: Context) = AppUpdateManagerFactory.create(context)` + `@HiltViewModel`.

## 5. MainActivity 연결

업데이트와 관련된 부분만.

```kotlin
class MainActivity : ComponentActivity() {

    private val updateViewModel: UpdateViewModel by viewModel()
    private val appUpdateManager: AppUpdateManager by inject()

    // 필드에서 등록 (registerForActivityResult는 STARTED 전에 등록해야 한다)
    private val updateResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 회전·화면 모드 변경으로 다시 만들어질 때는 확인하지 않는다 (ViewModel이 떠 있던 다이얼로그를 유지)
        if (savedInstanceState == null) updateViewModel.checkForUpdate()

        setContent {
            AppTheme {
                val updateState by updateViewModel.state.collectAsStateWithLifecycle()
                ObserveAsEvents(updateViewModel.events) { event ->
                    when (event) {
                        is UpdateEvent.StartUpdateFlow -> appUpdateManager.startUpdateFlowForResult(
                            event.info,
                            updateResultLauncher,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                        )
                        UpdateEvent.CompleteUpdate -> appUpdateManager.completeUpdate()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavDisplay(/* ... */)

                    when (updateState.appUpdate) {
                        is AppUpdateUiState.UpdateAvailable -> {
                            AppDialog(
                                title = "업데이트 안내",
                                message = "새로운 버전이 있어요. 지금 업데이트할까요?",
                                onDismissRequest = { updateViewModel.onAction(UpdateAction.OnUpdateDismissed) },
                                confirmText = "업데이트",
                                onConfirm = { updateViewModel.onAction(UpdateAction.OnUpdateConfirmed) },
                                dismissText = "나중에",
                                onDismiss = { updateViewModel.onAction(UpdateAction.OnUpdateDismissed) },
                            )
                        }
                        AppUpdateUiState.ReadyToInstall -> {
                            AppDialog(
                                title = "설치 준비 완료",
                                message = "업데이트 다운로드가 끝났어요. 지금 재시작해서 설치할까요?",
                                onDismissRequest = { updateViewModel.onAction(UpdateAction.OnInstallDismissed) },
                                confirmText = "재시작",
                                onConfirm = { updateViewModel.onAction(UpdateAction.OnInstallConfirmed) },
                                dismissText = "나중에",
                                onDismiss = { updateViewModel.onAction(UpdateAction.OnInstallDismissed) },
                            )
                        }
                        AppUpdateUiState.Idle -> Unit
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateViewModel.checkDownloadedUpdate()
    }
}
```

- `updateResultLauncher`의 결과는 쓰지 않는다. Play 화면에서 취소해도 할 일이 없다 (다음 실행 때 다시 묻는다).
- 다이얼로그는 반드시 `when`의 **마지막 자식**(NavDisplay·스낵바 뒤)에 둬야 화면 위에 그려진다.

### ObserveAsEvents가 없는 프로젝트

AniPick은 `core/ui/effect/ObserveAsEvents.kt`에 있다. 없으면 이걸 옮긴다.

```kotlin
/** [flow]를 라이프사이클 STARTED 구간에서만 수집해 [onEvent] 호출 */
@Composable
fun <T> ObserveAsEvents(
    flow: Flow<T>,
    key1: Any? = null,
    key2: Any? = null,
    onEvent: (T) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(flow, lifecycleOwner.lifecycle, key1, key2) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                flow.collect(onEvent)
            }
        }
    }
}
```

### 확인 UI 고르기

위 `AppDialog` 자리에는 **그 앱이 사용자에게 확인을 받을 때 쓰는 표준 컴포넌트**를 쓴다. 업데이트용으로 따로 만들거나 여러 앱 공용 다이얼로그를 두지 않는다.

1. 앱의 다른 확인(삭제 · 복원 · 로그아웃 등)이 다이얼로그면 다이얼로그, 바텀시트면 바텀시트.
2. 다이얼로그와 시트가 둘 다 있으면 다이얼로그. 보고 있는 화면과 상관없이 끼어드는 안내라서.
3. 확인 컴포넌트가 없으면 Material 3 `AlertDialog`. 시그니처를 `title / message / onDismissRequest / confirmText / onConfirm / dismissText / onDismiss`로 맞춰 두면 위 코드를 그대로 쓸 수 있다.

바텀시트(`ModalBottomSheet`)는 팝업 창으로 그려지므로 `Box`의 마지막 자식일 필요는 없지만, 앱 전체 위에 뜨도록 NavDisplay와 같은 높이(MainActivity의 테마 안)에 둔다.

## 6. 알고 있는 동작 (버그 아님, 바꿀 때 참고)

| 상황 | 동작 | 바꾸려면 |
|---|---|---|
| 화면 회전·시스템 다크 모드 변경 | Activity는 다시 만들어지지만 `savedInstanceState != null`이라 확인하지 않는다. 떠 있던 다이얼로그는 ViewModel 상태로 유지된다 | – |
| "업데이트 안내"에서 "나중에" | 그날은 다시 뜨지 않는다. 날짜가 바뀐 뒤 첫 실행(`onCreate`)에 다시 묻는다 (24시간이 아니라 날짜 기준) | 간격을 바꾸려면 `showUnlessDismissedToday()`의 날짜 비교를 바꾼다 |
| "설치 준비 완료"에서 "나중에" | 앱으로 돌아올 때(`onResume`)마다 다시 뜬다. 다운로드된 업데이트는 설치를 계속 유도하라는 Play 권장 동작 | 덜 보이게 하려면 다이얼로그 대신 스낵바(액션 "재시작")로 바꾼다 |
| 다운로드 중 앱 종료 | Play가 다운로드를 계속하고, 다음 실행 `onResume`에서 `DOWNLOADED`를 잡아 재시작 컨펌을 띄운다 | – |
| 디버그 빌드 | 업데이트 확인이 실패하거나 없음으로 와서 아무것도 안 뜬다 (`runCatching`) | – |

## 7. 확인 방법

- **컴파일로 확인할 수 있는 건 연결까지다.** 실제 다이얼로그·다운로드는 **Play에서 설치한 빌드**에서만 동작한다. 실기기 확인은 사용자가 한다.
- **내부 앱 공유(Internal app sharing)** 로 확인한다.
  1. versionCode가 낮은 빌드와 높은 빌드를 둘 다 내부 앱 공유에 올린다.
  2. 기기의 Play 스토어 설정에서 "내부 앱 공유"를 켠다.
  3. 낮은 빌드 링크로 설치 → 높은 빌드 링크를 열기만 하고(설치 X) → 앱 실행.
  4. "업데이트 안내" → 업데이트 → 다운로드 → "설치 준비 완료" → 재시작 순서로 뜨는지 본다.
- 내부 테스트 트랙으로도 확인할 수 있다. 어느 쪽이든 **versionCode가 올라가 있어야** 업데이트로 인식된다.
- 단위 테스트가 필요하면 `com.google.android.play.core.appupdate.testing.FakeAppUpdateManager`를 주입해 `setUpdateAvailable()` → `userAcceptsUpdate()` → `downloadStarts()` → `downloadCompletes()` 순서로 상태 전이를 검증한다.

## 8. 다른 프로젝트에 심는 순서

1. `libs.versions.toml`에 `appUpdate` 버전·라이브러리 2개, `app/build.gradle.kts`에 `implementation` 2줄 추가 (1장)
2. `app/.../update/`에 파일 5개 복사, 패키지 변경 (2·3장). 하루 한 번 제한용으로 그 앱의 기기 설정 DataStore · Repository에 `updatePromptDismissedDate` 읽기 · 쓰기를 추가한다
3. DI에 `AppUpdateManager` single + `UpdateViewModel` 등록 (4장)
4. MainActivity에 런처 필드, `onCreate`의 `if (savedInstanceState == null) checkForUpdate()`, `onResume`의 `checkDownloadedUpdate()`, `ObserveAsEvents`, 확인 UI 두 개 추가 (5장)
5. 확인 UI는 그 앱의 표준 확인 컴포넌트로 고른다 (5장 "확인 UI 고르기"). 이벤트 수집 헬퍼가 없으면 `ObserveAsEvents`를 같이 옮긴다
6. 이 문서를 `docs/in-app-update.md`로 복사하고, 그 프로젝트의 CLAUDE.md에 항목을 추가한다 (9장)
7. 컴파일 확인. 실기기 확인은 내부 앱 공유로 사용자가 한다 (7장)

## 9. CLAUDE.md에 넣을 항목

CLAUDE.md에 번호 목록(`1.` `2.` …)이 있으면 **마지막 번호 다음**으로 붙인다. 9번까지 있으면 10번으로:

```markdown
10. **인앱 업데이트** — Play In-App Updates(FLEXIBLE, `appUpdate = "2.1.0"`). 앱 시작 시 확인(그 앱의 표준 확인 UI) → 수락하면 백그라운드 다운로드 → 끝나면 재시작 확인 후 설치. 컨펌 없이 업데이트·재시작하지 않는다. "업데이트 안내"를 미루면 그날은 다시 묻지 않는다. 판단은 `UpdateViewModel`, Play 호출은 MainActivity가 Event로 받아서 한다. 수정·이식 전에 [docs/in-app-update.md](./docs/in-app-update.md)를 본다.
```

"작업 전에 읽을 것" 같은 표 형식이면 행 하나로:

```markdown
| 인앱 업데이트 (Play In-App Updates) 수정, 다른 프로젝트로 이식 | [docs/in-app-update.md](./docs/in-app-update.md) |
```

## 확장 (지금은 안 함)

- **강제 업데이트**: 특정 versionCode 미만을 막아야 하면 Remote Config에 최소 versionCode를 두고, 그 미만이면 `AppUpdateType.IMMEDIATE` + 닫을 수 없는 확인 UI로 간다. Play 우선순위(`updatePriority()`)만으로 판단하면 출시 후 값을 못 바꾸므로 기준으로 쓰지 않는다.
- **안내 간격 늘리기**: 지금은 "업데이트 안내"를 미루면 다음 날 다시 묻는다. 더 늦추려면 저장한 날짜와 오늘의 차이로 비교하거나 `clientVersionStalenessDays()`(업데이트가 나온 지 며칠)를 함께 본다.
