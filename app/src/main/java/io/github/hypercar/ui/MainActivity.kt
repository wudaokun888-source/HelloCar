@file:Suppress("DEPRECATION")   // 平台 API / 旧图标名已废弃但当前无替代，统一在此抑制
package io.github.hypercar.ui

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.hypercar.R
import io.github.hypercar.bluetooth.ReconnectDiscoverability
import io.github.hypercar.bluetooth.SystemDiscoverabilityPrompt
import io.github.hypercar.bluetooth.SystemDiscoverabilityRequest
import io.github.hypercar.core.LinkState
import io.github.hypercar.headunit.HeadUnitProfiles
import io.github.hypercar.headunit.displayText
import io.github.hypercar.core.SessionSnapshot
import io.github.hypercar.perm.AppPermissions
import io.github.hypercar.perm.PermGroup
import io.github.hypercar.session.HelloCarRepo
import io.github.hypercar.session.SilentLaunchPolicy
import io.github.hypercar.session.StartupRequirements
import io.github.hypercar.settings.SettingsRevision
import io.github.hypercar.settings.SettingsStore
import io.github.hypercar.settings.ProjectionTarget
import io.github.hypercar.yadea.YadeaProjectionService
import java.lang.ref.WeakReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.hypercar.ui.screens.AboutScreen
import io.github.hypercar.ui.screens.DiagnosticsScreen
import io.github.hypercar.ui.screens.HomeScreen
import io.github.hypercar.ui.screens.SettingsScreen
import io.github.hypercar.ui.theme.AmberWarning
import io.github.hypercar.ui.theme.CoralError
import io.github.hypercar.ui.theme.DeepSpace
import io.github.hypercar.ui.theme.ElectricCyan
import io.github.hypercar.ui.theme.HelloCarBackground
import io.github.hypercar.ui.theme.HelloCarTheme
import io.github.hypercar.ui.theme.MintGreen
import io.github.hypercar.ui.components.GlassLighting
import io.github.hypercar.ui.components.LiquidGlassNavBar
import io.github.hypercar.ui.components.LiquidGlassNavItem
import io.github.hypercar.ui.components.LocalFloatingNavBarClearance
import io.github.hypercar.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import io.github.hypercar.ui.theme.TextSecondary

/** 单 Activity：底部三 Tab（主页 / 设置 / 诊断），state-based 切换，无需 navigation-compose。 */
class MainActivity : ComponentActivity() {
    internal companion object {
        const val ACTION_SHOW_PROJECTION = "io.github.hypercar.SHOW_PROJECTION"

        private val resumedCount = java.util.concurrent.atomic.AtomicInteger(0)
        private var startedCount = 0

        /** True while a MainActivity instance is resumed (foreground). */
        val isResumed: Boolean get() = resumedCount.get() > 0
    }

    // Track the phone window independently of the projected CarHomeActivity. A permission
    // dialog or a multi-window focus change can pause an activity that is still visible.
    override fun onStart() {
        super.onStart()
        if (++startedCount == 1) HelloCarRepo.onPhoneUiVisibility(true)
    }

    override fun onStop() {
        if (--startedCount == 0 && !isChangingConfigurations) HelloCarRepo.onPhoneUiVisibility(false)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        resumedCount.incrementAndGet()
        if (io.github.hypercar.carui.CarUiSettings.takeFallbackNotice()) {
            android.widget.Toast.makeText(this, R.string.theme_legacy_fallback, android.widget.Toast.LENGTH_LONG).show()
        }
    }

    override fun onPause() {
        resumedCount.updateAndGet { (it - 1).coerceAtLeast(0) }
        super.onPause()
    }

    private val projectionHomeRequest = mutableIntStateOf(0)
    private var homeTab = true

