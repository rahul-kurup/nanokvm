package org.nanokvm.mobile.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.separatingHorizontalHingeBounds
import androidx.compose.material3.adaptive.separatingVerticalHingeBounds
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.nanokvm.mobile.R
import org.nanokvm.mobile.clipboard.ClipboardGateway
import org.nanokvm.mobile.clipboard.ClipboardPayload
import org.nanokvm.mobile.clipboard.ClipboardPayloadAnalysis
import org.nanokvm.mobile.clipboard.ClipboardPayloadAnalyzer
import org.nanokvm.mobile.clipboard.ClipboardReadResult
import org.nanokvm.mobile.clipboard.ClipboardRejectionReason
import org.nanokvm.mobile.clipboard.ClipboardTextWarning
import org.nanokvm.mobile.clipboard.PasteConfirmationRequest
import org.nanokvm.mobile.clipboard.PasteTargetBinding
import org.nanokvm.mobile.clipboard.browserTextAddress
import org.nanokvm.mobile.clipboard.canUseBrowser
import org.nanokvm.mobile.clipboard.typingIssue
import org.nanokvm.mobile.data.HostProfile
import org.nanokvm.mobile.data.DEFAULT_QUICK_ZOOM_PERCENT
import org.nanokvm.mobile.data.DEFAULT_SCROLL_SENSITIVITY
import org.nanokvm.mobile.data.MAX_SCROLL_SENSITIVITY
import org.nanokvm.mobile.data.MIN_SCROLL_SENSITIVITY
import org.nanokvm.mobile.data.normalizeScrollSensitivity
import org.nanokvm.mobile.runtime.BackendSession
import org.nanokvm.mobile.runtime.ApprovedAdministrationDestination
import org.nanokvm.mobile.runtime.ApprovedCoreDestination
import org.nanokvm.mobile.runtime.ApprovedOperatorDestination
import org.nanokvm.mobile.runtime.ApprovedPasteRequest
import org.nanokvm.mobile.runtime.ApprovedPhase3Destination
import org.nanokvm.mobile.runtime.ApprovedPicoClawDestination
import org.nanokvm.mobile.runtime.ConnectionState
import org.nanokvm.mobile.runtime.ConsoleMessage
import org.nanokvm.mobile.runtime.isSessionUsable
import org.nanokvm.mobile.runtime.SpeakerState
import org.nanokvm.mobile.runtime.ConsoleFeatureBundle
import org.nanokvm.mobile.runtime.KeyboardLayout
import org.nanokvm.mobile.runtime.DesktopRequest
import org.nanokvm.mobile.runtime.DesktopSettings
import org.nanokvm.mobile.runtime.MinimalModeShortcuts
import org.nanokvm.mobile.runtime.MouseButton
import org.nanokvm.mobile.runtime.Phase3Surface
import org.nanokvm.mobile.runtime.NanoKvmOfflineUpdateGateway
import org.nanokvm.mobile.runtime.NanoKvmOfflineUpdatePhase
import org.nanokvm.mobile.runtime.NanoKvmOfflineUpdateUiState
import org.nanokvm.mobile.platform.NanoKvmOfflineUpdateDocumentSource
import org.nanokvm.mobile.runtime.RemoteInputSink
import org.nanokvm.mobile.runtime.RemoteKey
import org.nanokvm.mobile.ui.components.remoteKeyForAndroidKeyCode
import org.nanokvm.mobile.runtime.RemotePastePhase
import org.nanokvm.mobile.runtime.VideoSurfaceSink
import org.nanokvm.mobile.runtime.PowerAction
import org.nanokvm.mobile.runtime.VideoSettings
import org.nanokvm.mobile.runtime.VideoTransportPreference
import org.nanokvm.mobile.runtime.toProtocolLayout
import org.nanokvm.mobile.ui.displayText
import org.nanokvm.mobile.ui.progressText
import org.nanokvm.mobile.ui.components.ConnectionPulse
import org.nanokvm.mobile.ui.components.ConsoleKeyboard
import org.nanokvm.mobile.ui.components.ImmersiveModeEffect
import org.nanokvm.mobile.ui.components.LocalEscapeKeyInterceptor
import org.nanokvm.mobile.ui.components.PointerMode
import org.nanokvm.mobile.ui.components.RemoteScrollPad
import org.nanokvm.mobile.ui.components.RemoteViewport
import org.nanokvm.mobile.ui.components.ViewportAction
import org.nanokvm.mobile.ui.components.ViewportCommand
import org.nanokvm.mobile.ui.input.ContextInvalidatingInputSink
import org.nanokvm.mobile.ui.input.DesktopChoice
import org.nanokvm.mobile.ui.input.KeyboardContextBoundary
import org.nanokvm.mobile.ui.input.PointerCaptureController
import org.nanokvm.mobile.ui.input.PointerCaptureReleaseReason
import org.nanokvm.mobile.ui.input.PointerCaptureState
import org.nanokvm.mobile.ui.components.PoliteStatus
import org.nanokvm.mobile.ui.theme.ConsoleMaterialTheme
import org.nanokvm.mobile.ui.theme.LocalConsoleColorScheme
import org.nanokvm.mobile.ui.theme.microphoneGlass
import org.nanokvm.protocol.NanoKvmCapability
import org.nanokvm.protocol.NanoKvmCapabilitySupport

private sealed interface ConsoleOverlay {
    data object None : ConsoleOverlay
    data object VideoSettings : ConsoleOverlay
    data object ScrollSettings : ConsoleOverlay
    data object MicrophoneShortcuts : ConsoleOverlay
    data object PowerMenu : ConsoleOverlay
    data object MoreMenu : ConsoleOverlay
    data object DeviceInfo : ConsoleOverlay
    data object VirtualMedia : ConsoleOverlay
    data object WakeOnLan : ConsoleOverlay
    data object Administration : ConsoleOverlay
    data object OfflineUpdate : ConsoleOverlay
    data object Automation : ConsoleOverlay
    data object OperatorTools : ConsoleOverlay
    data object PicoClaw : ConsoleOverlay
}

private val consoleOverlaySaver = Saver<ConsoleOverlay, Int>(
    save = { overlay -> overlay.saveableCode },
    restore = { code -> code.toConsoleOverlay() },
)

private val pointerModeSaver = Saver<PointerMode, String>(
    save = { mode ->
        if (mode == PointerMode.Captured) PointerMode.Trackpad.name else mode.name
    },
    restore = { saved ->
        PointerMode.entries.firstOrNull { it.name == saved }
            ?.takeUnless { it == PointerMode.Captured }
            ?: PointerMode.Trackpad
    },
)

private val ConsoleOverlay.saveableCode: Int
    get() = when (this) {
        ConsoleOverlay.None -> 0
        ConsoleOverlay.VideoSettings -> 1
        ConsoleOverlay.ScrollSettings -> 2
        ConsoleOverlay.PowerMenu -> 3
        ConsoleOverlay.MoreMenu -> 4
        ConsoleOverlay.DeviceInfo -> 5
        ConsoleOverlay.VirtualMedia -> 6
        ConsoleOverlay.WakeOnLan -> 7
        ConsoleOverlay.Administration -> 8
        ConsoleOverlay.OfflineUpdate -> 9
        ConsoleOverlay.Automation -> 10
        ConsoleOverlay.OperatorTools -> 11
        ConsoleOverlay.PicoClaw -> 12
        ConsoleOverlay.MicrophoneShortcuts -> 13
    }

private fun Int.toConsoleOverlay(): ConsoleOverlay = when (this) {
    1 -> ConsoleOverlay.VideoSettings
    2 -> ConsoleOverlay.ScrollSettings
    3 -> ConsoleOverlay.PowerMenu
    4 -> ConsoleOverlay.MoreMenu
    5 -> ConsoleOverlay.DeviceInfo
    6 -> ConsoleOverlay.VirtualMedia
    7 -> ConsoleOverlay.WakeOnLan
    8 -> ConsoleOverlay.Administration
    9 -> ConsoleOverlay.OfflineUpdate
    10 -> ConsoleOverlay.Automation
    11 -> ConsoleOverlay.OperatorTools
    12 -> ConsoleOverlay.PicoClaw
    13 -> ConsoleOverlay.MicrophoneShortcuts
    else -> ConsoleOverlay.None
}