    // Decide on delivery, not on recomposition, resume, or a settings change. A locked
    // phone may not resume this Activity until well after an automation opened it.
    private fun handleLauncherIntent(intent: Intent, restored: Boolean = false) {
        when (SilentLaunchPolicy.launcherAction(intent.action, intent.flags, SettingsStore.silentLaunch,
                restored, homeTab, AppPermissions.wasPrompted(this))) {
            SilentLaunchPolicy.LauncherAction.ARM -> HelloCarRepo.connectOnLaunch(applicationContext)
            SilentLaunchPolicy.LauncherAction.NON_HOME -> HelloCarRepo.log("AUTO: silent-launch skipped reason=non_home_tab")
            SilentLaunchPolicy.LauncherAction.IGNORE -> Unit
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLauncherIntent(intent)
        if (intent.action == ACTION_SHOW_PROJECTION) projectionHomeRequest.intValue++
    }

    private enum class DiscoverabilityPhase { PERMISSION, READY, DIALOG }
    private class DiscoverabilityRequest(val stillWaiting: () -> Boolean, val state: SystemDiscoverabilityRequest) {
        var phase = DiscoverabilityPhase.PERMISSION
    }

    private var pendingDiscoverability: DiscoverabilityRequest? = null
    private val discoverabilityLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        pendingDiscoverability?.takeIf { it.phase == DiscoverabilityPhase.DIALOG }
            ?.let { finishDiscoverability(it, result.resultCode.coerceAtLeast(0)) }
    }
    private val advertisePermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val request = pendingDiscoverability?.takeIf { it.phase == DiscoverabilityPhase.PERMISSION }
            ?: return@registerForActivityResult
        if (!granted) finishDiscoverability(request, 0)
        else {
            request.phase = DiscoverabilityPhase.READY
            launchDiscoverabilityWhenResumed(request)
        }
    }

    private fun launchDiscoverabilityWhenResumed(request: DiscoverabilityRequest) {
        lifecycleScope.launch {
            lifecycle.withResumed {
                if (pendingDiscoverability === request && request.phase == DiscoverabilityPhase.READY) {
                    launchDiscoverability(request)
                }
            }
        }
    }

    private fun finishDiscoverability(request: DiscoverabilityRequest, seconds: Int?) {
        if (pendingDiscoverability !== request) return
        pendingDiscoverability = null
        request.state.finish(seconds)
    }

    private fun launchDiscoverability(request: DiscoverabilityRequest) {
        if (!request.stillWaiting() || isFinishing) {
            finishDiscoverability(request, null)
            return
        }
        request.phase = DiscoverabilityPhase.DIALOG
        runCatching {
            discoverabilityLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, request.state.durationSeconds))
            request.state.notePromptLaunched()
        }.onFailure {
            HelloCarRepo.log("BT-DISCOVERY: 系统可发现确认无法启动：${it.javaClass.simpleName}")
            finishDiscoverability(request, null)
        }
    }

    private suspend fun requestDiscoverability(stillWaiting: () -> Boolean, state: SystemDiscoverabilityRequest) =
        withContext(Dispatchers.Main.immediate) {
            if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) || isFinishing ||
                pendingDiscoverability != null || !stillWaiting() || !state.takeOwnership()) return@withContext
            val request = DiscoverabilityRequest(stillWaiting, state)
            pendingDiscoverability = request
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED) {
                launchDiscoverability(request)
            } else {
                runCatching {
                    advertisePermissionLauncher.launch(Manifest.permission.BLUETOOTH_ADVERTISE)
                    request.state.notePromptLaunched()
                }
                    .onFailure { finishDiscoverability(request, null) }
            }
        }

    @Suppress("DEPRECATION")
    override fun onRetainCustomNonConfigurationInstance(): Any? = pendingDiscoverability

    override fun onDestroy() {
        if (!isChangingConfigurations) pendingDiscoverability?.let { finishDiscoverability(it, null) }
        pendingDiscoverability = null
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleLauncherIntent(intent, restored = savedInstanceState != null)
        if (intent.action == ACTION_SHOW_PROJECTION && savedInstanceState == null) projectionHomeRequest.intValue++
        // ActivityResultRegistry restores the in-flight result with these same launchers.
        pendingDiscoverability = lastCustomNonConfigurationInstance as? DiscoverabilityRequest
        pendingDiscoverability?.takeIf { it.phase == DiscoverabilityPhase.READY }?.let(::launchDiscoverabilityWhenResumed)
        // 沉浸式：edge-to-edge + 透明状态栏，深空背景直铺到系统栏后面
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val host = WeakReference(this)
        val systemPrompt: SystemDiscoverabilityPrompt = { stillWaiting, request ->
            host.get()?.requestDiscoverability(stillWaiting, request)
        }
        setContent {
            val themeMode = remember(SettingsRevision.value) { SettingsStore.appThemeMode }
            HelloCarTheme(mode = themeMode) {
                val dark = io.github.hypercar.ui.theme.LocalAppPalette.current.dark
                SideEffect {
                    window.statusBarColor = android.graphics.Color.TRANSPARENT
                    window.navigationBarColor = android.graphics.Color.TRANSPARENT
                    WindowInsetsControllerCompat(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
                MainContent(
                    onHomeTab = { homeTab = it },
                    projectionHomeRequest = projectionHomeRequest.intValue,
                    onStart = { HelloCarRepo.connect(applicationContext, systemPrompt) },
                    systemPrompt = systemPrompt,
                )
            }
        }
    }
}

private enum class AppTab(@androidx.annotation.StringRes val title: Int, val icon: ImageVector) {
    Home(R.string.phone_home, Icons.Rounded.Home),
    Settings(R.string.phone_settings, Icons.Rounded.Settings),
    Diagnostics(R.string.phone_diagnostics, Icons.Rounded.BugReport),
    About(R.string.phone_about, Icons.Rounded.Info),
}

@Composable
private fun <T> collectSessionSlice(select: (SessionSnapshot) -> T): androidx.compose.runtime.State<T> {
    // Seed once on entry. Filter frequent pipeline and log updates before they
    // reach Compose, and resume from the current snapshot with the lifecycle.
    val snapshots = HelloCarRepo.snapshots
    val initial = remember(select) { select(snapshots.value) }
    val changes = remember(select) { snapshots.map { select(it) }.distinctUntilChanged() }
    return changes.collectAsStateWithLifecycle(initialValue = initial)
}

@Composable
private fun MainContent(projectionHomeRequest: Int, onStart: () -> Unit, systemPrompt: SystemDiscoverabilityPrompt,
                        onHomeTab: (Boolean) -> Unit) {
    val context = LocalContext.current
    LocalConfiguration.current // The activity handles locale changes without recreation.
    val rawCarLink by collectSessionSlice { it.link }
    val connected = rawCarLink as? LinkState.Connected
    val profileId = connected?.fallbackProfileId
    val nameProfile = remember(profileId, SettingsRevision.value) {
        if (profileId == null) null else HeadUnitProfiles.selection().let {
            (it.profile ?: it.lockedProfile)?.takeIf { profile -> profile.id == profileId }
        }
    }
    val carLink = if (connected != null && nameProfile != null) {
        connected.copy(carName = nameProfile.displayText(context).label)
    } else rawCarLink
    val dashboardState by YadeaProjectionService.sessionState.collectAsStateWithLifecycle()
    val yadea = when (val link = dashboardState.link) {
        is LinkState.Connected -> dashboardState.copy(link = link.copy(carName = stringResource(R.string.status_yadea)))
        else -> dashboardState
    }
    val target = remember(SettingsRevision.value) { SettingsStore.projectionTarget }
    val showingYadea = target == ProjectionTarget.Yadea || yadea.active
    val browser by io.github.hypercar.webcast.BrowserProjectionService.state.collectAsStateWithLifecycle()
    val showingBrowser = target == ProjectionTarget.Browser || browser.run != null
    val currentLink = when {
        showingBrowser -> browser.link
        showingYadea -> yadea.link
        else -> carLink
    }
    val projectionBusy = currentLink is LinkState.Connected || currentLink is LinkState.Negotiating ||
        currentLink is LinkState.Stopping
    // 权限快照：permVersion 变更即重算（申请结果回来后、或从系统设置返回时）
    var permVersion by remember { mutableIntStateOf(0) }
    var resumedOnce by remember { mutableStateOf(false) }
    val permissions = remember(permVersion) { AppPermissions.summary(context) }
    val locationServiceOn = remember(permVersion) { AppPermissions.isLocationServiceOn(context) }

    // 从系统设置页返回（用户手动开权限/自启动/电池）后刷新清单
    val lifecycleOwner = LocalLifecycleOwner.current
    var startup by remember { mutableStateOf(StartupRequirements.read(context)) }
    val shizukuState by io.github.hypercar.shizuku.ShizukuTools.status.collectAsStateWithLifecycle()
    LaunchedEffect(lifecycleOwner, permVersion, SettingsRevision.value, shizukuState) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                val next = withContext(Dispatchers.IO) { StartupRequirements.read(context) }
                if (next != startup) startup = next
                delay(if (next.manualReady) 5_000L else 2_000L)
            }
        }
    }
    LaunchedEffect(startup) {
        HelloCarRepo.refreshSystemState()
    }
    LaunchedEffect(startup.automaticReady) {
        if (SettingsStore.autoConnect) {
            HelloCarRepo.startAutomaticListening(context)
        }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                io.github.hypercar.shizuku.ShizukuTools.refresh(context)
                permVersion++
                resumedOnce = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permVersion++
        // 降级模式的连接预检也依赖这些权限，结果回来后刷新 Repo 快照
        HelloCarRepo.onDegradedPermissionResult()
    }

    // 首启自动申请一次权限：HyperOS 对侧载应用默认拒绝通知等，
    // 不主动申请用户根本不知道要授权。必须等 Activity 真正 RESUMED 再弹，
    // 否则系统会直接丢弃请求。
    LaunchedEffect(resumedOnce) {
        if (!resumedOnce || AppPermissions.wasPrompted(context)) return@LaunchedEffect
        AppPermissions.markPrompted(context)
        val all = AppPermissions.missingForPermissionSetup(context,
            !showingBrowser && !showingYadea && SettingsStore.carSourceSelected && SettingsStore.carSource == "car_ui")
        if (all.isEmpty()) return@LaunchedEffect
        delay(300)
        permissionLauncher.launch(all)
    }

    fun requestGroup(group: PermGroup) {
        val perms = AppPermissions.perms(group)
        if (perms.isNotEmpty()) permissionLauncher.launch(perms)
    }

    UpdateDialogs()

    // V4「Pilot」外壳：取消底部 Tab。首页是一屏仪表盘，所有二级页收进设置抽屉。
    var openSheet by rememberSaveable { mutableStateOf<String?>(null) }
    var diagnosticsOpen by rememberSaveable { mutableStateOf(false) }
    var aboutOpen by rememberSaveable { mutableStateOf(false) }
    val session by HelloCarRepo.snapshots.collectAsStateWithLifecycle()

    LaunchedEffect(projectionHomeRequest) {
        if (projectionHomeRequest > 0) {
            openSheet = null
            diagnosticsOpen = false
            aboutOpen = false
        }
    }
    SideEffect { onHomeTab(openSheet == null) }

    val selectionForHeader = remember(SettingsRevision.value) { HeadUnitProfiles.selection() }
    val headerProfile = selectionForHeader.displayLabel(context)
    val headerBadge = (selectionForHeader.profile ?: selectionForHeader.lockedProfile)?.badgeKey.orEmpty()
    val palette = io.github.hypercar.ui.theme.LocalAppPalette.current
    val statusWord: String
    val statusColor: androidx.compose.ui.graphics.Color
    when (val link = currentLink) {
        is LinkState.Connected -> {
            statusWord = link.carName.takeIf { it.isNotBlank() } ?: stringResource(R.string.phone_connected)
            statusColor = palette.success
        }
        is LinkState.Negotiating -> {
            statusWord = stringResource(if (link.mfiRejected) R.string.phone_mfi_failed else R.string.phone_negotiating)
            statusColor = palette.accent
        }
        is LinkState.Failed -> {
            statusWord = stringResource(R.string.phone_connection_failed)
            statusColor = palette.error
        }
        is LinkState.Stopping -> {
            statusWord = stringResource(R.string.phone_disconnecting_status)
            statusColor = palette.warning
        }
        is LinkState.Idle -> {
            statusWord = stringResource(R.string.phone_standby)
            statusColor = palette.secondaryText
        }
    }
    fun openPage(page: io.github.hypercar.ui.v4.PilotPage) { openSheet = page.name }

    Box(modifier = Modifier.fillMaxSize()) {
        HelloCarBackground()
        CompositionLocalProvider(LocalFloatingNavBarClearance provides 12.dp) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                io.github.hypercar.ui.v4.PilotTopBar(
                    profileLabel = headerProfile,
                    badgeKey = headerBadge,
                    statusWord = statusWord,
                    statusColor = statusColor,
                    onOpenProfile = { openPage(io.github.hypercar.ui.v4.PilotPage.Car) },
                    onOpenSettings = { openPage(io.github.hypercar.ui.v4.PilotPage.Root) },
                )
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        showingBrowser -> io.github.hypercar.webcast.BrowserHome(browser)
                        showingYadea -> io.github.hypercar.ui.screens.YadeaHomeScreen(startup, yadea)
                        else -> CarHomeTab(
                            startup = startup,
                            onRefreshSetup = { permVersion++ },
                            onStart = onStart,
                            systemPrompt = systemPrompt,
                            onRequestDegradedPermission = {
                                permissionLauncher.launch(HelloCarRepo.degradedPermissionsToRequest())
                            },
                            permissions = permissions,
                            locationServiceOn = locationServiceOn,
                            onRequestPermission = { requestGroup(it) },
                            onRequestAllPermissions = {
                                val all = AppPermissions.missingForPermissionSetup(context, startup.source == "car_ui")
                                if (all.isNotEmpty()) permissionLauncher.launch(all)
                            },
                            onOpenOverlay = { AppPermissions.openOverlaySettings(context) },
                            onBatteryOptimization = { AppPermissions.requestIgnoreBatteryOptimizations(context) },
                            onAutostart = {
                                if (!AppPermissions.openAutostartSettings(context)) AppPermissions.openAppDetails(context)
                            },
                            onOpenShizukuSettings = { openPage(io.github.hypercar.ui.v4.PilotPage.Permissions) },
                            onOpenPage = ::openPage,
                        )
                    }
                }
            }
        }

        val sheetPage = openSheet?.let { name ->
            io.github.hypercar.ui.v4.PilotPage.entries.firstOrNull { it.name == name }
        }
        if (sheetPage != null) {
            io.github.hypercar.ui.v4.PilotSettingsSheet(
                startup = startup,
                snapshot = session,
                permissions = permissions,
                linkConnected = projectionBusy,
                initialPage = sheetPage,
                onRefreshSetup = { permVersion++ },
                onStop = { HelloCarRepo.disconnect(session.connectionAttemptId) },
                onOpenDiagnostics = { openSheet = null; diagnosticsOpen = true },
                onOpenAbout = { openSheet = null; aboutOpen = true },
                onDismiss = { openSheet = null },
            )
        }
        if (diagnosticsOpen) {
            PilotOverlaySheet(onDismiss = { diagnosticsOpen = false }) { DiagnosticsTab() }
        }
        if (aboutOpen) {
            PilotOverlaySheet(onDismiss = { aboutOpen = false }) { AboutScreen() }
        }
    }
}