private fun ConsoleOverlay.dismissSessionBoundOverlay(): ConsoleOverlay = when (this) {
    ConsoleOverlay.MicrophoneShortcuts,
    ConsoleOverlay.VirtualMedia,
    ConsoleOverlay.WakeOnLan,
    ConsoleOverlay.DeviceInfo,
    ConsoleOverlay.Administration,
    ConsoleOverlay.OperatorTools,
    ConsoleOverlay.PicoClaw,
    ConsoleOverlay.Automation,
    -> ConsoleOverlay.None
    else -> this
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun ConsoleScreen(
    profile: HostProfile,
    session: BackendSession,
    input: RemoteInputSink,
    videoSurface: VideoSurfaceSink,
    features: ConsoleFeatureBundle,
    onDisconnect: () -> Unit,
    onReauthenticate: () -> Unit = onDisconnect,
    sessionDraftOwner: ConsoleSessionDraftOwner,
    clipboardGateway: ClipboardGateway,
    pendingSharedPaste: ClipboardPayload? = null,
    onSharedPasteConsumed: (ClipboardPayload) -> Unit,
    sensitiveWorkGeneration: Long = 0,
    readSensitiveWorkGeneration: (() -> Long)? = null,
    defaultKeyboardLayout: KeyboardLayout = KeyboardLayout.Us,
    onKeyboardDefaultChange: (KeyboardLayout) -> Unit = {},
    defaultTrackpad: Boolean = true,
    onTrackpadDefaultChange: (Boolean) -> Unit = {},
    scrollSensitivity: Float = DEFAULT_SCROLL_SENSITIVITY,
    onScrollSensitivityChange: (Float) -> Unit,
    quickZoomPercent: Int = DEFAULT_QUICK_ZOOM_PERCENT,
    onQuickZoomPercentChange: (Int) -> Unit = {},
    showPanBarInstructions: Boolean = false,
    onShowPanBarInstructionsChange: (Boolean) -> Unit = {},
    skipMicrophoneConfirmation: Boolean = false,
    onSkipMicrophoneConfirmationChange: (Boolean) -> Unit = {},
    desktopSettings: DesktopSettings = DesktopSettings(),
    onDesktopSettingsChange: (DesktopSettings) -> Unit = {},
    minimalModeShortcuts: MinimalModeShortcuts = MinimalModeShortcuts.Default,
    onMinimalModeShortcutsChange: (MinimalModeShortcuts) -> Unit = {},
    mjpegFrameDetectionEnabled: Boolean = false,
    onMjpegFrameDetectionEnabledChange: (Boolean) -> Unit,
    passwordChangeInProgress: Boolean = false,
    canProtectPassword: Boolean = false,
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfo(),
    onPasswordChange: (
        destination: ApprovedAdministrationDestination,
        username: String,
        password: CharArray,
        saveProtectedCredential: Boolean,
    ) -> Unit,
) = ConsoleMaterialTheme {
    val drafts = sessionDraftOwner
    val keyboardContextBoundary = remember { KeyboardContextBoundary() }
    val contextualInput = remember(input, keyboardContextBoundary) {
        ContextInvalidatingInputSink(input, keyboardContextBoundary)
    }
    val correctionContextKey = remember(
        profile.id,
        profile.authority,
        session.sessionGeneration,
        sensitiveWorkGeneration,
        session.connection.isSessionUsable,
    ) {
        KeyboardCorrectionContextKey(
            profileId = profile.id,
            authority = profile.authority,
            sessionGeneration = session.sessionGeneration,
            sensitiveWorkGeneration = sensitiveWorkGeneration,
            sessionUsable = session.connection.isSessionUsable,
        )
    }
    val coreControls = features.core
    val applianceControls = features.appliance != null
    val phase3Controls = features.phase3
    val administrationControls = features.administration
    val operatorControls = features.operator
    val picoClawControls = features.picoClaw
    val operatorState = operatorControls?.operatorState?.collectAsStateWithLifecycle()
    val picoClawState = picoClawControls?.picoClawState?.collectAsStateWithLifecycle()
    val automationOwner = features.automation
    val offlineUpdateOwner = features.offlineUpdate
    var pointerMode by rememberSaveable(stateSaver = pointerModeSaver) {
        mutableStateOf(if (defaultTrackpad) PointerMode.Trackpad else PointerMode.Direct)
    }
    val pointerCaptureController = remember { PointerCaptureController() }
    val pointerCaptureState = pointerCaptureController.state
    var keyboardVisible by rememberSaveable { mutableStateOf(false) }
    var keyboardLayout by rememberSaveable { mutableStateOf(defaultKeyboardLayout) }
    var viewNavigationVisible by rememberSaveable { mutableStateOf(true) }
    var trackpadDragging by remember(session.inputReleaseGeneration, session.sessionGeneration) { mutableStateOf(false) }
    var controlsExpanded by rememberSaveable { mutableStateOf(false) }
    var fitRequest by rememberSaveable(
        profile.id,
        profile.authority,
        session.sessionGeneration,
    ) { mutableIntStateOf(0) }
    var viewportCommandSequence by remember { mutableIntStateOf(0) }
    var viewportCommand by remember { mutableStateOf<ViewportCommand?>(null) }
    var overlay by rememberSaveable(stateSaver = consoleOverlaySaver) {
        mutableStateOf<ConsoleOverlay>(ConsoleOverlay.None)
    }
    LaunchedEffect(features, overlay) {
        val available = when (overlay) {
            ConsoleOverlay.PowerMenu, ConsoleOverlay.VideoSettings, ConsoleOverlay.DeviceInfo -> applianceControls
            ConsoleOverlay.VirtualMedia, ConsoleOverlay.WakeOnLan -> phase3Controls != null
            ConsoleOverlay.OfflineUpdate -> offlineUpdateOwner != null
            ConsoleOverlay.Automation -> automationOwner != null
            ConsoleOverlay.OperatorTools -> operatorControls != null
            ConsoleOverlay.Administration -> administrationControls != null
            ConsoleOverlay.PicoClaw -> picoClawControls != null
            ConsoleOverlay.MicrophoneShortcuts -> features.microphone != null
            else -> true
        }
        if (!available) overlay = ConsoleOverlay.None
    }
    val offlineDocumentHandoff = drafts.offlineDocumentHandoff
    val pendingDocument = offlineDocumentHandoff.pending
    val currentSensitiveWorkGeneration by rememberUpdatedState(sensitiveWorkGeneration)
    fun liveSensitiveGeneration(): Long =
        readSensitiveWorkGeneration?.invoke() ?: currentSensitiveWorkGeneration
    val context = LocalContext.current
    val resources = LocalResources.current
    val offlineDocumentLauncher = key(profile.id, profile.authority) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val intent = drafts.takeOfflinePickerIntent() ?: return@rememberLauncherForActivityResult
            val resultGeneration = liveSensitiveGeneration()
            if (intent.profileId != profile.id || intent.authority != profile.authority ||
                resultGeneration - intent.sensitiveWorkGeneration !in 0L..1L ||
                offlineUpdateOwner == null
            ) {
                return@rememberLauncherForActivityResult
            }
            offlineDocumentHandoff.stage(
                intent,
                resultGeneration,
                uri?.let { NanoKvmOfflineUpdateDocumentSource.select(context.contentResolver, it) },
            )
            offlineUpdateOwner.setOfflineUpdateSurfaceVisible(true)
            overlay = ConsoleOverlay.OfflineUpdate
        }
    }
    val closeOfflineUpdate = {
        drafts.takeOfflinePickerIntent()
        offlineDocumentHandoff.clear()
        if (overlay == ConsoleOverlay.OfflineUpdate) overlay = ConsoleOverlay.None
        offlineUpdateOwner?.setOfflineUpdateSurfaceVisible(false)
        Unit
    }
    val chooseOfflineUpdateDocument = choose@{
        if (drafts.offlinePickerIntent != null) return@choose Unit
        drafts.offlinePickerIntent = OfflineUpdatePickerIntent(profile.id, profile.authority, liveSensitiveGeneration())
        try {
            offlineDocumentLauncher.launch(OFFLINE_UPDATE_MIME_TYPES)
        } catch (_: RuntimeException) {
            drafts.takeOfflinePickerIntent()
            offlineUpdateOwner?.currentOfflineUpdateGateway()?.rejectDocumentSelection()
        }
        Unit
    }
    var immersiveMode by rememberSaveable { mutableStateOf(false) }
    var immersiveEscapeInProgress by remember { mutableStateOf(false) }
    val consoleFocusRequester = remember { FocusRequester() }
    val immersiveEscape = remember { LocalEscapeKeyInterceptor() }
    var pendingPhase3Action by remember { mutableStateOf<PendingPhase3Action?>(null) }
    var pasteRequest by remember { mutableStateOf<PendingClipboardPaste?>(null) }
    var pasteError by remember { mutableStateOf<String?>(null) }
    var revealSensitivePaste by remember { mutableStateOf(false) }
    var observedSensitiveWorkGeneration by remember {
        mutableLongStateOf(sensitiveWorkGeneration)
    }
    // A destructive confirmation is deliberately ephemeral. It must not be restored into a new
    // Activity instance or survive a connection-generation transition where its destination could
    // otherwise silently change underneath the dialog.
    var pendingPowerAction by remember { mutableStateOf<PendingPowerAction?>(null) }
    var disconnectConfirmationVisible by remember { mutableStateOf(false) }
    val pasteUnavailableMessage = stringResource(R.string.console_clipboard_unavailable)
    val pasteEmptyMessage = stringResource(R.string.console_clipboard_empty)
    val pasteRejectedMessage = stringResource(R.string.console_clipboard_rejected)
    val pasteTooLargeMessage = stringResource(
        R.string.console_clipboard_too_long,
        ClipboardPayloadAnalyzer.MAX_RETAINED_PASTE_BYTES,
    )
    val pasteDisconnectedMessage = stringResource(R.string.console_clipboard_connect_first)
    val pasteSessionChangedMessage = stringResource(R.string.console_clipboard_session_changed)
    val currentPasteTarget = PasteTargetBinding(
        profileId = profile.id,
        destinationLabel = profile.name.ifBlank { profile.authority },
        authority = profile.authority,
        sessionGeneration = session.sessionGeneration,
    )
    val currentPhase3Destination = ApprovedPhase3Destination(
        profileId = profile.id,
        authority = profile.authority,
        sessionGeneration = session.sessionGeneration,
    )
    val currentCoreDestination = ApprovedCoreDestination(
        profileId = profile.id,
        authority = profile.authority,
        sessionGeneration = session.sessionGeneration,
    )
    val speaker = features.speaker?.let {
        speakerAction(it, currentCoreDestination, session.connection.isSessionUsable)
    }
    val microphone = features.microphone?.let {
        microphoneAction(
            controls = it,
            destination = currentCoreDestination,
            name = profile.name,
            connected = session.connection.isSessionUsable,
            skipConfirmation = skipMicrophoneConfirmation,
            onSkipConfirmationChange = onSkipMicrophoneConfirmationChange,
            shortcuts = minimalModeShortcuts,
            onEditShortcuts = {
                controlsExpanded = false
                overlay = ConsoleOverlay.MicrophoneShortcuts
            },
        ) {
            controlsExpanded = false
        }
    }
    // Minimal mode temporarily borrows the trackpad and full screen. Preserve both user settings.
    val minimal = microphone?.minimal == true
    val effectivePointerMode = if (minimal) PointerMode.Trackpad else pointerMode
    val fullScreen = immersiveMode || minimal
    fun exitFullScreen() {
        if (minimal) microphone.exitMinimal() else immersiveMode = false
    }
    ImmersiveModeEffect(fullScreen)
    val currentAdministrationDestination = ApprovedAdministrationDestination(
        profileId = profile.id,
        authority = profile.authority,
        sessionGeneration = session.sessionGeneration,
    )
    LaunchedEffect(currentPhase3Destination) {
        // Every confirmation belongs to the exact generation for which it was opened.
        pendingPhase3Action = null
    }
    val currentOperatorDestination = ApprovedOperatorDestination(
        profileId = profile.id,
        authority = profile.authority,
        sessionGeneration = session.sessionGeneration,
    )
    val currentPicoClawDestination = ApprovedPicoClawDestination(
        profileId = profile.id,
        authority = profile.authority,
        sessionGeneration = session.sessionGeneration,
    )
    val currentDraftSession = ConsoleDraftSession(
        profileId = profile.id,
        authority = profile.authority,
        sessionGeneration = session.sessionGeneration,
    )
    val phase3Surface = when (overlay) {
        ConsoleOverlay.VirtualMedia -> Phase3Surface.VirtualMedia
        ConsoleOverlay.WakeOnLan -> Phase3Surface.WakeOnLan
        else -> null
    }
    val administrationSurfaceVisible = overlay == ConsoleOverlay.Administration
    val offlineUpdateSurfaceVisible = overlay == ConsoleOverlay.OfflineUpdate
    val operatorSurfaceVisible = overlay == ConsoleOverlay.OperatorTools
    val automationSurfaceVisible = overlay == ConsoleOverlay.Automation
    val picoClawSurfaceVisible = overlay == ConsoleOverlay.PicoClaw
    DisposableEffect(phase3Surface, phase3Controls) {
        if (phase3Surface != null) phase3Controls?.setPhase3Surface(phase3Surface)
        onDispose {
            if (phase3Surface != null) phase3Controls?.setPhase3Surface(null)
        }
    }
    DisposableEffect(administrationSurfaceVisible, administrationControls) {
        if (administrationSurfaceVisible) {
            administrationControls?.setAdministrationSurfaceVisible(true)
        }
        onDispose {
            administrationControls?.setAdministrationSurfaceVisible(false)
        }
    }
    DisposableEffect(offlineUpdateSurfaceVisible, offlineUpdateOwner) {
        if (offlineUpdateSurfaceVisible) offlineUpdateOwner?.setOfflineUpdateSurfaceVisible(true)
        onDispose {
            offlineUpdateOwner?.setOfflineUpdateSurfaceVisible(false)
        }
    }
    DisposableEffect(operatorSurfaceVisible, operatorControls) {
        if (operatorSurfaceVisible) operatorControls?.setOperatorSurfaceVisible(true)
        onDispose {
            operatorControls?.setOperatorSurfaceVisible(false)
        }
    }
    LaunchedEffect(automationSurfaceVisible, automationOwner) {
        // The ViewModel retains AutomationDialogController across configuration recreation. A
        // DisposableEffect teardown would transiently background the gateway, invalidate the
        // retained catalogs/approvals, and then reattach a controller that appears usable but can
        // only reject commands. True background transitions are handled by AppViewModel and
        // MainActivity; here the lease follows an actual surface-visibility change only.
        automationOwner?.setAutomationSurfaceVisible(automationSurfaceVisible)
    }
    DisposableEffect(picoClawSurfaceVisible, picoClawControls) {
        if (picoClawSurfaceVisible) picoClawControls?.setPicoClawSurfaceVisible(true)
        onDispose {
            picoClawControls?.setPicoClawSurfaceVisible(false)
        }
    }
    LaunchedEffect(
        profile.id,
        profile.authority,
        session.connection,
        session.sessionGeneration,
    ) {
        pendingPhase3Action = null
        pendingPowerAction = null
        disconnectConfirmationVisible = false
        if (!session.connection.isSessionUsable) {
            keyboardVisible = false
            if (
                pointerMode == PointerMode.Captured ||
                pointerCaptureController.state != PointerCaptureState.Idle
            ) {
                // The capture host owns the one neutral remote-input release for this lifecycle.
                pointerCaptureController.release(PointerCaptureReleaseReason.SessionChanged)
            } else {
                contextualInput.releaseAllInput()
            }
            if (pointerMode == PointerMode.Captured) pointerMode = PointerMode.Trackpad
            if (
                session.connection == ConnectionState.Failed ||
                (offlineDocumentHandoff.pending == null && drafts.offlinePickerIntent == null)
            ) {
                closeOfflineUpdate()
            }
            overlay = overlay.dismissSessionBoundOverlay()
        }
    }
    val offlineUpdateGateway = if (offlineUpdateSurfaceVisible) {
        offlineUpdateOwner?.currentOfflineUpdateGateway()
    } else {
        null
    }
    LaunchedEffect(
        profile.id,
        profile.authority,
        offlineUpdateSurfaceVisible,
        session.connection,
        session.sessionGeneration,
        pendingDocument,
        sensitiveWorkGeneration,
        offlineUpdateGateway,
    ) {
        val document = pendingDocument ?: return@LaunchedEffect
        if (!document.matches(profile.id, profile.authority, liveSensitiveGeneration())) {
            offlineDocumentHandoff.clear()
        } else if (session.connection.isSessionUsable && offlineUpdateOwner != null &&
            sensitiveWorkGeneration == liveSensitiveGeneration()
        ) {
            if (!offlineUpdateSurfaceVisible) {
                overlay = ConsoleOverlay.OfflineUpdate
            } else {
                offlineUpdateOwner.setOfflineUpdateSurfaceVisible(true)
                offlineUpdateOwner.currentOfflineUpdateGateway()?.let { gateway ->
                    offlineDocumentHandoff.deliverTo(document, gateway)
                }
            }
        }
    }
    val requestClipboardPaste = {
        if (!session.connection.isSessionUsable) {
            pasteError = pasteDisconnectedMessage
        } else {
            when (val result = clipboardGateway.readDirectPlainText()) {
                is ClipboardReadResult.Available -> {
                    // The remote IME host must not reclaim focus from the local clipboard editor.
                    keyboardVisible = false
                    contextualInput.releaseAllInput()
                    revealSensitivePaste = false
                    pasteRequest = PendingClipboardPaste(
                        confirmation = PasteConfirmationRequest(result.payload, currentPasteTarget),
                        keyboardLayout = keyboardLayout,
                    )
                }
                is ClipboardReadResult.Empty -> pasteError = pasteEmptyMessage
                is ClipboardReadResult.Rejected -> pasteError = if (
                    result.reason == ClipboardRejectionReason.TooLarge
                ) {
                    pasteTooLargeMessage
                } else {
                    pasteRejectedMessage
                }
                ClipboardReadResult.Unavailable -> pasteError = pasteUnavailableMessage
            }
        }
    }
    LaunchedEffect(session.connection, session.sessionGeneration, profile.id) {
        val request = pasteRequest ?: return@LaunchedEffect
        if (
            !session.connection.isSessionUsable ||
            !request.confirmation.remainsBoundTo(currentPasteTarget)
        ) {
            pasteRequest = null
            revealSensitivePaste = false
        }
    }
    LaunchedEffect(sensitiveWorkGeneration) {
        if (observedSensitiveWorkGeneration != sensitiveWorkGeneration) {
            pasteRequest = null
            pasteError = null
            revealSensitivePaste = false
            pendingPhase3Action = null
            if (offlineDocumentHandoff.pending == null && drafts.offlinePickerIntent == null &&
                overlay == ConsoleOverlay.OfflineUpdate
            ) {
                overlay = ConsoleOverlay.None
            }
            overlay = overlay.dismissSessionBoundOverlay()
            observedSensitiveWorkGeneration = sensitiveWorkGeneration
        }
    }
    LaunchedEffect(minimal) {
        if (minimal) {
            keyboardContextBoundary.invalidate()
            keyboardVisible = false
            controlsExpanded = false
            if (trackpadDragging) {
                contextualInput.mouseButton(MouseButton.Left, false)
                trackpadDragging = false
            }
        }
    }
    LaunchedEffect(effectivePointerMode, session.sessionGeneration, session.connection.isSessionUsable) {
        if (session.connection.isSessionUsable) input.selectRelativePointer(effectivePointerMode != PointerMode.Direct)
    }
    LaunchedEffect(pointerCaptureState) {
        if (
            pointerMode == PointerMode.Captured &&
            pointerCaptureState == PointerCaptureState.Idle &&
            pointerCaptureController.lastReleaseReason != null
        ) {
            pointerMode = PointerMode.Trackpad
        }
    }
    // Never restore a query or an in-progress gesture into another session or Activity.
    var quickOpen by remember(currentCoreDestination, sensitiveWorkGeneration, session.connection, pendingSharedPaste) {
        mutableStateOf(false)
    }
    val hardwareKeyboardEnabled = session.connection.isSessionUsable && !keyboardVisible && !quickOpen &&
        !controlsExpanded && overlay == ConsoleOverlay.None && pasteRequest == null &&
        pendingPowerAction == null && !disconnectConfirmationVisible &&
        pointerMode != PointerMode.Captured && pointerCaptureState == PointerCaptureState.Idle
    var consoleOwnsFocus by remember { mutableStateOf(false) }
    val heldHardwareKeys = remember(contextualInput) { mutableSetOf<RemoteKey>() }
    fun releaseHardwareKeys() {
        heldHardwareKeys.forEach { contextualInput.key(it, false) }
        heldHardwareKeys.clear()
    }
    DisposableEffect(hardwareKeyboardEnabled, contextualInput, session.inputReleaseGeneration) {
        onDispose { releaseHardwareKeys() }
    }
    LaunchedEffect(hardwareKeyboardEnabled, fullScreen) {
        if (hardwareKeyboardEnabled) consoleFocusRequester.requestFocus()
    }
    LaunchedEffect(
        pendingSharedPaste,
        session.connection,
        session.sessionGeneration,
        profile.id,
        pasteRequest,
    ) {
        val sharedPayload = pendingSharedPaste ?: return@LaunchedEffect
        if (session.connection.isSessionUsable && pasteRequest == null) {
            keyboardVisible = false
            contextualInput.releaseAllInput()
            revealSensitivePaste = false
            pasteRequest = PendingClipboardPaste(
                confirmation = PasteConfirmationRequest(sharedPayload, currentPasteTarget),
                keyboardLayout = keyboardLayout,
            )
            onSharedPasteConsumed(sharedPayload)
        }
    }
    val selectPointerMode: (PointerMode) -> Unit = select@{ selected ->
        if (pointerMode == selected) return@select
        if (selected == PointerMode.Captured && !session.connection.isSessionUsable) {
            return@select
        }
        if (pointerMode == PointerMode.Captured) {
            pointerCaptureController.release(PointerCaptureReleaseReason.PointerModeChanged)
        } else {
            contextualInput.releaseAllInput()
        }
        if (selected == PointerMode.Trackpad || selected == PointerMode.Captured) {
            // A neutral relative report also switches the backend away from its last absolute point.
            contextualInput.moveRelative(0, 0)
        }
        pointerMode = selected
        if (selected != PointerMode.Captured) onTrackpadDefaultChange(selected == PointerMode.Trackpad)
        if (selected == PointerMode.Captured) {
            controlsExpanded = false
            keyboardVisible = false
            pointerCaptureController.request()
        }
    }
    val toggleKeyboard = toggle@{
        if (!session.connection.isSessionUsable) return@toggle
        val showing = !keyboardVisible
        keyboardVisible = showing
        if (showing) {
            if (pointerMode == PointerMode.Captured) {
                pointerCaptureController.release(PointerCaptureReleaseReason.KeyboardOpened)
                pointerMode = PointerMode.Trackpad
            }
            controlsExpanded = false
        } else {
            contextualInput.releaseAllInput()
        }
    }
    val desktop = features.desktop?.let { controls ->
        val ready = controls.available(session) && session.pasteProgress == null &&
            pointerMode != PointerMode.Captured && pointerCaptureState == PointerCaptureState.Idle &&
            !trackpadDragging && pasteRequest == null && pendingSharedPaste == null &&
            overlay == ConsoleOverlay.None && !disconnectConfirmationVisible
        DesktopTools(
            settings = desktopSettings,
            enabled = ready,
            open = {
                if (ready && sensitiveWorkGeneration == liveSensitiveGeneration()) {
                    releaseHardwareKeys()
                    keyboardVisible = false
                    controlsExpanded = false
                    contextualInput.releaseAllInput()
                    quickOpen = true
                }
            },
            send = { request ->
                if (ready && sensitiveWorkGeneration == liveSensitiveGeneration()) {
                    keyboardContextBoundary.invalidate()
                    if (controls.send(currentCoreDestination, request, keyboardLayout)) {
                        quickOpen = false
                        HostClipboard.entries.firstOrNull { it.request == request }?.let {
                            val message = resources.getString(R.string.host_shortcut_sent, it.request.sequence.label)
                            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
                        }
                        if (request is DesktopRequest.Search && !minimal) keyboardVisible = true
                    } else {
                        android.widget.Toast.makeText(context, R.string.quick_unavailable, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            },
        )
    }
    val toggleViewNavigation = {
        contextualInput.releaseAllInput()
        viewNavigationVisible = !viewNavigationVisible
        controlsExpanded = false
    }
    val requestViewportAction: (ViewportAction) -> Unit = { action ->
        viewportCommandSequence++
        viewportCommand = ViewportCommand(viewportCommandSequence, action)
    }
    val requestPowerAction: (PowerAction) -> Unit = request@{ action ->
        if (!session.connection.isSessionUsable) return@request
        pendingPowerAction = PendingPowerAction(
            action = action,
            destination = currentCoreDestination,
            destinationName = profile.name.ifBlank { profile.authority },
        )
    }
    val requestDisconnect = {
        if (
            pointerMode == PointerMode.Captured ||
            pointerCaptureController.state != PointerCaptureState.Idle
        ) {
            pointerCaptureController.release(PointerCaptureReleaseReason.User)
            pointerMode = PointerMode.Trackpad
        } else {
            contextualInput.releaseAllInput()
        }
        disconnectConfirmationVisible = true
    }
    BackHandler {
        when {
            minimal -> microphone.exitMinimal()
            pointerMode == PointerMode.Captured ||
                pointerCaptureState != PointerCaptureState.Idle -> {
                pointerCaptureController.release(PointerCaptureReleaseReason.Back)
                pointerMode = PointerMode.Trackpad
            }
            controlsExpanded -> controlsExpanded = false
            keyboardVisible -> {
                keyboardVisible = false
                contextualInput.releaseAllInput()
            }
            immersiveMode -> immersiveMode = false
            else -> requestDisconnect()
        }
    }

    var contentOrigin by remember { mutableStateOf<Offset?>(null) }
    val keyboardContent = remember {
        movableContentOf<ConsoleContentState> { state -> ConsoleKeyboardContent(state) }
    }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(if (microphone?.active == true || speaker?.state?.active == true) Modifier.keepScreenOn() else Modifier)
            .onPreviewKeyEvent { event ->
                val handled = immersiveEscape.onKeyEvent(
                    event = event.nativeKeyEvent,
                    enabled = fullScreen,
                    onEscape = ::exitFullScreen,
                )
                if (
                    handled &&
                    event.nativeKeyEvent.keyCode == android.view.KeyEvent.KEYCODE_ESCAPE
                ) {
                    immersiveEscapeInProgress = when (event.nativeKeyEvent.action) {
                        android.view.KeyEvent.ACTION_DOWN -> true
                        android.view.KeyEvent.ACTION_UP -> false
                        else -> immersiveEscapeInProgress
                    }
                }
                if (handled) return@onPreviewKeyEvent true
                val nativeEvent = event.nativeKeyEvent
                if (!hardwareKeyboardEnabled || !consoleOwnsFocus || nativeEvent.isSystem ||
                    nativeEvent.flags and android.view.KeyEvent.FLAG_SOFT_KEYBOARD != 0
                ) {
                    return@onPreviewKeyEvent false
                }
                val key = remoteKeyForAndroidKeyCode(nativeEvent.keyCode)
                    ?: return@onPreviewKeyEvent false
                when (nativeEvent.action) {
                    android.view.KeyEvent.ACTION_DOWN -> {
                        if (nativeEvent.repeatCount == 0 && heldHardwareKeys.add(key)) {
                            contextualInput.key(key, true)
                        }
                        true
                    }
                    android.view.KeyEvent.ACTION_UP -> {
                        if (heldHardwareKeys.remove(key)) contextualInput.key(key, false)
                        true
                    }
                    else -> false
                }
            }
            .then(
                if ((hardwareKeyboardEnabled || immersiveEscapeInProgress) && !keyboardVisible) {
                    Modifier.focusRequester(consoleFocusRequester)
                        .onFocusChanged {
                            consoleOwnsFocus = it.isFocused
                            if (!it.isFocused) releaseHardwareKeys()
                        }
                        .focusable()
                } else {
                    Modifier
                },
            )
            // Keep the margins beside a display cutout touchable in either orientation.
            .then(if (minimal) Modifier else Modifier.windowInsetsPadding(WindowInsets.safeDrawing).imePadding()),
        ) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val expandedWidth = availableWidth >= WIDTH_DP_EXPANDED_LOWER_BOUND.dp
        val compactWidth = availableWidth < WIDTH_DP_MEDIUM_LOWER_BOUND.dp
        val fittedVideoHeight = if (session.remoteWidth > 0 && session.remoteHeight > 0) {
            availableWidth * (session.remoteHeight.toFloat() / session.remoteWidth)
        } else {
            availableHeight
        }
        val videoAndControlsFit = availableHeight - fittedVideoHeight >= MIN_BOTTOM_DOCK_HEIGHT
        val density = LocalDensity.current
        val posture = windowAdaptiveInfo.windowPosture
        val bookPanesFit = contentOrigin?.let { origin ->
            with(density) {
                posture.separatingVerticalHingeBounds.any { hinge ->
                    (hinge.left - origin.x).toDp() >= MIN_BOOK_PANE_WIDTH &&
                        availableWidth - (hinge.right - origin.x).toDp() >= MIN_BOOK_PANE_WIDTH
                }
            }
        } == true
        val tabletopHinge = contentOrigin?.takeIf { posture.isTabletop && !minimal }?.let { origin ->
            with(density) {
                posture.separatingHorizontalHingeBounds.firstOrNull {
                    it.right > origin.x && it.left < origin.x + availableWidth.toPx() &&
                        (it.top - origin.y).toDp() >= MIN_TABLETOP_VIDEO_HEIGHT
                }?.let { hinge ->
                    (hinge.top - origin.y).toDp() to (hinge.bottom - origin.y).toDp()
                }
            }
        }
        val tabletopDockHeight = tabletopHinge?.let { (availableHeight - it.second).coerceAtLeast(0.dp) }
        val dockTabletopTools =
            tabletopDockHeight != null && tabletopDockHeight >= MIN_TABLETOP_TOOL_HEIGHT
        val presentation = consoleControlsPresentation(
            isExpandedWidth = expandedWidth,
            isCompactWidth = compactWidth,
            heightDp = (tabletopHinge?.first ?: availableHeight).value,
            videoAndControlsFit = videoAndControlsFit,
            bookPanesFit = bookPanesFit,
            tabletop = dockTabletopTools,
        )
        val reserveCompactVideo = presentation == ConsoleControlsPresentation.BottomSheet &&
            fittedVideoHeight <= availableHeight * 0.5f
        val videoAreaHeight = when {
            tabletopHinge != null -> tabletopHinge.first.coerceAtMost(availableHeight)
            !controlsExpanded -> availableHeight
            // Share one pixel boundary. Rounding both halves of a split independently
            // can put the dock one pixel over the last row of video.
            presentation == ConsoleControlsPresentation.BottomDock || reserveCompactVideo ->
                with(density) { fittedVideoHeight.roundToPx().toDp() }
            else -> availableHeight
        }
        val controlsBelowVideo = presentation == ConsoleControlsPresentation.BottomDock ||
            reserveCompactVideo || dockTabletopTools
        // Measure after IME insets. The bottom half of a tabletop fold has its own toolbar.
        val typing = !minimal && keyboardVisible && session.connection.isSessionUsable
        val compactTyping = typing && !dockTabletopTools && availableHeight < 220.dp
        var extraKeysExpanded by remember(compactTyping) { mutableStateOf(false) }
        val consoleContentState = ConsoleContentState(
            destinationName = profile.name.ifBlank { profile.authority },
            authority = profile.authority,
            session = session,
            input = contextualInput,
            keyboardContextBoundary = keyboardContextBoundary,
            correctionContextKey = correctionContextKey,
            videoSurface = videoSurface,
            pointerMode = effectivePointerMode,
            pointerCaptureController = pointerCaptureController,
            fitRequest = fitRequest,
            scrollSensitivity = scrollSensitivity,
            quickZoomPercent = quickZoomPercent,
            showPanBarInstructions = showPanBarInstructions,
            microphone = microphone,
            speaker = speaker,
            desktop = desktop,
            keyboardVisible = typing,
            compactTyping = compactTyping,
            iconOnlyExtraKeys = compactTyping && (availableWidth < 528.dp || density.fontScale > 1.2f),
            extraKeysExpanded = extraKeysExpanded,
            onToggleExtraKeys = { extraKeysExpanded = !extraKeysExpanded },
            keyboardLayout = keyboardLayout,
            viewNavigationVisible = !minimal && viewNavigationVisible && !compactTyping && session.connection.isSessionUsable &&
                !(controlsExpanded && controlsBelowVideo),
            quickActionsVisible = !minimal && !controlsExpanded && !dockTabletopTools && !extraKeysExpanded,
            showQuickActionLabels = !compactWidth &&
                availableHeight.value >= COMPACT_PORTRAIT_MIN_HEIGHT_DP &&
                LocalDensity.current.fontScale < LARGE_TEXT_LAYOUT_FONT_SCALE,
            viewportCommand = viewportCommand,
            immersiveMode = fullScreen,
            onExitImmersive = ::exitFullScreen,
            onKeyboard = toggleKeyboard,
            onKeyboardLayoutChange = {
                keyboardLayout = it
                onKeyboardDefaultChange(it)
            },
            onClipboard = {
                if (session.pasteProgress != null) {
                    coreControls.cancelPaste()
                } else {
                    requestClipboardPaste()
                }
            },
            onOpenControls = {
                if (!controlsExpanded) {
                    if (pointerMode == PointerMode.Captured) {
                        pointerCaptureController.release(PointerCaptureReleaseReason.FocusLost)
                        pointerMode = PointerMode.Trackpad
                    }
                    releaseHardwareKeys()
                    contextualInput.releaseAllInput()
                    keyboardVisible = false
                }
                controlsExpanded = true
            },
            onHideKeyboard = {
                keyboardVisible = false
                contextualInput.releaseAllInput()
            },
            onViewportAction = requestViewportAction,
            onCtrlAltDelete = {
                if (applianceControls) requestPowerAction(PowerAction.CtrlAltDelete)
                else {
                    contextualInput.releaseAllInput()
                    val chord = listOf(RemoteKey.Control, RemoteKey.Alt, RemoteKey.Delete)
                    chord.forEach { contextualInput.key(it, true) }
                    chord.asReversed().forEach { contextualInput.key(it, false) }
                }
            },
            onRetryConnection = {
                if (!session.connection.isSessionUsable) contextualInput.releaseAllInput()
                if (session.status == ConsoleMessage.AuthenticationExpired) {
                    onReauthenticate()
                } else {
                    coreControls.reconnect()
                }
            },
            onStopReconnect = {
                contextualInput.releaseAllInput()
                coreControls.cancelReconnect()
            },
            onDisconnect = requestDisconnect,
        )
        val controlsContent: @Composable (Modifier) -> Unit = { controlsModifier ->
            ConsoleControlContent(
                applianceControls = applianceControls,
                microphone = microphone,
                speaker = speaker,
                desktop = desktop,
                profile = profile,
                session = session,
                pointerMode = pointerMode,
                keyboardVisible = keyboardVisible,
                viewNavigationVisible = viewNavigationVisible,
                scrollSensitivity = scrollSensitivity,
                quickZoomPercent = quickZoomPercent,
                onQuickZoomPercentChange = onQuickZoomPercentChange,
                showPanBarInstructions = showPanBarInstructions,
                onShowPanBarInstructionsChange = onShowPanBarInstructionsChange,
                onClose = { controlsExpanded = false },
                onKeyboard = toggleKeyboard,
                onClipboard = {
                    controlsExpanded = false
                    if (session.pasteProgress != null) {
                        coreControls.cancelPaste()
                    } else {
                        requestClipboardPaste()
                    }
                },
                onPointerMode = selectPointerMode,
                onViewNavigation = toggleViewNavigation,
                trackpadDragging = trackpadDragging,
                onToggleDrag = {
                    trackpadDragging = !trackpadDragging
                    contextualInput.mouseButton(MouseButton.Left, trackpadDragging)
                    controlsExpanded = false
                },
                onMouseClick = { button -> contextualInput.sendOneShotMouseClick(button) },
                onFit = {
                    fitRequest++
                    controlsExpanded = false
                },
                onActualSize = {
                    requestViewportAction(ViewportAction.ActualSize)
                    controlsExpanded = false
                },
                onScrollSettings = {
                    controlsExpanded = false
                    overlay = ConsoleOverlay.ScrollSettings
                },
                onVideo = {
                    controlsExpanded = false
                    overlay = ConsoleOverlay.VideoSettings
                },
                onPower = {
                    controlsExpanded = false
                    overlay = ConsoleOverlay.PowerMenu
                },
                onMore = {
                    controlsExpanded = false
                    overlay = ConsoleOverlay.MoreMenu
                },
                onReconnect = consoleContentState.onRetryConnection,
                onImmersiveMode = {
                    controlsExpanded = false
                    immersiveMode = !immersiveMode
                },
                immersiveMode = immersiveMode,
                onDisconnect = {
                    controlsExpanded = false
                    requestDisconnect()
                },
                modifier = controlsModifier,
            )
        }

        // The adaptive scaffold is the permanent parent of RemoteViewport. Only its directive and
        // pane value change across breakpoints, so the TextureView never leaves its composition
        // slot and the decoder Surface stays attached while the current window is resized.
        val scaffoldDirective = calculatePaneScaffoldDirective(windowAdaptiveInfo).copy(
            maxHorizontalPartitions = if (bookPanesFit || expandedWidth) 2 else 1,
            horizontalPartitionSpacerSize = 0.dp,
            defaultPanePreferredWidth = SUPPORTING_PANE_WIDTH_DP.dp,
        )
        val scaffoldValue = ThreePaneScaffoldValue(
            primary = PaneAdaptedValue.Expanded,
            secondary = if (
                presentation == ConsoleControlsPresentation.SupportingPane && controlsExpanded
            ) {
                PaneAdaptedValue.Expanded
            } else {
                PaneAdaptedValue.Hidden
            },
            tertiary = PaneAdaptedValue.Hidden,
        )
        Box(
            Modifier.fillMaxSize().onGloballyPositioned {
                contentOrigin = it.positionInWindow()
            },
        ) {
            SupportingPaneScaffold(
                directive = scaffoldDirective,
                value = scaffoldValue,
                mainPane = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .testTag(
                                if (presentation == ConsoleControlsPresentation.SupportingPane) {
                                    "console-layout-supporting-pane"
                                } else {
                                    "console-layout-single-pane"
                                },
                            ),
                    ) {
                        ConsoleMainContent(consoleContentState) {
                            if (!dockTabletopTools) keyboardContent(consoleContentState)
                        }
                        if (microphone?.active == true && !minimal && !compactTyping && controlsExpanded &&
                            !consoleContentState.viewNavigationVisible
                        ) {
                            MicrophoneControl(
                                microphone,
                                Modifier.align(Alignment.TopEnd).padding(8.dp),
                                expanded = microphone.meter == null || availableWidth >= 400.dp,
                            )
                        }
                        if (pointerCaptureState != PointerCaptureState.Idle) {
                            PointerCaptureStatus(
                                state = pointerCaptureState,
                                onRetry = pointerCaptureController::request,
                                onRelease = {
                                    pointerCaptureController.release(
                                        PointerCaptureReleaseReason.User,
                                    )
                                    pointerMode = PointerMode.Trackpad
                                },
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            )
                        }
                        if (picoClawState?.value?.manualInputBlockedOrUncertain == true) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(8.dp)
                                    .testTag("picoclaw-global-hid-lock"),
                                color = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                shape = MaterialTheme.shapes.large,
                                tonalElevation = 6.dp,
                            ) {
                                Text(
                                    stringResource(R.string.picoclaw_global_lock),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                        if (
                            controlsExpanded &&
                            presentation == ConsoleControlsPresentation.SideOverlay
                        ) {
                            val closeControlsLabel = stringResource(R.string.console_close_controls)
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = CONTROL_SCRIM_ALPHA))
                                    .clickable(
                                        onClickLabel = closeControlsLabel,
                                        onClick = { controlsExpanded = false },
                                    )
                                    .semantics { contentDescription = closeControlsLabel }
                                    .testTag("console-control-scrim"),
                            )
                            ConsoleControlSideSurface(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(consoleSideSheetWidth(availableWidth.value).dp)
                                    .fillMaxHeight(),
                            ) {
                                controlsContent(Modifier.fillMaxSize())
                            }
                        }
                    }
                },
                supportingPane = {
                    if (
                        presentation == ConsoleControlsPresentation.SupportingPane && controlsExpanded
                    ) {
                        ConsoleControlSideSurface(modifier = Modifier.fillMaxSize()) {
                            controlsContent(Modifier.fillMaxSize())
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(videoAreaHeight),
            )
            if (controlsExpanded && presentation == ConsoleControlsPresentation.BottomDock) {
                ConsoleControlSideSurface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(availableHeight - videoAreaHeight),
                ) {
                    controlsContent(Modifier.fillMaxSize())
                }
            }
            if (tabletopDockHeight != null && tabletopDockHeight >= MIN_TABLETOP_TOOL_HEIGHT) {
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(tabletopDockHeight)
                        .testTag("console-controls-tabletop"),
                ) {
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        if (controlsExpanded) {
                            ConsoleControlSideSurface(modifier = Modifier.fillMaxSize()) {
                                controlsContent(Modifier.fillMaxSize())
                            }
                        } else if (session.connection.isSessionUsable) {
                            TabletopQuickControls(
                                state = consoleContentState,
                                showViewPad = viewNavigationVisible,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                    }
                    keyboardContent(consoleContentState)
                }
            }
        }

        if (controlsExpanded && presentation == ConsoleControlsPresentation.BottomSheet) {
            val maxSheetContentHeight = if (reserveCompactVideo) {
                availableHeight - videoAreaHeight - SHEET_DRAG_HANDLE_HEIGHT
            } else {
                availableHeight * BOTTOM_SHEET_MAX_HEIGHT_FRACTION
            }
            ConsoleControlBottomSheet(onDismiss = { controlsExpanded = false }) {
                controlsContent(Modifier.fillMaxWidth().heightIn(max = maxSheetContentHeight))
            }
        }
    }

    if (quickOpen && desktop?.enabled == true) {
        key(currentCoreDestination, sensitiveWorkGeneration) {
            QuickOpenDialog(
                tools = desktop,
                layout = keyboardLayout,
                onSettings = onDesktopSettingsChange,
                dismiss = { quickOpen = false },
            )
        }
    }
    if (applianceControls && overlay == ConsoleOverlay.VideoSettings) {
        VideoSettingsDialog(
            initial = session.videoSettings,
            supportsManualResolution = session.supportsManualResolution,
            appliedTransport = session.streamLabel.displayText(),
            fallbackDetail = session.lastVideoFallback?.displayText(),
            initialMjpegFrameDetectionEnabled = mjpegFrameDetectionEnabled,
            onDismiss = { overlay = ConsoleOverlay.None },
            onApply = { settings, frameDetectionEnabled ->
                if (settings != session.videoSettings) features.appliance.updateVideo(settings)
                if (frameDetectionEnabled != mjpegFrameDetectionEnabled) {
                    onMjpegFrameDetectionEnabledChange(frameDetectionEnabled)
                }
                overlay = ConsoleOverlay.None
            },
        )
    }
    if (microphone != null && overlay == ConsoleOverlay.MicrophoneShortcuts) {
        // Keep the editor outside the panel that changes between a sheet and a rail on rotation.
        key(currentCoreDestination) {
            MinimalModeShortcutEditor(
                shortcuts = minimalModeShortcuts,
                onSave = onMinimalModeShortcutsChange,
                dismiss = { overlay = ConsoleOverlay.None },
            )
        }
    }
    if (overlay == ConsoleOverlay.ScrollSettings) {
        ScrollSettingsDialog(
            initialSensitivity = scrollSensitivity,
            onDismiss = { overlay = ConsoleOverlay.None },
            onApply = {
                onScrollSensitivityChange(it)
                overlay = ConsoleOverlay.None
            },
        )
    }
    if (applianceControls && overlay == ConsoleOverlay.PowerMenu) {
        PowerMenuDialog(
            onDismiss = { overlay = ConsoleOverlay.None },
            onChoose = {
                overlay = ConsoleOverlay.None
                requestPowerAction(it)
            },
        )
    }
    pendingPowerAction?.let { request ->
        ConfirmPowerDialog(
            request = request,
            onDismiss = { pendingPowerAction = null },
            onConfirm = {
                keyboardContextBoundary.invalidate()
                features.appliance?.power(request.destination, request.action)
                pendingPowerAction = null
            },
        )
    }
    if (overlay == ConsoleOverlay.MoreMenu) {
        MoreActionsDialog(
            applianceControls = applianceControls,
            onDismiss = { overlay = ConsoleOverlay.None },
            onReconnect = {
                overlay = ConsoleOverlay.None
                contextualInput.releaseAllInput()
                if (session.status == ConsoleMessage.AuthenticationExpired) onReauthenticate()
                else coreControls.reconnect()
            },
            onResetHid = {
                overlay = ConsoleOverlay.None
                contextualInput.releaseAllInput()
                features.appliance?.resetHid()
            },
            onDeviceInfo = {
                overlay = ConsoleOverlay.DeviceInfo
            },
            phase3Available = phase3Controls != null,
            onVirtualMedia = {
                if (phase3Controls != null) overlay = ConsoleOverlay.VirtualMedia
            },
            onWakeOnLan = {
                if (phase3Controls != null) overlay = ConsoleOverlay.WakeOnLan
            },
            administrationAvailable = administrationControls != null,
            onAdministration = {
                if (administrationControls != null) overlay = ConsoleOverlay.Administration
            },
            operatorToolsAvailable = operatorControls != null,
            onOperatorTools = {
                if (operatorControls != null) overlay = ConsoleOverlay.OperatorTools
            },
            automationAvailable = automationOwner != null,
            onAutomation = {
                automationOwner?.setAutomationSurfaceVisible(true)
                overlay = ConsoleOverlay.Automation
            },
            picoClawAvailable = picoClawControls != null,
            picoClawUnsupported =
                session.capabilities?.get(NanoKvmCapability.PICOCLAW) is NanoKvmCapabilitySupport.Unsupported,
            onPicoClaw = {
                if (picoClawControls != null) overlay = ConsoleOverlay.PicoClaw
            },
            immersiveMode = immersiveMode,
            onImmersiveMode = {
                overlay = ConsoleOverlay.None
                immersiveMode = !immersiveMode
            },
            onDisconnect = {
                overlay = ConsoleOverlay.None
                requestDisconnect()
            },
        )
    }
    if (disconnectConfirmationVisible) {
        DisconnectConfirmationDialog(
            destinationName = profile.name.ifBlank { profile.authority },
            authority = profile.authority,
            onDismiss = { disconnectConfirmationVisible = false },
            onConfirm = {
                disconnectConfirmationVisible = false
                onDisconnect()
            },
        )
    }
    if (applianceControls && overlay == ConsoleOverlay.DeviceInfo) {
        DeviceInfoDialog(
            session = session,
            onDismiss = { overlay = ConsoleOverlay.None },
        )
    }
    if (overlay == ConsoleOverlay.Administration && administrationControls != null) {
        AdministrationDialog(
            destinationLabel = profile.name.ifBlank { profile.authority },
            destination = currentAdministrationDestination,
            state = session.administration,
            controls = administrationControls,
            passwordChangeInProgress = passwordChangeInProgress,
            canProtectPassword = canProtectPassword,
            onPasswordChange = onPasswordChange,
            offlineUpdateAvailable = offlineUpdateOwner != null,
            onOfflineUpdate = {
                offlineUpdateOwner?.setOfflineUpdateSurfaceVisible(true)
                overlay = if (offlineUpdateOwner != null) {
                    ConsoleOverlay.OfflineUpdate
                } else {
                    ConsoleOverlay.None
                }
            },
            onDismiss = { overlay = ConsoleOverlay.None },
        )
    }
    if (offlineUpdateOwner != null && overlay == ConsoleOverlay.OfflineUpdate) {
        OfflineUpdateGatewayDialog(
            gateway = offlineUpdateGateway,
            onChoosePackage = chooseOfflineUpdateDocument,
            onDismiss = closeOfflineUpdate,
        )
    }
    if (
        overlay == ConsoleOverlay.OperatorTools &&
        operatorControls != null && operatorState != null
    ) {
        val operatorMemory = remember(drafts, currentDraftSession) {
            drafts.operatorMemory(currentDraftSession)
        }
        OperatorDialog(
            destinationLabel = profile.name.ifBlank { profile.authority },
            destination = currentOperatorDestination,
            state = operatorState.value,
            output = operatorControls.operatorOutput,
            controls = operatorControls,
            onDismiss = {
                drafts.clearOperator()
                overlay = ConsoleOverlay.None
            },
            retainedMemory = operatorMemory,
        )
    }
    if (overlay == ConsoleOverlay.Automation) {
        val gateway = automationOwner?.currentAutomationGateway()
        if (gateway != null) {
            val leaderKeyAvailable = session.capabilities
                ?.get(NanoKvmCapability.HID_LEADER_KEY) !is
                NanoKvmCapabilitySupport.Unsupported
            val automationController = remember(
                drafts,
                currentDraftSession,
                gateway,
                leaderKeyAvailable,
            ) {
                drafts.automationController(
                    session = currentDraftSession,
                    gateway = gateway,
                    leaderKeyAvailable = leaderKeyAvailable,
                )
            }
            AutomationDialog(
                destinationLabel = profile.name.ifBlank { profile.authority },
                gateway = gateway,
                onDismiss = {
                    drafts.clearAutomation()
                    overlay = ConsoleOverlay.None
                },
                leaderKeyAvailable = leaderKeyAvailable,
                retainedController = automationController,
            )
        } else {
            LaunchedEffect(overlay, session.sessionGeneration) {
                drafts.clearAutomation()
                overlay = ConsoleOverlay.None
            }
        }
    }
    if (overlay == ConsoleOverlay.PicoClaw && picoClawControls != null && picoClawState != null) {
        PicoClawDialog(
            destinationLabel = profile.name.ifBlank { profile.authority },
            destination = currentPicoClawDestination,
            state = picoClawState.value,
            controls = picoClawControls,
            onDismiss = { overlay = ConsoleOverlay.None },
        )
    }
    if (overlay == ConsoleOverlay.VirtualMedia && phase3Controls != null) {
        VirtualMediaDialog(
            state = session.phase3,
            onDismiss = { overlay = ConsoleOverlay.None },
            onRefresh = phase3Controls::refreshPhase3,
            onMount = { image, mode ->
                pendingPhase3Action = PendingPhase3Action.MountImage(image, mode)
            },
            onRestore = { pendingPhase3Action = PendingPhase3Action.RestorePhysicalMedia },
            onDelete = { image ->
                pendingPhase3Action = PendingPhase3Action.DeleteImage(image)
            },
            onSetHidMode = { selection ->
                pendingPhase3Action = PendingPhase3Action.SetHidMode(selection)
            },
            onSetNetworkEnabled = { enabled ->
                pendingPhase3Action = PendingPhase3Action.SetNetworkEnabled(enabled)
            },
            onSetDiskEnabled = { enabled ->
                pendingPhase3Action = PendingPhase3Action.SetDiskEnabled(enabled)
            },
            onStartTransfer = { sourceUrl ->
                pendingPhase3Action = PendingPhase3Action.StartImageTransfer(sourceUrl)
            },
        )
    }
    if (overlay == ConsoleOverlay.WakeOnLan && phase3Controls != null) {
        WakeOnLanDialog(
            state = session.phase3,
            onDismiss = { overlay = ConsoleOverlay.None },
            onRefresh = phase3Controls::refreshPhase3,
            onWake = { macAddress ->
                pendingPhase3Action = PendingPhase3Action.SendWakeOnLan(macAddress)
            },
            onRename = { target, name ->
                phase3Controls.renamePhase3WakeOnLanTarget(
                    currentPhase3Destination,
                    target.id,
                    name,
                )
            },
            onDelete = { target ->
                pendingPhase3Action = PendingPhase3Action.DeleteWakeOnLan(target)
            },
        )
    }
    pendingPhase3Action?.let { action ->
        val controls = phase3Controls ?: return@let
        ConfirmPhase3ActionDialog(
            action = action,
            destinationLabel = profile.name.ifBlank { profile.authority },
            destination = currentPhase3Destination,
            onDismiss = { pendingPhase3Action = null },
            onConfirm = {
                when (action) {
                    is PendingPhase3Action.MountImage -> controls.mountPhase3Image(
                        currentPhase3Destination,
                        action.image.id,
                        action.mode,
                    )
                    PendingPhase3Action.RestorePhysicalMedia ->
                        controls.restorePhase3PhysicalMedia(currentPhase3Destination)
                    is PendingPhase3Action.DeleteImage -> controls.deletePhase3Image(
                        currentPhase3Destination,
                        action.image.id,
                    )
                    is PendingPhase3Action.SetDiskEnabled -> controls.setPhase3DiskEnabled(
                        currentPhase3Destination,
                        action.enabled,
                    )
                    is PendingPhase3Action.SetNetworkEnabled ->
                        controls.setPhase3NetworkEnabled(
                            currentPhase3Destination,
                            action.enabled,
                        )
                    is PendingPhase3Action.SetHidMode -> controls.setPhase3HidMode(
                        currentPhase3Destination,
                        action.selection,
                    )
                    is PendingPhase3Action.StartImageTransfer ->
                        controls.startPhase3ImageTransfer(
                            currentPhase3Destination,
                            action.sourceUrl,
                        )
                    is PendingPhase3Action.SendWakeOnLan -> controls.sendPhase3WakeOnLan(
                        currentPhase3Destination,
                        action.macAddress,
                    )
                    is PendingPhase3Action.DeleteWakeOnLan ->
                        controls.deletePhase3WakeOnLanTarget(
                            currentPhase3Destination,
                            action.target.id,
                        )
                }
                pendingPhase3Action = null
            },
        )
    }
    pasteRequest?.let { request ->
        ClipboardPasteDialog(
            request = request.confirmation,
            keyboardLayout = request.keyboardLayout,
            revealSensitive = revealSensitivePaste,
            onRevealSensitive = { revealSensitivePaste = !revealSensitivePaste },
            onDismiss = {
                pasteRequest = null
                revealSensitivePaste = false
            },
            onConfirm = { editedPayload ->
                val stillConnected = session.connection.isSessionUsable
                val confirmation = request.confirmation
                val stillBound = confirmation.remainsBoundTo(currentPasteTarget)
                if (stillConnected && stillBound) {
                    keyboardContextBoundary.invalidate()
                    coreControls.pasteText(
                        ApprovedPasteRequest(
                            profileId = confirmation.target.profileId,
                            authority = confirmation.target.authority,
                            sessionGeneration = confirmation.target.sessionGeneration,
                            content = editedPayload.text,
                            keyboardLayout = request.keyboardLayout,
                        ),
                    )
                } else if (!stillConnected || !stillBound) {
                    pasteError = pasteSessionChangedMessage
                }
                pasteRequest = null
                revealSensitivePaste = false
            },
        )
    }
    pasteError?.let { message ->
        AlertDialog(
            onDismissRequest = { pasteError = null },
            confirmButton = {
                TextButton(onClick = { pasteError = null }) {
                    Text(stringResource(R.string.console_ok))
                }
            },
            title = { Text(stringResource(R.string.console_clipboard_error_title)) },
            text = { Text(message) },
        )
    }
}

@Composable
private fun OfflineUpdateGatewayDialog(
    gateway: NanoKvmOfflineUpdateGateway?,
    onChoosePackage: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (gateway == null) {
        OfflineUpdateDialog(
            state = NanoKvmOfflineUpdateUiState(NanoKvmOfflineUpdatePhase.INACTIVE),
            onChoosePackage = onChoosePackage,
            onConfirm = {},
            onCancelUpload = {},
            onDismiss = onDismiss,
        )
        return
    }
    val state by gateway.state.collectAsStateWithLifecycle()
    OfflineUpdateDialog(
        state = state,
        onChoosePackage = onChoosePackage,
        onConfirm = gateway::confirmAndStart,
        onCancelUpload = gateway::cancelUpload,
        onDismiss = {
            if (gateway.state.value.phase != NanoKvmOfflineUpdatePhase.UPLOADING) onDismiss()
        },
    )
}

private data class PendingClipboardPaste(
    val confirmation: PasteConfirmationRequest,
    val keyboardLayout: KeyboardLayout,
)

private data class PendingPowerAction(
    val action: PowerAction,
    val destination: ApprovedCoreDestination,
    val destinationName: String,
)

private data class KeyboardCorrectionContextKey(
    val profileId: String,
    val authority: String,
    val sessionGeneration: Long,
    val sensitiveWorkGeneration: Long,
    val sessionUsable: Boolean,
)