/**
 * V4 全屏浮层：诊断与关于从底部 Tab 搬进抽屉后，仍以独立浮层打开，
 * 保证长列表、搜索框和导出按钮的可用高度不缩水。
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun PilotOverlaySheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
        // 浮层实底：colorScheme.surface 在浅色主题下是 87% 半透明 panel，长列表滚动时会透底字。
        containerColor = io.github.hypercar.ui.theme.SurfaceDialog,
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                androidx.compose.material3.TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.phone_done), style = io.github.hypercar.ui.theme.HigType.headline)
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
    }
}


@Composable
private fun CarHomeTab(
    startup: io.github.hypercar.session.StartupReadiness,
    onRefreshSetup: () -> Unit,
    onStart: () -> Unit,
    systemPrompt: SystemDiscoverabilityPrompt,
    onRequestDegradedPermission: () -> Unit,
    permissions: io.github.hypercar.perm.PermissionSummary,
    locationServiceOn: Boolean,
    onRequestPermission: (PermGroup) -> Unit,
    onRequestAllPermissions: () -> Unit,
    onOpenOverlay: () -> Unit,
    onBatteryOptimization: () -> Unit,
    onAutostart: () -> Unit,
    onOpenShizukuSettings: () -> Unit,
    onOpenPage: (io.github.hypercar.ui.v4.PilotPage) -> Unit,
) {
    val context = LocalContext.current
    val session by HelloCarRepo.snapshots.collectAsStateWithLifecycle()
    val connected = session.link as? LinkState.Connected
    val profileId = connected?.fallbackProfileId
    val nameProfile = remember(profileId, SettingsRevision.value) {
        if (profileId == null) null else HeadUnitProfiles.selection().let {
            (it.profile ?: it.lockedProfile)?.takeIf { profile -> profile.id == profileId }
        }
    }
    val snapshot = if (connected != null && nameProfile != null) {
        session.copy(link = connected.copy(carName = nameProfile.displayText(context).label))
    } else session
    val discoveryOffer by ReconnectDiscoverability.bmwInvitationOffer.collectAsStateWithLifecycle()
    val visibleConnectionAttempt = snapshot.connectionAttemptId
    io.github.hypercar.ui.v4.PilotHome(
        startup = startup,
        snapshot = snapshot,
        permissions = permissions,
        onStart = onStart,
        onStop = { HelloCarRepo.disconnect(visibleConnectionAttempt) },
        onMakeDiscoverable = discoveryOffer?.takeIf { it.attempt == visibleConnectionAttempt }
            ?.let { offer -> { offer.choose(systemPrompt) } },
        onOpenPage = onOpenPage,
    )
}

private data class DiagnosticsSnapshotSlice(
    val recentLogs: List<String>,
    val lastLogId: Long,
    val logRecording: Boolean,
    val lastExportPath: String?,
)

@Composable
private fun DiagnosticsTab() {
    val slice by collectSessionSlice {
        DiagnosticsSnapshotSlice(it.recentLogs, it.lastLogId, it.logRecording, it.lastExportPath)
    }
    DiagnosticsScreen(
        logs = slice.recentLogs,
        lastLogId = slice.lastLogId,
        recording = slice.logRecording,
        lastExportPath = slice.lastExportPath,
        onToggleRecording = { HelloCarRepo.setLogRecording(it) },
        onClearLogs = { HelloCarRepo.clearLogs() },
        onExport = { HelloCarRepo.exportLogs() },
    )
}

/**
 * 顶部标题区（V3）
 * ---------------------------------------------------------------------------
 * iOS 大标题版式：34pt 粗体标题 + 可选副标题（当前车机档案），
 * 右侧是一枚状态胶囊（色点 + 状态词），替代原有的黑色等宽字标条。
 * 之所以把状态放在标题右侧：车机名和「连没连上」是用户抬头第一眼要看的两个信息。
 */