private data class ConsoleContentState(
    val destinationName: String,
    val authority: String,
    val session: BackendSession,
    val input: RemoteInputSink,
    val keyboardContextBoundary: KeyboardContextBoundary,
    val correctionContextKey: KeyboardCorrectionContextKey,
    val videoSurface: VideoSurfaceSink,
    val pointerMode: PointerMode,
    val pointerCaptureController: PointerCaptureController,
    val fitRequest: Int,
    val scrollSensitivity: Float,
    val quickZoomPercent: Int,
    val showPanBarInstructions: Boolean,
    val microphone: MicrophoneAction?,
    val speaker: SpeakerAction?,
    val desktop: DesktopTools?,
    val keyboardVisible: Boolean,
    val compactTyping: Boolean,
    val iconOnlyExtraKeys: Boolean,
    val extraKeysExpanded: Boolean,
    val onToggleExtraKeys: () -> Unit,
    val keyboardLayout: KeyboardLayout,
    val viewNavigationVisible: Boolean,
    val quickActionsVisible: Boolean,
    val showQuickActionLabels: Boolean,
    val viewportCommand: ViewportCommand?,
    val immersiveMode: Boolean,
    val onExitImmersive: () -> Unit,
    val onKeyboard: () -> Unit,
    val onKeyboardLayoutChange: (KeyboardLayout) -> Unit,
    val onClipboard: () -> Unit,
    val onOpenControls: () -> Unit,
    val onHideKeyboard: () -> Unit,
    val onViewportAction: (ViewportAction) -> Unit,
    val onCtrlAltDelete: () -> Unit,
    val onRetryConnection: () -> Unit,
    val onStopReconnect: () -> Unit,
    val onDisconnect: () -> Unit,
)