@Composable
private fun AppHeader(
    title: String,
    subtitle: String?,
    link: LinkState,
    modifier: Modifier = Modifier,
) {
    val p = io.github.hypercar.ui.theme.LocalAppPalette.current
    val (dotColor, word) = when (link) {
        is LinkState.Connected -> p.success to (link.carName.takeIf { it.isNotBlank() }
            ?: stringResource(R.string.phone_connected))
        is LinkState.Negotiating -> (if (link.mfiRejected) p.error else p.accent) to
            stringResource(if (link.mfiRejected) R.string.phone_mfi_failed else R.string.phone_negotiating)
        is LinkState.Failed -> p.error to stringResource(R.string.phone_connection_failed)
        is LinkState.Stopping -> p.warning to stringResource(R.string.phone_disconnecting_status)
        is LinkState.Idle -> p.secondaryText to stringResource(R.string.phone_standby)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(p.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 20.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = io.github.hypercar.ui.theme.HigType.largeTitle,
                    color = p.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = io.github.hypercar.ui.theme.HigType.footnote,
                        color = p.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Row(
                modifier = Modifier
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(io.github.hypercar.ui.theme.HigRadius.capsule))
                    .background(dotColor.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(7.dp).background(dotColor, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = word,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    ),
                    color = dotColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 132.dp),
                )
            }
        }
    }
}