@Composable
private fun ConsoleMainContent(
    state: ConsoleContentState,
    keyboard: @Composable () -> Unit,
) {
    ConsoleBody(
        modifier = Modifier.fillMaxSize(),
        destinationName = state.destinationName,
        authority = state.authority,
        session = state.session,
        input = state.input,
        videoSurface = state.videoSurface,
        pointerMode = state.pointerMode,
        pointerCaptureController = state.pointerCaptureController,
        fitRequest = state.fitRequest,
        scrollSensitivity = state.scrollSensitivity,
        quickZoomPercent = state.quickZoomPercent,
        showPanBarInstructions = state.showPanBarInstructions,
        microphone = state.microphone,
        desktop = state.desktop,
        keyboardVisible = state.keyboardVisible,
        compactTyping = state.compactTyping,
        extraKeysExpanded = state.extraKeysExpanded,
        viewNavigationVisible = state.viewNavigationVisible,
        quickActionsVisible = state.quickActionsVisible,
        shortcutBar = { ConsoleShortcutBar(state) },
        shortcutKeys = { ConsoleShortcutKeys(state.session, state.keyboardContextBoundary) },
        viewportCommand = state.viewportCommand,
        onOpenControls = state.onOpenControls,
        onRetryConnection = state.onRetryConnection,
        onStopReconnect = state.onStopReconnect,
        onDisconnect = state.onDisconnect,
        keyboard = keyboard,
    )
}

@Composable
private fun ConsoleBody(
    modifier: Modifier,
    destinationName: String,
    authority: String,
    session: BackendSession,
    input: RemoteInputSink,
    videoSurface: VideoSurfaceSink,
    pointerMode: PointerMode,
    pointerCaptureController: PointerCaptureController,
    fitRequest: Int,
    scrollSensitivity: Float,
    quickZoomPercent: Int,
    showPanBarInstructions: Boolean,
    microphone: MicrophoneAction?,
    desktop: DesktopTools?,
    keyboardVisible: Boolean,
    compactTyping: Boolean,
    extraKeysExpanded: Boolean,
    viewNavigationVisible: Boolean,
    quickActionsVisible: Boolean,
    shortcutBar: @Composable () -> Unit,
    shortcutKeys: @Composable () -> Unit,
    viewportCommand: ViewportCommand?,
    onOpenControls: () -> Unit,
    onRetryConnection: () -> Unit,
    onStopReconnect: () -> Unit,
    onDisconnect: () -> Unit,
    keyboard: @Composable () -> Unit,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val compactKeysClosed = compactTyping && !extraKeysExpanded
    ViewportWithKeyboard(modifier, keyboardVisible, compactKeysClosed, keyboard) {
        Box(Modifier.fillMaxSize()) {
            var preview by remember(session.sessionGeneration, session.videoSurfaceGeneration) {
                mutableStateOf<DesktopChoice?>(null)
            }
            val touch = Modifier.desktopTouch(
                // Minimal mode owns pinch-to-zoom and two-finger holds on the whole view.
                desktop.takeIf { quickActionsVisible },
                session.sessionGeneration,
                session.videoSurfaceGeneration,
            ) { preview = it }
            RemoteViewport(
                desktopTouch = touch,
                input = input,
                videoSurface = videoSurface,
                remoteWidth = session.remoteWidth,
                remoteHeight = session.remoteHeight,
                inputGeneration = session.sessionGeneration,
                inputEnabled = session.connection.isSessionUsable,
                minimalTrackpadIndicator = if (microphone?.minimal == true) {
                    { MinimalMicrophoneIndicator(microphone) }
                } else null,
                videoSurfaceGeneration = session.videoSurfaceGeneration,
                pointerMode = pointerMode,
                pointerCaptureController = pointerCaptureController,
                fitRequest = fitRequest,
                scrollSensitivity = scrollSensitivity,
                quickZoomPercent = quickZoomPercent,
                showPanBarInstructions = showPanBarInstructions,
                viewNavigationVisible = viewNavigationVisible,
                keyboardVisible = keyboardVisible,
                viewportCommand = viewportCommand,
                navigationSignal = microphone?.meter?.let { meter ->
                    @Composable { MicrophoneWaveform(meter, Modifier.fillMaxWidth().height(42.dp)) }
                },
                expandedNavigationAction = {
                    if (quickActionsVisible) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            shortcutKeys()
                            if (microphone != null) MicrophoneShortcut(microphone, showLabel = false)
                        }
                    }
                },
                navigationActions = {
                    if (quickActionsVisible) shortcutBar()
                },
                modifier = Modifier.fillMaxSize(),
            )
            val selection = preview
            if (selection != null && desktop != null) {
                PinchPreview(selection, desktop.settings, Modifier.align(Alignment.Center))
            }
            if (quickActionsVisible && !compactTyping && !viewNavigationVisible && session.connection.isSessionUsable) {
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    microphone?.meter?.let { meter ->
                        MicrophoneWaveform(meter, Modifier.microphoneGlass().padding(10.dp, 5.dp).size(144.dp, 24.dp))
                    }
                    shortcutBar()
                }
            }
            if (!session.connection.isSessionUsable) {
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(12.dp)
                        .widthIn(max = 560.dp)
                        .testTag("console-transient-status")
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    colors = CardDefaults.cardColors(
                        containerColor = consoleColors.controlSurfaceElevated.copy(alpha = 0.96f),
                        contentColor = consoleColors.onSurface,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (session.connection == ConnectionState.Reconnecting) {
                                ConnectionPulse(
                                    modifier = Modifier.testTag("reconnect-pulse"),
                                    accent = consoleColors.warning,
                                )
                            }
                            Text(
                                connectionLabel(session.connection),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            stringResource(
                                R.string.console_confirm_host_target,
                                destinationName,
                                authority,
                            ),
                            color = consoleColors.onSurfaceMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        val reason = when {
                            session.status != null && session.status != ConsoleMessage.ConnectedToNanoKvm ->
                                session.status.displayText()
                            session.connection == ConnectionState.Connecting ->
                                stringResource(R.string.console_waiting_for_video)
                            else -> null
                        }
                        if (reason != null) {
                            Text(
                                reason,
                                color = consoleColors.onSurfaceMuted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            when (session.connection) {
                                ConnectionState.Reconnecting -> OutlinedButton(
                                    onClick = onStopReconnect,
                                    modifier = Modifier.testTag("stop-reconnect-action"),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = consoleColors.onSurface,
                                    ),
                                ) {
                                    Text(stringResource(R.string.console_stop_reconnecting))
                                }
                                ConnectionState.Failed,
                                ConnectionState.Disconnected,
                                -> Button(
                                    onClick = onRetryConnection,
                                    modifier = Modifier.testTag("retry-connection-action"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = consoleColors.active,
                                        contentColor = consoleColors.onActive,
                                    ),
                                ) {
                                    Text(
                                        stringResource(
                                            if (session.status == ConsoleMessage.AuthenticationExpired) {
                                                R.string.console_sign_in_again
                                            } else {
                                                R.string.console_retry
                                            },
                                        ),
                                    )
                                }
                                ConnectionState.Connecting,
                                ConnectionState.Connected,
                                ConnectionState.Degraded,
                                -> Unit
                            }
                            OutlinedButton(
                                onClick = onDisconnect,
                                modifier = Modifier.testTag("transient-disconnect-action"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = consoleColors.onSurface),
                            ) {
                                Text(stringResource(R.string.console_disconnect))
                            }
                            if (quickActionsVisible) {
                                IconButton(
                                    onClick = onOpenControls,
                                    modifier = Modifier.testTag("console-controls-action"),
                                ) {
                                    Icon(Icons.Default.Settings, stringResource(R.string.console_open_controls))
                                }
                            }
                        }
                    }
                }
            }
            if (session.connection.isSessionUsable && !compactTyping && microphone?.minimal != true) Column(
                modifier = Modifier.align(Alignment.TopCenter).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val degraded = session.connection == ConnectionState.Degraded
                if (degraded || session.status is ConsoleMessage.ConnectingVideo) {
                    Surface(
                        color = consoleColors.controlSurfaceElevated,
                        contentColor = if (degraded) consoleColors.warning else consoleColors.onSurface,
                        shape = MaterialTheme.shapes.large,
                        shadowElevation = 4.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            PoliteStatus(
                                Modifier.testTag(
                                    if (degraded) "console-degraded-status" else "console-video-starting",
                                ),
                            ) {
                                Text(
                                    when (val status = session.status) {
                                        is ConsoleMessage.VideoFallback -> status.progressText()
                                        null -> connectionLabel(ConnectionState.Degraded)
                                        else -> status.displayText()
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            if (session.status is ConsoleMessage.VideoFailed ||
                                session.status is ConsoleMessage.VideoFallback
                            ) {
                                TextButton(onClick = onRetryConnection) {
                                    Text(stringResource(R.string.console_reconnect_stream))
                                }
                            }
                        }
                    }
                }
                val feedback = session.lastActionFeedback
                if (feedback != null && feedback.content != ConsoleMessage.VideoSettingsApplied) {
                    val feedbackGeneration = if (feedback.content is ConsoleMessage.AdministrationReconnectResult) {
                        0L
                    } else {
                        session.sessionGeneration
                    }
                    var dismissed by remember(authority, feedbackGeneration, feedback) { mutableStateOf(false) }
                    if (!dismissed) {
                        key(authority, session.sessionGeneration, feedback.revision) {
                            Surface(
                                color = consoleColors.controlSurfaceElevated,
                                contentColor = consoleColors.onSurface,
                                shape = MaterialTheme.shapes.large,
                                shadowElevation = 4.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PoliteStatus(
                                        Modifier.weight(1f, fill = false)
                                            .testTag("console-action-feedback"),
                                    ) {
                                        Text(feedback.content.displayText())
                                    }
                                    IconButton(onClick = { dismissed = true }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = stringResource(R.string.console_dismiss_feedback),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Measure the accessory first. Keep the native text editor and TextureView in the same
 * composition slots as IME insets change. Moving the editor would detach it and hide the IME.
 */
@Composable
private fun ViewportWithKeyboard(
    modifier: Modifier,
    keyboardVisible: Boolean,
    compactKeysClosed: Boolean,
    keyboard: @Composable () -> Unit,
    viewport: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = {
            viewport()
            Box { keyboard() }
        },
    ) { children, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val inset = 4.dp.roundToPx()
        val keysWidth = if (compactKeysClosed) (width - 2 * inset).coerceAtLeast(0) else width
        val keys = children[1].measure(Constraints(maxWidth = keysWidth, maxHeight = height))
        val previewHeight = if (!keyboardVisible || compactKeysClosed) height else height - keys.height
        val preview = children[0].measure(Constraints.fixed(width, previewHeight))
        layout(width, height) {
            preview.placeRelative(0, 0)
            if (compactKeysClosed) {
                keys.placeRelative(inset, (height - keys.height) / 2)
            } else {
                keys.placeRelative(0, height - keys.height)
            }
        }
    }
}

@Composable
private fun ConsoleKeyboardContent(state: ConsoleContentState) {
    // Keep the IME host in the same composition slot. In a short landscape window
    // only the secondary utilities scroll. The three keys and Stop remain pinned.
    val compact = state.compactTyping
    val closed = compact && !state.extraKeysExpanded
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        val accessory = if (closed) {
            Modifier.widthIn(max = if (state.iconOnlyExtraKeys) 48.dp else 160.dp)
        } else {
            Modifier.weight(1f)
        }
        Box(accessory) { KeyboardAccessory(state) }
        if (compact) {
            ConsoleShortcutKeys(state.session, state.keyboardContextBoundary)
            if (closed && state.quickActionsVisible) {
                // Use the letterbox margins on either side of a landscape preview.
                BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    val mic = state.microphone
                    val forTools = maxWidth - if (mic == null) 0.dp else 52.dp
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (mic != null) CompactMicrophone(mic, showSignal = forTools >= 504.dp)
                        ConsoleQuickActions(
                            state = state,
                            showLabels = false,
                            showClipboard = forTools >= 144.dp || state.session.pasteProgress != null,
                            microphoneShortcut = null,
                            speakerShortcut = state.speaker?.takeIf { forTools >= 192.dp },
                            modifier = Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
                        )
                    }
                }
            } else if (state.microphone != null) {
                CompactMicrophone(state.microphone, showSignal = false)
            }
        }
    }
}

@Composable
private fun CompactMicrophone(mic: MicrophoneAction, showSignal: Boolean) {
    if (showSignal && mic.meter != null) {
        MicrophoneControl(mic, expanded = false)
    } else {
        Surface(shape = CircleShape, color = LocalConsoleColorScheme.current.controlSurfaceElevated) {
            MicrophoneShortcut(mic, showLabel = false)
        }
    }
}

@Composable
private fun KeyboardAccessory(state: ConsoleContentState) {
    ConsoleKeyboard(
        input = state.input,
        contextBoundary = state.keyboardContextBoundary,
        correctionContextKey = state.correctionContextKey,
        visible = state.keyboardVisible,
        compact = state.compactTyping,
        expanded = state.extraKeysExpanded,
        iconOnlyExtraKeys = state.iconOnlyExtraKeys,
        onToggleExtraKeys = state.onToggleExtraKeys,
        releaseGeneration = state.session.inputReleaseGeneration,
        interceptLocalEscape = state.immersiveMode,
        onLocalEscape = state.onExitImmersive,
        layout = state.keyboardLayout,
        onLayoutChange = state.onKeyboardLayoutChange,
        onClose = state.onHideKeyboard,
        onCtrlAltDelete = state.onCtrlAltDelete,
        onViewportAction = state.onViewportAction,
        modifier = Modifier.testTag("keyboard-accessory"),
    )
}

@Composable
private fun TabletopQuickControls(
    state: ConsoleContentState,
    showViewPad: Boolean,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        ConsoleShortcutBar(state)
        if (showViewPad) {
            RemoteScrollPad(
                inputGeneration = state.session.sessionGeneration,
                input = state.input,
                sensitivity = state.scrollSensitivity,
                modifier = Modifier.size(48.dp),
            )
            IconButton(onClick = { state.onViewportAction(ViewportAction.Fit) }) {
                Icon(Icons.Default.FitScreen, stringResource(R.string.console_fit_remote_view))
            }
        }
    }
}

@Composable
private fun ConsoleShortcutBar(state: ConsoleContentState) {
    BoxWithConstraints(Modifier.widthIn(max = 840.dp).padding(horizontal = 4.dp).testTag("console-shortcuts")) {
        val mic = state.microphone
        val labels = state.showQuickActionLabels && maxWidth >= (if (state.speaker == null) 560.dp else 640.dp)
        val split = !labels && maxWidth >= 560.dp
        // Keep 48 dp targets. Clipboard is also in Controls on the narrowest phones.
        val gap = 8.dp
        val usable = maxWidth - gap - 2.dp // Leave room for pixel rounding across the buttons.
        val existingTools = if (mic == null) 3 else 4
        // Keep clipboard and the three physical-key shortcuts in place on narrow phones.
        val speaker = state.speaker?.takeIf { usable >= 48.dp * (3 + existingTools + 1) }
        val tools = existingTools + if (speaker == null) 0 else 1
        val clipboard = usable >= 48.dp * (3 + tools) || state.session.pasteProgress != null
        val toolsWidth = 48.dp * (if (clipboard) tools else tools - 1)
        val keyWidth = ((usable - toolsWidth) / 3).coerceIn(48.dp, 64.dp)
        FlowRow(
            modifier = if (split) Modifier.fillMaxWidth() else Modifier,
            horizontalArrangement = if (split) Arrangement.SpaceBetween
                else Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            ConsoleShortcutKeys(state.session, state.keyboardContextBoundary, keyWidth)
            ConsoleQuickActions(state, labels, clipboard, mic, speaker)
        }
    }
}

@Composable
private fun ConsoleQuickActions(
    state: ConsoleContentState,
    showLabels: Boolean,
    showClipboard: Boolean,
    microphoneShortcut: MicrophoneAction?,
    speakerShortcut: SpeakerAction?,
    modifier: Modifier = Modifier,
) {
    val session = state.session
    val keyboardVisible = state.keyboardVisible
    val consoleColors = LocalConsoleColorScheme.current
    val keyboardActionDescription = stringResource(
        if (keyboardVisible) R.string.console_hide_keyboard else R.string.console_show_keyboard,
    )
    val keyboardStateDescription = stringResource(
        if (keyboardVisible) R.string.console_keyboard_visible else R.string.console_keyboard_hidden,
    )
    val pasteProgress = session.pasteProgress
    val clipboardProgress = pasteProgress?.takeIf { it.totalKeystrokes > 0 }?.let { progress ->
        val fraction = progress.sentKeystrokes.toFloat() / progress.totalKeystrokes
        if (progress.phase == RemotePastePhase.Cancelling) {
            rememberUpdatedState(fraction)
        } else {
            key(progress.operationToken) {
                animateFloatAsState(fraction, animationSpec = tween(160), label = "clipboard send")
            }
        }
    }
    val clipboardActionDescription = if (pasteProgress == null) {
        stringResource(R.string.console_type_phone_clipboard)
    } else {
        stringResource(
            if (pasteProgress.phase == RemotePastePhase.Cancelling) {
                R.string.console_stopping_clipboard_typing_progress
            } else {
                R.string.console_cancel_clipboard_typing_progress
            },
            pasteProgress.sentKeystrokes,
            pasteProgress.totalKeystrokes,
        )
    }
    val openControlsDescription = stringResource(R.string.console_open_controls)
    val keyboardLabel = stringResource(R.string.console_quick_keyboard)
    val clipboardLabel = stringResource(
        if (pasteProgress == null) R.string.console_quick_clipboard else R.string.console_quick_stop,
    )
    val controlsLabel = stringResource(R.string.console_quick_controls)
    val sessionSummary = sessionStatusSummary(session)
    val connectionStatus = connectionLabel(session.connection)
    val statusDescription = listOf(connectionStatus, sessionSummary)
        .filter(String::isNotBlank)
        .joinToString(stringResource(R.string.console_status_separator))
    Surface(
        modifier = modifier.testTag("console-quick-actions"),
        shape = CircleShape,
        color = consoleColors.controlSurface,
        contentColor = consoleColors.onSurface,
        border = BorderStroke(1.dp, consoleColors.outline),
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.testTag(
                if (showLabels) "console-quick-actions-labelled" else "console-quick-actions-icons"
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (microphoneShortcut != null) MicrophoneShortcut(microphoneShortcut, showLabel = showLabels)
            if (speakerShortcut != null) {
                ConsoleQuickAction(
                    icon = speakerShortcut.icon,
                    visibleLabel = stringResource(R.string.speaker_short).takeIf { showLabels },
                    actionDescription = stringResource(when (speakerShortcut.state) {
                        SpeakerState.Connecting -> R.string.speaker_cancel
                        SpeakerState.Waiting, SpeakerState.Playing -> R.string.speaker_stop
                        else -> R.string.speaker_start
                    }),
                    state = speakerShortcut.description.takeIf { speakerShortcut.state.active },
                    enabled = speakerShortcut.enabled,
                    selected = speakerShortcut.state.active,
                    onClick = speakerShortcut.onClick,
                    tag = "console-speaker-action",
                )
            }
            ConsoleQuickAction(
                icon = Icons.Default.Keyboard,
                visibleLabel = keyboardLabel.takeIf { showLabels },
                actionDescription = keyboardActionDescription,
                state = keyboardStateDescription,
                selected = keyboardVisible,
                onClick = state.onKeyboard,
                tag = "console-keyboard-action",
                modifier = Modifier.quickOpenOnHold(state.desktop, session.sessionGeneration),
            )
            if (showClipboard) {
                ClipboardGestures(
                    state.desktop.takeIf { pasteProgress == null },
                    state.correctionContextKey,
                    session.videoSurfaceGeneration,
                    movableToolbar = state.viewNavigationVisible,
                ) { gestures ->
                    ConsoleQuickAction(
                        icon = if (pasteProgress == null) Icons.Default.ContentPaste else Icons.Default.Close,
                        visibleLabel = clipboardLabel.takeIf { showLabels },
                        actionDescription = clipboardActionDescription,
                        enabled = pasteProgress != null || session.connection.isSessionUsable,
                        selected = pasteProgress != null,
                        progress = clipboardProgress?.let { progress -> { progress.value } },
                        onClick = state.onClipboard,
                        tag = "console-clipboard-action",
                        modifier = gestures,
                    )
                }
            }
            ConsoleQuickAction(
                icon = Icons.Default.Settings,
                visibleLabel = controlsLabel.takeIf { showLabels },
                actionDescription = openControlsDescription,
                state = statusDescription,
                onClick = state.onOpenControls,
                tag = "console-controls-action",
                statusIcon = sessionStatusIcon(session.connection),
                statusColor = sessionStatusColor(session),
            )
        }
    }
}

@Composable
private fun ConsoleQuickAction(
    icon: ImageVector,
    visibleLabel: String?,
    actionDescription: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    state: String? = null,
    statusIcon: ImageVector? = null,
    statusColor: Color = Color.Unspecified,
    progress: (() -> Float)? = null,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val actionModifier = modifier
        .semantics(mergeDescendants = true) {
            contentDescription = actionDescription
            state?.let { stateDescription = it }
        }
        .testTag(tag)
    if (visibleLabel == null) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = actionModifier.size(48.dp),
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = if (selected) consoleColors.active.copy(alpha = 0.12f) else Color.Transparent,
                contentColor = when {
                    !enabled -> consoleColors.onSurfaceMuted
                    selected -> consoleColors.active
                    else -> consoleColors.onSurface
                },
            ) {
                ConsoleQuickActionIcon(
                    icon = icon,
                    statusIcon = statusIcon,
                    statusColor = statusColor,
                    statusIconInset = 4.dp,
                    modifier = Modifier.fillMaxSize(),
                    progress = progress,
                )
            }
        }
        return
    }
    TextButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (selected) consoleColors.active else consoleColors.onSurface,
            disabledContentColor = consoleColors.onSurfaceMuted,
        ),
        modifier = actionModifier
            .widthIn(min = 84.dp)
            .heightIn(min = 56.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            ConsoleQuickActionIcon(
                icon = icon,
                statusIcon = statusIcon,
                statusColor = statusColor,
                progress = progress,
            )
            Text(
                visibleLabel,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 3,
            )
        }
    }
}

@Composable
private fun ConsoleQuickActionIcon(
    icon: ImageVector,
    statusIcon: ImageVector?,
    statusColor: Color,
    modifier: Modifier = Modifier,
    statusIconInset: Dp = 0.dp,
    progress: (() -> Float)?,
) {
    Box(modifier.size(32.dp), contentAlignment = Alignment.Center) {
        if (progress != null) {
            val colors = LocalConsoleColorScheme.current
            CircularProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .size(32.dp)
                    .testTag("clipboard-send-progress")
                    .clearAndSetSemantics {},
                color = colors.active,
                trackColor = colors.outline,
                strokeWidth = 2.dp,
                gapSize = 0.dp,
            )
        }
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
        )
        if (statusIcon != null) {
            Icon(
                statusIcon,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = statusIconInset, end = statusIconInset)
                    .size(10.dp),
                tint = statusColor,
            )
        }
    }
}

private const val LARGE_TEXT_LAYOUT_FONT_SCALE = 1.5f

@Composable
private fun ClipboardPasteDialog(
    request: PasteConfirmationRequest,
    keyboardLayout: KeyboardLayout,
    revealSensitive: Boolean,
    onRevealSensitive: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (ClipboardPayload) -> Unit,
) {
    // Clipboard text is deliberately never saveable or retained beyond this exact request.
    var draft by remember(request) { mutableStateOf(request.payload) }
    var editTooLarge by remember(request) { mutableStateOf(false) }
    var browserAddress by remember(request, draft, editTooLarge) { mutableStateOf<ClipboardPayload?>(null) }
    val payload = browserAddress ?: draft
    val useBrowser = browserAddress != null
    val issue = remember(payload, keyboardLayout) { payload.typingIssue(keyboardLayout.toProtocolLayout()) }
    val offerBrowser = remember(payload, issue, editTooLarge) {
        issue != null && !editTooLarge && payload.canUseBrowser()
    }
    val focusManager = LocalFocusManager.current
    val softwareKeyboard = LocalSoftwareKeyboardController.current
    val dismissEditor = {
        focusManager.clearFocus()
        softwareKeyboard?.hide()
        onDismiss()
    }
    val previewHidden = payload.isSensitive && !revealSensitive
    AlertDialog(
        onDismissRequest = dismissEditor,
        title = {
            val title = if (useBrowser) R.string.console_clipboard_browser_title
                else R.string.console_clipboard_preview_title
            Text(stringResource(title))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(remember(request, useBrowser) { ScrollState(0) }),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(
                        R.string.console_clipboard_destination,
                        request.target.destinationLabel,
                        request.target.authority,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val characterCount = pluralStringResource(
                    R.plurals.console_clipboard_character_count,
                    payload.characterCount,
                    payload.characterCount,
                )
                val transferDetails = payload.chunkCount > 1 || useBrowser
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        stringResource(
                            R.string.console_clipboard_keyboard_layout,
                            stringResource(
                                if (keyboardLayout == KeyboardLayout.Us) {
                                    R.string.console_keyboard_layout_us
                                } else {
                                    R.string.console_keyboard_layout_uk
                                },
                            ),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    if (!transferDetails) {
                        Text(
                            characterCount,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (transferDetails) {
                    Text(
                        stringResource(
                            R.string.console_clipboard_size,
                            characterCount,
                            pluralStringResource(
                                R.plurals.console_clipboard_utf8_byte_count,
                                payload.utf8ByteCount,
                                payload.utf8ByteCount,
                            ),
                            pluralStringResource(
                                R.plurals.console_clipboard_chunk_count,
                                payload.chunkCount,
                                payload.chunkCount,
                            ),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                if (useBrowser) {
                    Text(
                        stringResource(R.string.console_clipboard_browser_steps),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        stringResource(R.string.console_clipboard_browser_privacy),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = payload.text,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.console_clipboard_browser_address)) },
                        modifier = Modifier.fillMaxWidth().testTag("clipboard-browser-address"),
                        maxLines = 4,
                    )
                    TextButton(onClick = { browserAddress = null }) {
                        Text(stringResource(R.string.console_clipboard_back_to_text))
                    }
                } else if (previewHidden) {
                    Text(
                        text = stringResource(R.string.console_clipboard_sensitive_hidden),
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (issue != null) {
                        Text(
                            stringResource(R.string.console_clipboard_unsupported_hidden),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = payload.text,
                        onValueChange = { editedText ->
                            when (
                                val analysis = ClipboardPayloadAnalyzer.analyzeDirectPlainTextAtIngress(
                                    editedText,
                                    isSensitive = request.payload.isSensitive,
                                )
                            ) {
                                is ClipboardPayloadAnalysis.Accepted -> {
                                    // An IME may echo the retained value after a rejected edit.
                                    // Only changed, valid text resolves that rejection; an echo
                                    // must not silently authorize sending the stale draft.
                                    if (analysis.payload.text != draft.text) {
                                        draft = analysis.payload
                                        editTooLarge = false
                                    }
                                }
                                ClipboardPayloadAnalysis.TooLarge -> editTooLarge = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("clipboard-editor"),
                        label = { Text(stringResource(R.string.console_clipboard_edit_label)) },
                        supportingText = {
                            Text(
                                when {
                                    editTooLarge -> stringResource(
                                        R.string.console_clipboard_edit_too_long,
                                        ClipboardPayloadAnalyzer.MAX_RETAINED_PASTE_BYTES,
                                    )
                                    issue != null -> pluralStringResource(
                                        R.plurals.console_clipboard_unsupported,
                                        issue.count,
                                        issue.count,
                                        issue.firstCode,
                                        issue.firstPosition,
                                    )
                                    else -> stringResource(R.string.console_clipboard_edit_hint)
                                },
                            )
                        },
                        isError = editTooLarge || issue != null,
                        keyboardOptions = KeyboardOptions(
                            autoCorrectEnabled = false,
                            keyboardType = if (payload.isSensitive) KeyboardType.Password else KeyboardType.Text,
                        ),
                        minLines = 2,
                        maxLines = 6,
                    )
                    if (offerBrowser) {
                        OutlinedButton(onClick = {
                            focusManager.clearFocus()
                            softwareKeyboard?.hide()
                            browserAddress = draft.browserTextAddress()
                        }) {
                            Text(stringResource(R.string.console_clipboard_use_browser))
                        }
                    }
                }
                if (payload.isSensitive) {
                    OutlinedButton(onClick = {
                        focusManager.clearFocus()
                        softwareKeyboard?.hide()
                        onRevealSensitive()
                    }) {
                        Icon(
                            imageVector = if (previewHidden) {
                                Icons.Default.Visibility
                            } else {
                                Icons.Default.VisibilityOff
                            },
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(
                                if (previewHidden) {
                                    R.string.console_clipboard_reveal_sensitive
                                } else {
                                    R.string.console_clipboard_hide_sensitive
                                },
                            ),
                        )
                    }
                }
                payload.warnings.forEach { warning ->
                    Text(
                        text = "• " + stringResource(warning.stringResourceId()),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (!useBrowser && (payload.chunkCount > 1 || previewHidden)) {
                    Text(
                        stringResource(R.string.console_clipboard_hid_explanation),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = dismissEditor) { Text(stringResource(R.string.console_cancel)) }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    focusManager.clearFocus()
                    softwareKeyboard?.hide()
                    onConfirm(payload)
                },
                enabled = payload.text.isNotEmpty() && !editTooLarge && issue == null,
                modifier = Modifier.testTag("clipboard-confirm"),
            ) {
                val label = if (useBrowser) R.string.console_clipboard_send_address
                    else R.string.console_clipboard_type_remote
                Text(stringResource(label))
            }
        },
    )
}

private fun ClipboardTextWarning.stringResourceId(): Int = when (this) {
    ClipboardTextWarning.ContainsNewline -> R.string.console_clipboard_warning_newline
    ClipboardTextWarning.ContainsTab -> R.string.console_clipboard_warning_tab
    ClipboardTextWarning.ContainsOtherControlCharacter ->
        R.string.console_clipboard_warning_control
}

@Composable
private fun ConsoleControlSideSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val title = stringResource(R.string.console_quick_controls)
    Surface(
        modifier = modifier.testTag("console-control-sheet").semantics { paneTitle = title },
        color = consoleColors.controlSurfaceElevated,
        contentColor = consoleColors.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        content = { content() },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConsoleControlBottomSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val consoleColors = LocalConsoleColorScheme.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("console-control-sheet"),
        containerColor = consoleColors.controlSurfaceElevated,
        contentColor = consoleColors.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = consoleColors.onSurfaceMuted)
        },
        tonalElevation = 0.dp,
        content = { content() },
    )
}

@Composable
internal fun PointerCaptureStatus(
    state: PointerCaptureState,
    onRetry: () -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state == PointerCaptureState.Idle) return
    val captureMessage = when (state) {
        PointerCaptureState.Active -> stringResource(R.string.console_capture_active)
        PointerCaptureState.Requesting -> stringResource(R.string.console_capture_requesting)
        is PointerCaptureState.Unavailable -> stringResource(R.string.console_capture_unavailable)
        PointerCaptureState.Idle -> return
    }
    Surface(
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .testTag("pointer-capture-status")
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(captureMessage, style = MaterialTheme.typography.labelLarge)
            if (state is PointerCaptureState.Unavailable) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pointer-capture-retry-action"),
                ) {
                    Text(stringResource(R.string.console_retry))
                }
            }
            TextButton(
                onClick = onRelease,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pointer-capture-release-action"),
            ) {
                Text(
                    stringResource(
                        if (state is PointerCaptureState.Unavailable) {
                            R.string.console_close
                        } else {
                            R.string.console_release_input
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun ConsoleControlContent(
    trackpadDragging: Boolean,
    onToggleDrag: () -> Unit,
    applianceControls: Boolean,
    microphone: MicrophoneAction?,
    speaker: SpeakerAction?,
    desktop: DesktopTools?,
    profile: HostProfile,
    session: BackendSession,
    pointerMode: PointerMode,
    keyboardVisible: Boolean,
    viewNavigationVisible: Boolean,
    scrollSensitivity: Float,
    quickZoomPercent: Int,
    onQuickZoomPercentChange: (Int) -> Unit,
    showPanBarInstructions: Boolean,
    onShowPanBarInstructionsChange: (Boolean) -> Unit,
    onClose: () -> Unit,
    onKeyboard: () -> Unit,
    onClipboard: () -> Unit,
    onPointerMode: (PointerMode) -> Unit,
    onViewNavigation: () -> Unit,
    onMouseClick: (MouseButton) -> Unit,
    onFit: () -> Unit,
    onActualSize: () -> Unit,
    onScrollSettings: () -> Unit,
    onVideo: () -> Unit,
    onPower: () -> Unit,
    onMore: () -> Unit,
    onReconnect: () -> Unit,
    onImmersiveMode: () -> Unit,
    immersiveMode: Boolean,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(closeFocus) { closeFocus.requestFocus() }
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SideSessionStatus(profile, session, closeFocus, onClose)
        ViewActions(immersiveMode, onFit, onImmersiveMode)
        if (speaker != null) {
            Box(Modifier.padding(horizontal = 12.dp, vertical = 4.dp).testTag("console-host-audio")) {
                SettingsSwitch(
                    title = stringResource(R.string.speaker_title),
                    description = speaker.description,
                    checked = speaker.state.active,
                    enabled = speaker.enabled,
                    onCheckedChange = { speaker.onClick() },
                )
            }
        }
        if (microphone != null) {
            SheetAction(
                microphone.icon,
                microphone.label,
                microphone.onClick,
                modifier = Modifier.testTag("console-microphone-action"),
                enabled = microphone.active || session.connection.isSessionUsable,
                onLongClick = microphone.onLongClick,
                onLongClickLabel = stringResource(R.string.mic_minimal),
            )
        }
        SheetToggle(
            Icons.Default.Keyboard,
            stringResource(
                if (keyboardVisible) {
                    R.string.console_hide_keyboard
                } else {
                    R.string.console_show_keyboard
                },
            ),
            keyboardVisible,
            onKeyboard,
            enabled = session.connection.isSessionUsable,
        )
        if (desktop != null) {
            SheetAction(
                Icons.Default.Search,
                stringResource(R.string.quick_controls),
                desktop.open,
                modifier = Modifier.testTag("console-quick-open"),
                enabled = desktop.enabled,
            )
        }
        val pasteProgress = session.pasteProgress
        SheetAction(
            if (pasteProgress == null) Icons.Default.ContentPaste else Icons.Default.Close,
            if (pasteProgress == null) {
                stringResource(R.string.console_type_phone_clipboard)
            } else {
                stringResource(
                    if (pasteProgress.phase == RemotePastePhase.Cancelling) {
                        R.string.console_stopping_clipboard_typing_progress
                    } else {
                        R.string.console_cancel_clipboard_typing_progress
                    },
                    pasteProgress.sentKeystrokes,
                    pasteProgress.totalKeystrokes,
                )
            },
            onClipboard,
            enabled = session.connection.isSessionUsable || pasteProgress != null,
        )
        if (desktop != null && pasteProgress == null) {
            HostClipboard.entries.forEach { action ->
                SheetAction(
                    if (action == HostClipboard.Copy) Icons.Default.ContentCopy else Icons.Default.ContentPaste,
                    stringResource(action.label),
                    onClick = {
                        onClose()
                        desktop.send(action.request)
                    },
                    enabled = desktop.enabled,
                )
            }
        }
        PointerModeChoices(
            selected = pointerMode,
            captureEnabled = session.connection.isSessionUsable,
            onSelect = onPointerMode,
        )
        SheetToggle(
            Icons.Default.OpenWith,
            stringResource(
                if (viewNavigationVisible) {
                    R.string.console_hide_view_pad
                } else {
                    R.string.console_dock_view_pad
                },
            ),
            viewNavigationVisible,
            onViewNavigation,
        )
        if (session.connection.isSessionUsable) MouseClickControls(onMouseClick)
        if (!applianceControls && pointerMode == PointerMode.Trackpad) {
            SheetAction(
                Icons.Default.OpenWith,
                stringResource(if (trackpadDragging) R.string.comet_end_drag else R.string.comet_start_drag),
                onToggleDrag,
                enabled = session.connection.isSessionUsable,
            )
        }
        SheetAction(
            Icons.Default.Refresh,
            stringResource(
                if (session.status == ConsoleMessage.AuthenticationExpired) R.string.console_sign_in_again
                else R.string.console_reconnect_stream,
            ),
            onReconnect,
            enabled = session.connection != ConnectionState.Reconnecting,
        )
        SheetAction(
            Icons.Default.OpenWith,
            stringResource(R.string.console_actual_size_remote_view),
            onActualSize,
        )
        if (applianceControls) {
            SheetAction(
                Icons.Default.Tune,
                stringResource(R.string.console_video_settings),
                onVideo,
            )
            SheetAction(
                Icons.Default.PowerSettingsNew,
                stringResource(R.string.console_power_controls),
                onPower,
                enabled = session.connection.isSessionUsable,
            )
        }
        SheetAction(
            Icons.Default.MoreVert,
            stringResource(R.string.console_more_actions),
            onMore,
        )
        SheetAction(
            Icons.Default.OpenWith,
            stringResource(
                R.string.console_scroll_sensitivity_value,
                scrollSensitivity.formatZoom(),
            ),
            onScrollSettings,
        )
        PanBarSettings(
            quickZoomPercent, onQuickZoomPercentChange,
            showPanBarInstructions, onShowPanBarInstructionsChange,
            Modifier.padding(horizontal = 12.dp),
        )
        if (microphone != null) {
            MinimalModeShortcutSetting(microphone)
            Box(Modifier.padding(horizontal = 12.dp)) {
                SettingsSwitch(
                    title = stringResource(R.string.mic_confirm_setting),
                    description = stringResource(R.string.mic_confirm_description),
                    checked = !microphone.skipConfirmation,
                    onCheckedChange = { microphone.onSkipConfirmationChange(!it) },
                )
            }
        }
        SheetAction(
            Icons.Default.LinkOff,
            stringResource(R.string.console_disconnect),
            onDisconnect,
        )
    }
}

/** Emits an adjacent press/release pair from one synchronous UI action. */
private fun RemoteInputSink.sendOneShotMouseClick(button: MouseButton) {
    mouseButton(button, true)
    mouseButton(button, false)
}

@Composable
private fun PointerModeChoices(
    selected: PointerMode,
    captureEnabled: Boolean,
    onSelect: (PointerMode) -> Unit,
) {
    val directLabel = stringResource(R.string.console_pointer_direct)
    val trackpadLabel = stringResource(R.string.console_pointer_trackpad)
    val captureLabel = stringResource(R.string.console_capture_input)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("console-pointer-mode-controls"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.console_pointer_mode_title),
            style = MaterialTheme.typography.labelMedium,
            color = LocalConsoleColorScheme.current.onSurfaceMuted,
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("console-pointer-mode-choices"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = selected == PointerMode.Direct,
                onClick = { onSelect(PointerMode.Direct) },
                label = { Text(directLabel) },
                leadingIcon = {
                    Icon(Icons.Default.TouchApp, contentDescription = null)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = directLabel },
                colors = consoleFilterChipColors(),
            )
            FilterChip(
                selected = selected == PointerMode.Trackpad,
                onClick = { onSelect(PointerMode.Trackpad) },
                label = { Text(trackpadLabel) },
                leadingIcon = {
                    Icon(Icons.Default.Mouse, contentDescription = null)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = trackpadLabel },
                colors = consoleFilterChipColors(),
            )
            FilterChip(
                selected = selected == PointerMode.Captured,
                enabled = captureEnabled,
                onClick = { onSelect(PointerMode.Captured) },
                label = { Text(captureLabel) },
                leadingIcon = {
                    Icon(Icons.Default.OpenWith, contentDescription = null)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = captureLabel },
                colors = consoleFilterChipColors(),
            )
        }
        Text(
            text = stringResource(R.string.console_capture_input_detail),
            style = MaterialTheme.typography.bodySmall,
            color = LocalConsoleColorScheme.current.onSurfaceMuted,
        )
    }
}

@Composable
private fun consoleFilterChipColors() = LocalConsoleColorScheme.current.let { consoleColors ->
    FilterChipDefaults.filterChipColors(
        containerColor = consoleColors.controlSurface,
        labelColor = consoleColors.onSurface,
        iconColor = consoleColors.onSurface,
        disabledContainerColor = consoleColors.controlSurface,
        disabledLabelColor = consoleColors.onSurfaceMuted,
        disabledLeadingIconColor = consoleColors.onSurfaceMuted,
        selectedContainerColor = consoleColors.active,
        selectedLabelColor = consoleColors.onActive,
        selectedLeadingIconColor = consoleColors.onActive,
        disabledSelectedContainerColor = consoleColors.controlSurface,
    )
}

@Composable
private fun MouseClickControls(onClick: (MouseButton) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("console-mouse-controls"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.console_mouse_buttons),
            style = MaterialTheme.typography.labelMedium,
            color = LocalConsoleColorScheme.current.onSurfaceMuted,
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("console-mouse-button-actions"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MouseClickButton(
                label = stringResource(R.string.console_mouse_middle_click),
                tag = "console-mouse-middle-click",
            ) { onClick(MouseButton.Middle) }
            MouseClickButton(
                label = stringResource(R.string.console_mouse_back_click),
                tag = "console-mouse-back-click",
            ) { onClick(MouseButton.Back) }
            MouseClickButton(
                label = stringResource(R.string.console_mouse_forward_click),
                tag = "console-mouse-forward-click",
            ) { onClick(MouseButton.Forward) }
        }
    }
}

@Composable
private fun MouseClickButton(label: String, tag: String, onClick: () -> Unit) {
    val consoleColors = LocalConsoleColorScheme.current
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = label }
            .testTag(tag),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = consoleColors.onSurface,
        ),
    ) {
        Text(label, maxLines = 1)
    }
}

@Composable
private fun ViewActions(immersiveMode: Boolean, onFit: () -> Unit, onImmersiveMode: () -> Unit) {
    val colors = LocalConsoleColorScheme.current
    val fitLabel = stringResource(R.string.console_fit_view)
    val fullScreenLabel = stringResource(
        if (immersiveMode) R.string.console_exit_immersive else R.string.console_enter_immersive,
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = if (LocalDensity.current.fontScale >= LARGE_TEXT_LAYOUT_FONT_SCALE) 1 else 2,
    ) {
        OutlinedButton(
            onClick = onFit,
            modifier = Modifier.weight(0.4f).heightIn(min = 48.dp).semantics { contentDescription = fitLabel },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(Icons.Default.FitScreen, null, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(fitLabel)
        }
        OutlinedButton(
            onClick = onImmersiveMode,
            modifier = Modifier.weight(0.6f).heightIn(min = 48.dp).semantics { contentDescription = fullScreenLabel },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(
                if (immersiveMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(fullScreenLabel)
        }
    }
}

@Composable
private fun SideSessionStatus(
    profile: HostProfile,
    session: BackendSession,
    closeFocus: FocusRequester,
    onClose: () -> Unit,
) {
    var details by rememberSaveable(profile.id) { mutableStateOf(false) }
    val consoleColors = LocalConsoleColorScheme.current
    val connectionStatus = connectionLabel(session.connection)
    val statusSummary = if (details) sessionStatusSummary(session) else session.streamLabel.displayText()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("console-status-summary")
            .padding(horizontal = 2.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose, modifier = Modifier.focusRequester(closeFocus)) {
                Icon(Icons.Default.Close, stringResource(R.string.console_close_controls))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    profile.name.ifBlank { profile.authority },
                    style = MaterialTheme.typography.labelLarge,
                    color = consoleColors.onSurface,
                    maxLines = if (details) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = sessionStatusIcon(session.connection),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = sessionStatusColor(session),
                    )
                    Text(
                        listOf(connectionStatus, statusSummary)
                            .filter(String::isNotBlank)
                            .joinToString(stringResource(R.string.console_status_separator)),
                        style = MaterialTheme.typography.labelSmall,
                        color = consoleColors.onSurfaceMuted,
                        modifier = Modifier.testTag("console-connection-status-label"),
                    )
                }
            }
            IconButton(onClick = { details = !details }) {
                Icon(
                    Icons.Default.Info,
                    stringResource(if (details) R.string.console_hide_details else R.string.console_show_details),
                    tint = if (details) consoleColors.active else consoleColors.onSurface,
                )
            }
        }
        if (!details) return@Column
        Text(
            profile.authority,
            style = MaterialTheme.typography.labelSmall,
            color = consoleColors.onSurfaceMuted,
        )
        if (session.lastActionFeedback?.content == ConsoleMessage.VideoSettingsApplied) {
            Text(
                stringResource(R.string.console_message_video_settings_applied),
                style = MaterialTheme.typography.labelSmall,
                color = consoleColors.onSurfaceMuted,
            )
        }
        val applicationVersion = session.deviceStatus.applicationVersion.takeIf(String::isNotBlank)
        val hardwareVersion = session.deviceStatus.hardwareVersion?.takeIf(String::isNotBlank)
        val deviceDetails = listOfNotNull(
            applicationVersion?.let { stringResource(R.string.console_device_app_version, it) },
            hardwareVersion?.let { stringResource(R.string.console_device_hardware_version, it) },
            session.deviceStatus.mdnsName?.takeIf(String::isNotBlank),
        )
        if (deviceDetails.isNotEmpty()) {
            Text(
                deviceDetails.joinToString(stringResource(R.string.console_status_separator)),
                style = MaterialTheme.typography.labelSmall,
                color = consoleColors.onSurfaceMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        session.deviceStatus.powerOn?.let { powerOn ->
            val powerLabel = stringResource(
                if (powerOn) R.string.console_host_power_on else R.string.console_host_power_off,
            )
            val driveLabel = if (session.deviceStatus.hardDriveActive == true) {
                stringResource(R.string.console_host_drive_active)
            } else {
                null
            }
            Text(
                listOfNotNull(powerLabel, driveLabel)
                    .joinToString(stringResource(R.string.console_status_separator)),
                style = MaterialTheme.typography.labelSmall,
                color = consoleColors.onSurfaceMuted,
            )
        }
        session.status?.let { status ->
            Text(
                status.displayText(),
                style = MaterialTheme.typography.labelSmall,
                color = consoleColors.onSurfaceMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun sessionStatusIcon(connection: ConnectionState): ImageVector = when (connection) {
    ConnectionState.Connected -> Icons.Default.CheckCircle
    ConnectionState.Degraded -> Icons.Default.ErrorOutline
    ConnectionState.Connecting, ConnectionState.Reconnecting -> Icons.Default.Refresh
    ConnectionState.Failed -> Icons.Default.ErrorOutline
    ConnectionState.Disconnected -> Icons.Default.LinkOff
}

@Composable
private fun sessionStatusColor(session: BackendSession): Color {
    val consoleColors = LocalConsoleColorScheme.current
    return when (session.connection) {
        ConnectionState.Connected -> consoleColors.connected
        ConnectionState.Degraded -> consoleColors.warning
        ConnectionState.Connecting, ConnectionState.Reconnecting -> consoleColors.warning
        ConnectionState.Failed -> consoleColors.critical
        ConnectionState.Disconnected -> consoleColors.onSurfaceMuted
    }
}

@Composable
private fun sessionStatusSummary(session: BackendSession): String {
    val frames = session.framesPerSecond?.let { value ->
        stringResource(R.string.console_status_fps, value)
    }
    val latency = session.roundTripMs?.let { value ->
        stringResource(R.string.console_status_latency, value)
    }
    val dropped = session.droppedFrames.takeIf { it > 0L }?.let { value ->
        stringResource(R.string.console_status_dropped_frames, value)
    }
    val stalls = session.videoStallEvents.takeIf { it > 0L }?.let { value ->
        stringResource(R.string.console_status_video_stalls, value)
    }
    return listOfNotNull(session.streamLabel.displayText(), frames, latency, dropped, stalls)
        .joinToString(stringResource(R.string.console_status_separator))
}

@Composable
private fun SheetAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val contentColor = if (enabled) consoleColors.onSurface else consoleColors.onSurfaceMuted
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .combinedClickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = onLongClickLabel,
            )
            .semantics {
                contentDescription = label
                if (!enabled) disabled()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
        )
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
        )
    }
}

@Composable
private fun SheetToggle(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val tint = when {
        !enabled -> consoleColors.onSurfaceMuted
        selected -> consoleColors.active
        else -> consoleColors.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = selected,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { onClick() },
            )
            .semantics { contentDescription = label }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
        )
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = tint,
        )
    }
}

@Composable
private fun ScrollSettingsDialog(
    initialSensitivity: Float,
    onDismiss: () -> Unit,
    onApply: (Float) -> Unit,
) {
    var sensitivity by rememberSaveable(initialSensitivity) {
        mutableFloatStateOf(normalizeScrollSensitivity(initialSensitivity))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.console_scroll_settings_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    stringResource(R.string.console_scroll_settings_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    sensitivity.formatZoom(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Slider(
                    value = sensitivity,
                    onValueChange = { sensitivity = normalizeScrollSensitivity(it) },
                    valueRange = MIN_SCROLL_SENSITIVITY..MAX_SCROLL_SENSITIVITY,
                    steps = 4,
                    modifier = Modifier.testTag("scroll-sensitivity-slider"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(R.string.console_scroll_slower),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Text(
                        stringResource(R.string.console_scroll_faster),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(normalizeScrollSensitivity(sensitivity)) }) {
                Text(stringResource(R.string.console_apply))
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { sensitivity = DEFAULT_SCROLL_SENSITIVITY }) {
                    Text(stringResource(R.string.console_reset))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.console_cancel))
                }
            }
        },
    )
}

@Composable
private fun VideoSettingsDialog(
    initial: VideoSettings,
    supportsManualResolution: Boolean,
    appliedTransport: String,
    fallbackDetail: String?,
    initialMjpegFrameDetectionEnabled: Boolean,
    onDismiss: () -> Unit,
    onApply: (VideoSettings, Boolean) -> Unit,
) {
    var transport by rememberSaveable(initial) { mutableStateOf(initial.transportPreference) }
    var resolution by rememberSaveable(initial) { mutableIntStateOf(initial.resolutionHeight) }
    var fps by rememberSaveable(initial) { mutableIntStateOf(initial.framesPerSecond) }
    var bitrate by rememberSaveable(initial) { mutableIntStateOf(initial.bitrateKbps) }
    var quality by rememberSaveable(initial) { mutableIntStateOf(initial.jpegQuality) }
    var gop by rememberSaveable(initial) { mutableIntStateOf(initial.gopFrames) }
    var mjpegFrameDetectionEnabled by rememberSaveable(initialMjpegFrameDetectionEnabled) {
        mutableStateOf(initialMjpegFrameDetectionEnabled)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.console_video_settings)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    stringResource(R.string.console_applied_transport, appliedTransport),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("video-applied-transport"),
                )
                if (fallbackDetail != null) {
                    Text(
                        fallbackDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("video-fallback-detail"),
                    )
                }
                ChoiceRow(
                    stringResource(R.string.console_transport),
                    VideoTransportPreference.entries,
                    transport,
                    { preference ->
                        stringResource(
                            when (preference) {
                                VideoTransportPreference.Auto -> R.string.console_transport_auto
                                VideoTransportPreference.WEBRTC -> R.string.console_transport_webrtc
                                VideoTransportPreference.H264 -> R.string.console_transport_h264
                                VideoTransportPreference.MJPEG -> R.string.console_transport_mjpeg
                            },
                        )
                    },
                ) { transport = it }
                if (supportsManualResolution) {
                    ChoiceRow(
                        stringResource(R.string.console_resolution),
                        listOf(0, 480, 600, 720, 1080),
                        resolution,
                        {
                            if (it == 0) {
                                stringResource(R.string.console_resolution_native)
                            } else {
                                stringResource(R.string.console_resolution_value, it)
                            }
                        },
                    ) { resolution = it }
                }
                ChoiceRow(
                    stringResource(R.string.console_frame_rate),
                    listOf(24, 30, 60),
                    fps,
                    { stringResource(R.string.console_frame_rate_value, it) },
                ) { fps = it }
                if (transport != VideoTransportPreference.MJPEG) {
                    Text(
                        stringResource(R.string.console_h264_settings),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    ChoiceRow(
                        stringResource(R.string.console_h264_bitrate),
                        listOf(1_000, 2_000, 3_000, 5_000),
                        bitrate,
                        { stringResource(R.string.console_bitrate_value, it / 1_000) },
                    ) { bitrate = it }
                    ChoiceRow(
                        stringResource(R.string.console_h264_gop),
                        listOf(10, 30, 50, 100),
                        gop,
                        {
                            pluralStringResource(
                                R.plurals.console_h264_gop_value,
                                it,
                                it,
                            )
                        },
                    ) { gop = it }
                }
                if (transport != VideoTransportPreference.H264) {
                    Text(
                        stringResource(
                            if (transport == VideoTransportPreference.MJPEG) R.string.console_mjpeg_settings
                            else R.string.console_mjpeg_fallback_settings,
                        ),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    ChoiceRow(
                        stringResource(R.string.console_mjpeg_quality),
                        listOf(50, 60, 80, 100),
                        quality,
                        { it.toString() },
                    ) { quality = it }
                    MjpegFrameDetectionPreferenceControl(
                        enabled = mjpegFrameDetectionEnabled,
                        onEnabledChange = { mjpegFrameDetectionEnabled = it },
                    )
                }
                Text(
                    stringResource(R.string.console_video_settings_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(
                        VideoSettings(
                            transportPreference = transport,
                            resolutionHeight = if (supportsManualResolution) resolution else 0,
                            framesPerSecond = fps,
                            bitrateKbps = bitrate,
                            jpegQuality = quality,
                            gopFrames = gop,
                        ),
                        mjpegFrameDetectionEnabled,
                    )
                },
            ) {
                Text(stringResource(R.string.console_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.console_cancel))
            }
        },
    )
}

@Composable
private fun <T> ChoiceRow(
    title: String,
    choices: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(R.string.console_video_preference, title, label(selected)),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            choices.forEach { choice ->
                FilterChip(
                    selected = choice == selected,
                    onClick = { onSelect(choice) },
                    label = { Text(label(choice)) },
                )
            }
        }
    }
}

@Composable
private fun PowerMenuDialog(onDismiss: () -> Unit, onChoose: (PowerAction) -> Unit) {
    val consoleColors = LocalConsoleColorScheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.PowerSettingsNew,
                contentDescription = null,
                tint = consoleColors.warning,
            )
        },
        title = { Text(stringResource(R.string.console_host_controls)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PowerChoice(
                    stringResource(R.string.console_power_button),
                    stringResource(R.string.console_power_button_detail),
                ) { onChoose(PowerAction.ShortPress) }
                PowerChoice(
                    stringResource(R.string.console_reset_button),
                    stringResource(R.string.console_reset_button_detail),
                ) { onChoose(PowerAction.Reset) }
                PowerChoice(
                    stringResource(R.string.console_force_power_off),
                    stringResource(R.string.console_force_power_off_detail),
                ) { onChoose(PowerAction.LongPress()) }
                PowerChoice(
                    stringResource(R.string.console_ctrl_alt_delete),
                    stringResource(R.string.console_ctrl_alt_delete_detail),
                ) { onChoose(PowerAction.CtrlAltDelete) }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.console_close))
            }
        },
    )
}

@Composable
private fun PowerChoice(title: String, detail: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Text(title)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ConfirmPowerDialog(
    request: PendingPowerAction,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val action = request.action
    val (title, detail, confirmLabel) = when (action) {
        PowerAction.ShortPress -> Triple(
            stringResource(R.string.console_confirm_power_title),
            stringResource(R.string.console_confirm_power_detail),
            stringResource(R.string.console_confirm_power_action),
        )
        PowerAction.Reset -> Triple(
            stringResource(R.string.console_confirm_reset_title),
            stringResource(R.string.console_confirm_reset_detail),
            stringResource(R.string.console_confirm_reset_action),
        )
        is PowerAction.LongPress -> Triple(
            stringResource(R.string.console_confirm_force_off_title),
            pluralStringResource(
                R.plurals.console_confirm_force_off_detail,
                action.seconds,
                action.seconds,
            ),
            stringResource(R.string.console_confirm_force_off_action),
        )
        PowerAction.CtrlAltDelete -> {
            Triple(
                stringResource(R.string.console_confirm_ctrl_alt_delete_title),
                stringResource(R.string.console_confirm_ctrl_alt_delete_detail),
                stringResource(R.string.console_confirm_ctrl_alt_delete_action),
            )
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(
                        R.string.console_confirm_host_target,
                        request.destinationName,
                        request.destination.authority,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.testTag("power-confirmation-target"),
                )
                Text(detail)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("power-confirmation-action"),
                colors = if (action == PowerAction.Reset || action is PowerAction.LongPress) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.console_cancel))
            }
        },
    )
}

@Composable
private fun DisconnectConfirmationDialog(
    destinationName: String,
    authority: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.console_disconnect_title, destinationName))
        },
        text = {
            Text(
                stringResource(R.string.console_disconnect_detail, authority),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("disconnect-confirmation-action"),
            ) {
                Text(stringResource(R.string.console_disconnect))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.console_cancel))
            }
        },
    )
}

@Composable
private fun MoreActionsDialog(
    applianceControls: Boolean,
    onDismiss: () -> Unit,
    onReconnect: () -> Unit,
    onResetHid: () -> Unit,
    onDeviceInfo: () -> Unit,
    phase3Available: Boolean,
    onVirtualMedia: () -> Unit,
    onWakeOnLan: () -> Unit,
    administrationAvailable: Boolean,
    onAdministration: () -> Unit,
    operatorToolsAvailable: Boolean,
    onOperatorTools: () -> Unit,
    automationAvailable: Boolean,
    onAutomation: () -> Unit,
    picoClawAvailable: Boolean,
    picoClawUnsupported: Boolean,
    onPicoClaw: () -> Unit,
    immersiveMode: Boolean,
    onImmersiveMode: () -> Unit,
    onDisconnect: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.console_actions_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.console_actions_session_group), style = MaterialTheme.typography.titleSmall)
                OutlinedButton(onClick = onReconnect, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.console_reconnect_stream))
                }
                OutlinedButton(onClick = onResetHid, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Usb, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(if (applianceControls) R.string.console_reset_keyboard_mouse else R.string.comet_release_input))
                }
                OutlinedButton(
                    onClick = onImmersiveMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("immersive-mode-action"),
                ) {
                    Icon(Icons.Default.FitScreen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(
                            if (immersiveMode) {
                                R.string.console_exit_immersive
                            } else {
                                R.string.console_enter_immersive
                            },
                        ),
                    )
                }
                OutlinedButton(onClick = onDisconnect, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.LinkOff, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.console_disconnect))
                }
                if (applianceControls) HorizontalDivider()
                if (applianceControls) Text(stringResource(R.string.console_actions_device_group), style = MaterialTheme.typography.titleSmall)
                if (applianceControls) OutlinedButton(
                    onClick = onDeviceInfo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("device-info-action"),
                ) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.console_device_details))
                }
                if (phase3Available) {
                    OutlinedButton(
                        onClick = onVirtualMedia,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phase3-virtual-media-action"),
                    ) {
                        Icon(Icons.Default.Usb, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.console_virtual_media))
                    }
                    OutlinedButton(
                        onClick = onWakeOnLan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phase3-wol-action"),
                    ) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.console_wake_on_lan))
                    }
                }
                if (administrationAvailable) {
                    OutlinedButton(
                        onClick = onAdministration,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("administration-action"),
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.console_administration))
                    }
                }
                if (operatorToolsAvailable) {
                    OutlinedButton(
                        onClick = onOperatorTools,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("operator-tools-action"),
                    ) {
                        Icon(Icons.Default.Keyboard, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.console_operator_tools))
                    }
                }
                if (automationAvailable) {
                    OutlinedButton(
                        onClick = onAutomation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("automation-action"),
                    ) {
                        Icon(Icons.Default.Keyboard, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.automation_title))
                    }
                }
                if (picoClawAvailable) {
                    OutlinedButton(
                        onClick = onPicoClaw,
                        enabled = !picoClawUnsupported,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("picoclaw-action"),
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.picoclaw_action))
                    }
                    if (picoClawUnsupported) {
                        Text(
                            stringResource(R.string.picoclaw_unsupported_firmware),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.console_close))
            }
        },
    )
}

internal enum class ConsoleControlsPresentation {
    BottomSheet, SideOverlay, BottomDock, SupportingPane, Tabletop,
}

internal fun consoleControlsPresentation(
    isExpandedWidth: Boolean,
    isCompactWidth: Boolean,
    heightDp: Float,
    videoAndControlsFit: Boolean = false,
    bookPanesFit: Boolean = false,
    tabletop: Boolean = false,
): ConsoleControlsPresentation = when {
    tabletop -> ConsoleControlsPresentation.Tabletop
    bookPanesFit -> ConsoleControlsPresentation.SupportingPane
    heightDp < COMPACT_PORTRAIT_MIN_HEIGHT_DP -> ConsoleControlsPresentation.SideOverlay
    isCompactWidth -> ConsoleControlsPresentation.BottomSheet
    isExpandedWidth -> ConsoleControlsPresentation.SupportingPane
    videoAndControlsFit -> ConsoleControlsPresentation.BottomDock
    else -> ConsoleControlsPresentation.SideOverlay
}

private fun consoleSideSheetWidth(widthDp: Float): Float = when {
    widthDp >= MEDIUM_WIDTH_DP -> MEDIUM_SIDE_SHEET_WIDTH_DP
    else -> COMPACT_SIDE_SHEET_WIDTH_DP.coerceAtMost(widthDp * MAX_SIDE_SHEET_WIDTH_FRACTION)
}

@Composable
private fun Float.formatZoom(): String = stringResource(R.string.console_multiplier_format, this)

@Composable
private fun connectionLabel(state: ConnectionState): String = stringResource(
    when (state) {
        ConnectionState.Disconnected -> R.string.console_connection_disconnected
        ConnectionState.Connecting -> R.string.console_connection_connecting
        ConnectionState.Connected -> R.string.console_connection_connected
        ConnectionState.Degraded -> R.string.console_connection_degraded
        ConnectionState.Reconnecting -> R.string.console_connection_reconnecting
        ConnectionState.Failed -> R.string.console_connection_failed
    },
)

private const val MEDIUM_WIDTH_DP = 600f
private val MIN_BOTTOM_DOCK_HEIGHT = 240.dp
private val MIN_BOOK_PANE_WIDTH = 280.dp
private val MIN_TABLETOP_VIDEO_HEIGHT = 96.dp
private val MIN_TABLETOP_TOOL_HEIGHT = 72.dp
private const val COMPACT_PORTRAIT_MIN_HEIGHT_DP = 480f
private const val COMPACT_SIDE_SHEET_WIDTH_DP = 216f
private const val MEDIUM_SIDE_SHEET_WIDTH_DP = 280f
private const val SUPPORTING_PANE_WIDTH_DP = 320
private const val MAX_SIDE_SHEET_WIDTH_FRACTION = 0.78f
private const val BOTTOM_SHEET_MAX_HEIGHT_FRACTION = 0.78f
// Material's drag handle is 48 dp tall. Leave a further 8 dp between it and fitted video.
private val SHEET_DRAG_HANDLE_HEIGHT = 56.dp
private const val CONTROL_SCRIM_ALPHA = 0.32f
private val OFFLINE_UPDATE_MIME_TYPES = arrayOf(
    "application/gzip",
    "application/x-gzip",
    "application/octet-stream",
)
