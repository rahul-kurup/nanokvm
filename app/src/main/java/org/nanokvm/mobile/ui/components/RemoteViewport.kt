package org.nanokvm.mobile.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.os.SystemClock
import android.view.Surface
import android.view.TextureView
import android.view.ViewConfiguration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.nanokvm.mobile.R
import org.nanokvm.mobile.data.DEFAULT_QUICK_ZOOM_PERCENT
import org.nanokvm.mobile.data.DEFAULT_SCROLL_SENSITIVITY
import org.nanokvm.mobile.data.normalizeScrollSensitivity
import org.nanokvm.mobile.runtime.RemoteInputSink
import org.nanokvm.mobile.runtime.VideoSurfaceSink
import org.nanokvm.mobile.runtime.MouseButton
import org.nanokvm.mobile.ui.input.ExternalAbsolutePosition
import org.nanokvm.mobile.ui.input.ExternalPointerInputRouter
import org.nanokvm.mobile.ui.input.ExternalPointerRoutingMode
import org.nanokvm.mobile.ui.input.PointerCaptureController
import org.nanokvm.mobile.ui.input.PointerCaptureHost
import org.nanokvm.mobile.ui.input.PointerCaptureReleaseReason
import org.nanokvm.mobile.ui.input.RelativeMotionAccumulator
import org.nanokvm.mobile.ui.input.detectMinimalTrackpadGestures
import org.nanokvm.mobile.ui.input.dispatchTo
import org.nanokvm.mobile.ui.input.routeExternalMouseInput
import org.nanokvm.mobile.ui.theme.LocalConsoleColorScheme
import org.nanokvm.mobile.ui.theme.microphoneGlass
import org.nanokvm.mobile.ui.viewport.FloatPoint
import org.nanokvm.mobile.ui.viewport.FloatRect
import org.nanokvm.mobile.ui.viewport.FloatSize
import org.nanokvm.mobile.ui.viewport.HidAbsolutePoint
import org.nanokvm.mobile.ui.viewport.RemotePoint
import org.nanokvm.mobile.ui.viewport.ViewportTransform
import org.nanokvm.mobile.ui.viewport.ViewportScaleMode
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sign

enum class PointerMode { Direct, Trackpad, Captured }

enum class ViewportAction { FocusTop, Center, FocusBottom, ZoomOut, ZoomIn, Fit, ActualSize }

data class ViewportCommand(
    val sequence: Int,
    val action: ViewportAction,
)

@Composable
fun RemoteViewport(
    input: RemoteInputSink,
    videoSurface: VideoSurfaceSink,
    remoteWidth: Int,
    remoteHeight: Int,
    videoSurfaceGeneration: Long,
    pointerMode: PointerMode,
    fitRequest: Int,
    modifier: Modifier = Modifier,
    inputGeneration: Long = 0,
    inputEnabled: Boolean = true,
    viewNavigationVisible: Boolean = false,
    keyboardVisible: Boolean = false,
    viewportCommand: ViewportCommand? = null,
    scrollSensitivity: Float = DEFAULT_SCROLL_SENSITIVITY,
    quickZoomPercent: Int = DEFAULT_QUICK_ZOOM_PERCENT,
    showPanBarInstructions: Boolean = false,
    pointerCaptureController: PointerCaptureController? = null,
    onZoomChanged: (Float) -> Unit = {},
    onViewportScaleChanged: (ViewportScaleMode, Float) -> Unit = { _, _ -> },
    minimalTrackpadIndicator: (@Composable () -> Unit)? = null,
    navigationSignal: (@Composable () -> Unit)? = null,
    expandedNavigationAction: @Composable () -> Unit = {},
    navigationActions: @Composable () -> Unit = {},
    desktopTouch: Modifier = Modifier,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val normalizedScrollSensitivity = normalizeScrollSensitivity(scrollSensitivity)
    var localSize by remember { mutableStateOf(IntSize.Zero) }
    val transformState = rememberSaveable(
        remoteWidth,
        remoteHeight,
        saver = viewportTransformStateSaver(remoteWidth, remoteHeight),
    ) {
        mutableStateOf(
            ViewportTransform.fit(
                remoteWidth = remoteWidth,
                remoteHeight = remoteHeight,
                viewport = localSize.toViewportSize(),
            ),
        )
    }
    LaunchedEffect(remoteWidth, remoteHeight, quickZoomPercent) {
        val current = transformState.value
        if (current.quickZoomPercent != quickZoomPercent) {
            transformState.value = current.withViewportPreservingCenter(current.viewport, quickZoomPercent)
        }
        onZoomChanged(transformState.value.zoom)
        onViewportScaleChanged(
            transformState.value.scaleMode,
            transformState.value.contentScale,
        )
    }
    val transform = transformState.value
    // Save the destination, never a partially animated frame. The TextureView and both input paths
    // consult the same interpolated transform while a double-tap zoom is in flight.
    var zoomMotion by remember(remoteWidth, remoteHeight, inputGeneration) {
        mutableStateOf<QuickZoomMotion?>(null)
    }
    zoomMotion?.let { motion ->
        LaunchedEffect(motion, transform) {
            if (motion.target == transform) motion.fraction.animateTo(1f, tween(180))
            if (zoomMotion === motion) zoomMotion = null
        }
    }
    fun displayedView(): ViewportTransform {
        val current = transformState.value
        val motion = zoomMotion
        return if (motion != null && motion.target == current) motion.frame() else current
    }
    var lastDirectAnchor by remember(remoteWidth, remoteHeight) {
        mutableStateOf<RemotePoint?>(null)
    }
    var accessibilityPointer by remember(remoteWidth, remoteHeight) {
        mutableStateOf(RemotePoint(remoteWidth / 2f, remoteHeight / 2f))
    }
    var lastDirectAnchorAtMillis by remember { mutableLongStateOf(0L) }
    var keyboardFramingActive by remember { mutableStateOf(false) }
    var handledFitRequest by rememberSaveable(
        inputGeneration,
        remoteWidth,
        remoteHeight,
    ) { mutableIntStateOf(fitRequest) }
    LaunchedEffect(fitRequest) {
        if (fitRequest != handledFitRequest) {
            handledFitRequest = fitRequest
            keyboardFramingActive = false
            transformState.value = transformState.value.fit()
            onZoomChanged(transformState.value.zoom)
            onViewportScaleChanged(
                transformState.value.scaleMode,
                transformState.value.contentScale,
            )
        }
    }
    LaunchedEffect(inputGeneration, pointerCaptureController) {
        pointerCaptureController?.release(PointerCaptureReleaseReason.SessionChanged)
    }
    LaunchedEffect(pointerMode, pointerCaptureController) {
        if (pointerMode != PointerMode.Captured) {
            pointerCaptureController?.release(PointerCaptureReleaseReason.PointerModeChanged)
        }
    }
    LaunchedEffect(keyboardVisible, pointerCaptureController) {
        if (keyboardVisible) {
            pointerCaptureController?.release(PointerCaptureReleaseReason.KeyboardOpened)
        }
    }
    LaunchedEffect(keyboardVisible) {
        if (!keyboardVisible) {
            keyboardFramingActive = false
            return@LaunchedEffect
        }
        keyboardFramingActive = lastDirectAnchor != null &&
            SystemClock.elapsedRealtime() - lastDirectAnchorAtMillis <= INPUT_ANCHOR_MAX_AGE_MILLIS
        if (keyboardFramingActive) {
            lastDirectAnchor?.let { anchor ->
                transformState.value = transformState.value.revealVertically(anchor)
            }
        }
    }

    fun directTarget(offset: Offset): HidAbsolutePoint? {
        val point = displayedView().screenToRemote(FloatPoint(offset.x, offset.y)) ?: return null
        lastDirectAnchor = point
        accessibilityPointer = point
        lastDirectAnchorAtMillis = SystemClock.elapsedRealtime()
        if (keyboardVisible) keyboardFramingActive = false
        return point.toHidAbsolute(remoteWidth, remoteHeight)
    }

    fun clickAt(offset: Offset, button: MouseButton): Boolean {
        val hid = directTarget(offset) ?: return false
        input.clickAbsolute(hid.x, hid.y, button)
        return true
    }

    fun clickCurrentCursor(button: MouseButton) {
        input.mouseButton(button, true)
        input.mouseButton(button, false)
    }

    fun movePointerForAccessibility(deltaX: Int, deltaY: Int): Boolean {
        if (pointerMode != PointerMode.Direct) {
            input.moveRelative(deltaX, deltaY)
            return true
        }
        accessibilityPointer = RemotePoint(
            x = (accessibilityPointer.x + deltaX).coerceIn(0f, (remoteWidth - 1).coerceAtLeast(0).toFloat()),
            y = (accessibilityPointer.y + deltaY).coerceIn(0f, (remoteHeight - 1).coerceAtLeast(0).toFloat()),
        )
        lastDirectAnchor = accessibilityPointer
        lastDirectAnchorAtMillis = SystemClock.elapsedRealtime()
        val hid = accessibilityPointer.toHidAbsolute(remoteWidth, remoteHeight)
        input.moveAbsolute(hid.x, hid.y)
        return true
    }

    fun clickPointerForAccessibility(button: MouseButton): Boolean {
        if (pointerMode == PointerMode.Direct) {
            val hid = accessibilityPointer.toHidAbsolute(remoteWidth, remoteHeight)
            input.clickAbsolute(hid.x, hid.y, button)
        } else {
            clickCurrentCursor(button)
        }
        return true
    }

    fun panView(delta: FloatPoint) {
        keyboardFramingActive = false
        transformState.value = displayedView().panBy(delta)
    }

    fun setView(next: ViewportTransform) {
        keyboardFramingActive = false
        transformState.value = next
        onZoomChanged(next.zoom)
        onViewportScaleChanged(next.scaleMode, next.contentScale)
    }

    fun zoomView(multiplier: Float) {
        val viewport = transformState.value.viewport
        setView(displayedView().zoomBy(
            multiplier = multiplier,
            focalPoint = FloatPoint(viewport.width / 2f, viewport.height / 2f),
        ))
    }

    fun fitView() = setView(transformState.value.fit())

    fun actualSizeView() = setView(transformState.value.actualSize())

    LaunchedEffect(viewportCommand) {
        val action = viewportCommand?.action ?: return@LaunchedEffect
        keyboardFramingActive = false
        when (action) {
            ViewportAction.FocusTop -> transformState.value = transformState.value.focusTop()
            ViewportAction.Center -> transformState.value = transformState.value.center()
            ViewportAction.FocusBottom -> transformState.value = transformState.value.focusBottom()
            ViewportAction.ZoomOut -> zoomView(0.8f)
            ViewportAction.ZoomIn -> zoomView(1.25f)
            ViewportAction.Fit -> fitView()
            ViewportAction.ActualSize -> actualSizeView()
        }
        if (
            action == ViewportAction.FocusTop ||
            action == ViewportAction.Center ||
            action == ViewportAction.FocusBottom
        ) {
            onZoomChanged(transformState.value.zoom)
            onViewportScaleChanged(
                transformState.value.scaleMode,
                transformState.value.contentScale,
            )
        }
    }

    // Reset synchronously when the navigation pad is hidden or re-docked. An asynchronous
    // LaunchedEffect can race the first expand tap after re-docking and immediately collapse it.
    var viewControlsVisible by remember(viewNavigationVisible) { mutableStateOf(false) }
    var viewNavMinimized by rememberSaveable { mutableStateOf(false) }
    var viewNavMinOffsetX by rememberSaveable { mutableFloatStateOf(0f) }
    var viewNavMinOffsetY by rememberSaveable { mutableFloatStateOf(0f) }
    LaunchedEffect(pointerMode) {
        if (pointerMode == PointerMode.Captured) viewControlsVisible = false
    }
    BackHandler(enabled = viewNavigationVisible && !viewNavMinimized && viewControlsVisible) {
        viewControlsVisible = false
    }

    val remotePointerDescription = stringResource(R.string.console_remote_pointer)
    val movePointerLeftLabel = stringResource(R.string.console_move_pointer_left)
    val movePointerRightLabel = stringResource(R.string.console_move_pointer_right)
    val movePointerUpLabel = stringResource(R.string.console_move_pointer_up)
    val movePointerDownLabel = stringResource(R.string.console_move_pointer_down)
    val clickPointerLabel = stringResource(R.string.console_click_pointer)
    val rightClickPointerLabel = stringResource(R.string.console_right_click_pointer)

    val normalViewNavigationPosition = rememberSaveable { mutableFloatStateOf(1f) }
    val imeViewNavigationPosition = remember { mutableFloatStateOf(1f) }
    LaunchedEffect(keyboardVisible) {
        if (keyboardVisible) imeViewNavigationPosition.floatValue = 1f
    }
    val activeViewNavigationPosition = if (keyboardVisible) {
        imeViewNavigationPosition
    } else {
        normalViewNavigationPosition
    }
    var overlaySize by remember { mutableStateOf(IntSize.Zero) }
    var viewNavigationPanelSize by remember { mutableStateOf(IntSize.Zero) }
    var viewNavigationControlsSize by remember { mutableStateOf(IntSize.Zero) }
    var viewNavigationActionsSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val viewNavigationGapPx = with(density) { VIEW_NAVIGATION_GAP_DP.dp.roundToPx() }
    val viewNavigationTravelPx = (
        overlaySize.height - viewNavigationPanelSize.height
        ).coerceAtLeast(0)
    val viewNavigationTopPx = (
        activeViewNavigationPosition.floatValue * viewNavigationTravelPx
        ).roundToInt().coerceIn(0, viewNavigationTravelPx)
    val controlsTopPx = if (
        viewNavigationTopPx >= viewNavigationControlsSize.height + viewNavigationGapPx
    ) {
        viewNavigationTopPx - viewNavigationControlsSize.height - viewNavigationGapPx
    } else {
        (viewNavigationTopPx + viewNavigationPanelSize.height + viewNavigationGapPx)
            .coerceAtMost((overlaySize.height - viewNavigationControlsSize.height).coerceAtLeast(0))
    }
    val actionsTopPx = if (
        viewNavigationTopPx >= viewNavigationActionsSize.height + viewNavigationGapPx
    ) {
        viewNavigationTopPx - viewNavigationActionsSize.height - viewNavigationGapPx
    } else {
        (viewNavigationTopPx + viewNavigationPanelSize.height + viewNavigationGapPx)
            .coerceAtMost((overlaySize.height - viewNavigationActionsSize.height).coerceAtLeast(0))
    }

    fun toggleQuickZoom() {
        // Only clear controls docked at an edge. A floating pad should never pull the frame around.
        val controlsHeight = if (viewControlsVisible) viewNavigationControlsSize.height else viewNavigationActionsSize.height
        val inset = (viewNavigationPanelSize.height + controlsHeight + 2 * viewNavigationGapPx).toFloat()
        val next = transformState.value.toggleQuickZoom(
            topInset = if (viewNavigationTopPx == 0) inset else 0f,
            bottomInset = if (viewNavigationTopPx == viewNavigationTravelPx) inset else 0f,
        )
        zoomMotion = QuickZoomMotion(displayedView(), next)
        setView(next)
    }

    Box(
        modifier = modifier
            .background(consoleColors.canvas)
            .onSizeChanged { overlaySize = it },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("remote-preview")
                .onSizeChanged { size ->
                    localSize = size
                    if (size.width > 0 && size.height > 0) {
                        var resized = transformState.value.withViewportPreservingCenter(
                            size.toViewportSize(),
                            keyboardVisible = keyboardVisible || imeInsets.getBottom(density) > 0,
                        )
                        if (keyboardVisible && keyboardFramingActive) {
                            lastDirectAnchor?.let { anchor ->
                                resized = resized.revealVertically(anchor)
                            }
                        }
                        transformState.value = resized
                        onZoomChanged(resized.zoom)
                        onViewportScaleChanged(resized.scaleMode, resized.contentScale)
                    }
                },
        ) {
            if (localSize.width > 0 && localSize.height > 0) {
                key(videoSurfaceGeneration) {
                    AndroidView(
                            factory = { context ->
                                BackendTextureView(
                                    context = context,
                                    videoSurface = videoSurface,
                                    remoteWidth = remoteWidth,
                                    remoteHeight = remoteHeight,
                                )
                            },
                        update = {
                            it.videoSurface = videoSurface
                            it.updateRemoteDimensions(remoteWidth, remoteHeight)
                            it.updateContentTransform(displayedView().contentRect, localSize)
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Keep the video surface attached while input is unavailable.
            if (inputEnabled) {
                var indicatorBounds by remember { mutableStateOf(Rect.Zero) }
                val touchInput = if (minimalTrackpadIndicator != null) {
                    val haptics = LocalHapticFeedback.current
                    Modifier.pointerInput(inputGeneration, remoteWidth, remoteHeight, input, videoSurfaceGeneration) {
                        detectMinimalTrackpadGestures(
                            onMove = { x, y -> input.moveRelative(x, y) },
                            onHold = { position, button ->
                                // Slides are relative, but a hold targets the visible video under the fingers.
                                if (position !in indicatorBounds && clickAt(position, button)) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            },
                            onTransform = { focus, pan, zoom ->
                                val view = displayedView()
                                val scaled = if (zoom == 1f) view else view.zoomBy(zoom, FloatPoint(focus.x, focus.y))
                                setView(scaled.panBy(FloatPoint(pan.x, pan.y)))
                            },
                        )
                    }
                } else Modifier
                    .pointerInput(
                        inputGeneration,
                        pointerMode,
                        remoteWidth,
                        remoteHeight,
                        normalizedScrollSensitivity,
                        desktopTouch != Modifier,
                    ) {
                        val scroll = RemoteScrollAccumulator(SCROLL_STEP_DP.dp.toPx(), normalizedScrollSensitivity)
                        detectTwoFingerTransformGestures(
                            observeDesktop = desktopTouch != Modifier,
                            onStart = {
                                scroll.reset()
                                input.releaseAllInput()
                            },
                            onTransform = { _, pan, _ ->
                                val steps = scroll.add(pan.x, pan.y)
                                if (steps.horizontal != 0) input.scrollHorizontal(steps.horizontal)
                                if (steps.vertical != 0) input.scrollWheel(steps.vertical)
                            },
                        )
                    }
                    .pointerInput(inputGeneration, pointerMode, remoteWidth, remoteHeight, input, videoSurfaceGeneration) {
                        // The host decides whether consecutive clicks are a double click. Waiting
                        // here adds latency and would send both presses to the second position.
                        detectTapGestures(
                            onTap = { offset ->
                                if (pointerMode == PointerMode.Direct) clickAt(offset, MouseButton.Left)
                                else clickCurrentCursor(MouseButton.Left)
                            },
                            onLongPress = { offset ->
                                if (pointerMode == PointerMode.Direct) clickAt(offset, MouseButton.Right)
                                else clickCurrentCursor(MouseButton.Right)
                            },
                        )
                    }
                    .pointerInput(inputGeneration, pointerMode, remoteWidth, remoteHeight, input, videoSurfaceGeneration) {
                        val motion = RelativeMotionAccumulator()
                        var directDragActive = false
                        fun finishDrag() {
                            if (directDragActive) {
                                directDragActive = false
                                input.mouseButton(MouseButton.Left, false)
                            }
                            motion.reset()
                        }
                        try {
                            detectDragGestures(
                                orientationLock = null,
                                onDragStart = { down, _, _ ->
                                    if (pointerMode == PointerMode.Direct) {
                                        directTarget(down.position)?.let { hid ->
                                            directDragActive = true
                                            input.pressAbsolute(hid.x, hid.y, MouseButton.Left)
                                        }
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    when (pointerMode) {
                                        PointerMode.Direct -> if (directDragActive) {
                                            directTarget(change.position)?.let { hid ->
                                                input.moveAbsolute(hid.x, hid.y, setOf(MouseButton.Left))
                                            }
                                        }
                                        PointerMode.Trackpad, PointerMode.Captured ->
                                            motion.add(dragAmount.x, dragAmount.y).forEach { delta ->
                                                input.moveRelative(delta.x, delta.y)
                                            }
                                    }
                                },
                                onDragEnd = { finishDrag() },
                                onDragCancel = { finishDrag() },
                            )
                        } finally {
                            finishDrag()
                        }
                    }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("remote-input-layer")
                        .then(desktopTouch)
                        .semantics {
                            contentDescription = remotePointerDescription
                            customActions = listOf(
                                CustomAccessibilityAction(movePointerLeftLabel) {
                                    movePointerForAccessibility(-ACCESSIBILITY_POINTER_STEP, 0)
                                },
                                CustomAccessibilityAction(movePointerRightLabel) {
                                    movePointerForAccessibility(ACCESSIBILITY_POINTER_STEP, 0)
                                },
                                CustomAccessibilityAction(movePointerUpLabel) {
                                    movePointerForAccessibility(0, -ACCESSIBILITY_POINTER_STEP)
                                },
                                CustomAccessibilityAction(movePointerDownLabel) {
                                    movePointerForAccessibility(0, ACCESSIBILITY_POINTER_STEP)
                                },
                                CustomAccessibilityAction(clickPointerLabel) {
                                    clickPointerForAccessibility(MouseButton.Left)
                                },
                                CustomAccessibilityAction(rightClickPointerLabel) {
                                    clickPointerForAccessibility(MouseButton.Right)
                                },
                            )
                        }
                        .then(if (minimalTrackpadIndicator != null) touchInput else Modifier),
                ) {
                    // Touch slides can start on the indicator. Keep hardware mouse routing behind
                    // it so clicking Stop with a mouse can never click the remote computer.
                    Box(Modifier.matchParentSize()
                        .pointerInput(
                            input,
                            inputGeneration,
                            pointerMode,
                            remoteWidth,
                            remoteHeight,
                            normalizedScrollSensitivity,
                        ) {
                            val router = ExternalPointerInputRouter(
                                mode = when (pointerMode) {
                                    PointerMode.Direct -> ExternalPointerRoutingMode.Absolute
                                    PointerMode.Trackpad,
                                    PointerMode.Captured,
                                    -> ExternalPointerRoutingMode.Relative
                                },
                                scrollSensitivity = normalizedScrollSensitivity,
                                mapAbsolutePosition = { position ->
                                    displayedView().screenToRemote(
                                        FloatPoint(position.x, position.y),
                                    )?.toHidAbsolute(remoteWidth, remoteHeight)?.let { hid ->
                                        ExternalAbsolutePosition(hid.x, hid.y)
                                    }
                                },
                            )
                            routeExternalMouseInput(router) { command ->
                                command.dispatchTo(input)
                            }
                        }
                        .then(if (minimalTrackpadIndicator == null) touchInput else Modifier),
                    )
                    if (minimalTrackpadIndicator != null) {
                        Box(
                            Modifier.align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                                .onGloballyPositioned { indicatorBounds = it.boundsInParent() },
                        ) {
                            minimalTrackpadIndicator()
                        }
                    }
                }
            }

            if (inputEnabled) pointerCaptureController?.let { controller ->
                PointerCaptureHost(
                    controller = controller,
                    input = input,
                    scrollSensitivity = normalizedScrollSensitivity,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .width(1.dp)
                        .height(1.dp),
                )
            }
        }

        if (viewNavigationVisible) {
            if (viewNavMinimized) {
                val expandLabel = stringResource(R.string.console_expand_quick_actions)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset {
                            IntOffset(
                                viewNavMinOffsetX.roundToInt(),
                                viewNavigationTopPx + viewNavMinOffsetY.roundToInt(),
                            )
                        }
                        .zIndex(2f)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                viewNavMinOffsetX += dragAmount.x
                                viewNavMinOffsetY += dragAmount.y
                            }
                        },
                ) {
                    FilledTonalIconButton(
                        onClick = { viewNavMinimized = false },
                        modifier = Modifier.semantics { contentDescription = expandLabel },
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset { IntOffset(0, viewNavigationTopPx) }
                        .widthIn(max = VIEW_NAVIGATION_MAX_WIDTH_DP.dp)
                        .fillMaxWidth()
                        .zIndex(2f),
                ) {
                    ViewNavigationPad(
                        inputGeneration = inputGeneration,
                        contentScale = transform.contentScale,
                        scaleMode = transform.scaleMode,
                        remoteWidth = remoteWidth,
                        remoteHeight = remoteHeight,
                        positionFraction = activeViewNavigationPosition.floatValue,
                        controlsVisible = viewControlsVisible,
                        onToggleControls = { viewControlsVisible = !viewControlsVisible },
                        onMinimize = { viewNavMinimized = true },
                        onMoveBy = { deltaY ->
                            if (viewNavigationTravelPx > 0) {
                                activeViewNavigationPosition.floatValue = (
                                    activeViewNavigationPosition.floatValue +
                                        deltaY / viewNavigationTravelPx.toFloat()
                                    ).coerceIn(0f, 1f)
                            }
                        },
                        onMoveTo = { position ->
                            activeViewNavigationPosition.floatValue = position.coerceIn(0f, 1f)
                        },
                        onCyclePosition = {
                            activeViewNavigationPosition.floatValue = nextViewNavigationPosition(
                                activeViewNavigationPosition.floatValue,
                            )
                        },
                        input = input,
                        scrollSensitivity = normalizedScrollSensitivity,
                        onPan = { delta -> panView(delta) },
                        onZoom = { multiplier -> zoomView(multiplier) },
                        quickZoomReturnsToFit = transform.quickZoomReturnsToFit,
                        onQuickZoom = { toggleQuickZoom() },
                        showInstructions = showPanBarInstructions,
                        signal = navigationSignal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("view-navigation-panel")
                            .onSizeChanged { viewNavigationPanelSize = it },
                    )
                }
            }
        }
        if (viewNavigationVisible && !viewNavMinimized && !viewControlsVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, actionsTopPx) }
                    .widthIn(max = VIEW_NAVIGATION_MAX_WIDTH_DP.dp)
                    .fillMaxWidth()
                    .zIndex(4f)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .onSizeChanged { viewNavigationActionsSize = it }
                        .testTag("view-navigation-actions"),
                ) {
                    navigationActions()
                }
            }
        }
        if (viewNavigationVisible && !viewNavMinimized && viewControlsVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, controlsTopPx) }
                    .widthIn(max = VIEW_NAVIGATION_MAX_WIDTH_DP.dp)
                    .fillMaxWidth()
                    .zIndex(3f),
            ) {
                ViewNavigationControls(
                    extraAction = expandedNavigationAction,
                    onPan = { delta -> panView(delta) },
                    onZoom = { multiplier -> zoomView(multiplier) },
                    onFit = { fitView() },
                    onActualSize = { actualSizeView() },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .onSizeChanged { viewNavigationControlsSize = it },
                )
            }
        }
    }
}

@Composable
private fun <T> rememberReferentiallyUpdatedState(newValue: T): MutableState<T> =
    remember { mutableStateOf(newValue, referentialEqualityPolicy()) }.also { state ->
        state.value = newValue
    }

private fun viewportTransformStateSaver(
    remoteWidth: Int,
    remoteHeight: Int,
): Saver<MutableState<ViewportTransform>, FloatArray> = Saver(
    save = { state ->
        floatArrayOf(
            state.value.scaleMode.ordinal.toFloat(),
            state.value.customScale,
            state.value.pan.x,
            state.value.pan.y,
            state.value.viewport.width,
            state.value.viewport.height,
            state.value.quickZoomPercent.toFloat(),
            state.value.keyboardScale ?: 0f,
        )
    },
    restore = { values ->
        val currentFormat = values.size >= VIEWPORT_SAVER_VALUE_COUNT
        val viewportOffset = if (currentFormat) 4 else 3
        val savedViewport = FloatSize(
            values.getOrElse(viewportOffset) { 0f }.positiveFiniteOrZero(),
            values.getOrElse(viewportOffset + 1) { 0f }.positiveFiniteOrZero(),
        )
        val fitted = ViewportTransform.fit(
            remoteWidth = remoteWidth,
            remoteHeight = remoteHeight,
            viewport = savedViewport,
        )
        val restored = if (currentFormat) {
            fitted.copy(
                scaleMode = ViewportScaleMode.entries.getOrElse(
                    values.getOrElse(0) { 0f }.finiteOrZero().toInt(),
                ) { ViewportScaleMode.Fit },
                customScale = values.getOrElse(1) { fitted.fitScale }
                    .takeIf { it.isFinite() && it > 0f }
                    ?: fitted.fitScale,
                keyboardScale = values.getOrNull(7)?.takeIf { it.isFinite() && it > 0f },
                quickZoomPercent = values.getOrNull(6)?.toInt() ?: DEFAULT_QUICK_ZOOM_PERCENT,
                pan = FloatPoint(
                    values.getOrElse(2) { 0f }.finiteOrZero(),
                    values.getOrElse(3) { 0f }.finiteOrZero(),
                ),
            )
        } else {
            // Migrate the old fit-relative zoom save shape to an absolute custom scale.
            val legacyZoom = values.getOrElse(0) { 1f }
                .takeIf { it.isFinite() && it > 0f }
                ?: 1f
            fitted.copy(
                scaleMode = if (legacyZoom == 1f) {
                    ViewportScaleMode.Fit
                } else {
                    ViewportScaleMode.Custom
                },
                customScale = fitted.fitScale * legacyZoom,
                pan = FloatPoint(
                    values.getOrElse(1) { 0f }.finiteOrZero(),
                    values.getOrElse(2) { 0f }.finiteOrZero(),
                ),
            )
        }
        mutableStateOf(restored.withViewport(savedViewport))
    },
)

private fun Float.finiteOrZero(): Float = takeIf(Float::isFinite) ?: 0f

private fun Float.positiveFiniteOrZero(): Float = takeIf { isFinite() && this > 0f } ?: 0f

@Composable
private fun ViewNavigationPad(
    inputGeneration: Long,
    contentScale: Float,
    scaleMode: ViewportScaleMode,
    remoteWidth: Int,
    remoteHeight: Int,
    positionFraction: Float,
    controlsVisible: Boolean,
    onToggleControls: () -> Unit,
    onMinimize: () -> Unit,
    onMoveBy: (Float) -> Unit,
    onMoveTo: (Float) -> Unit,
    onCyclePosition: () -> Unit,
    input: RemoteInputSink,
    scrollSensitivity: Float,
    onPan: (FloatPoint) -> Unit,
    onZoom: (Float) -> Unit,
    quickZoomReturnsToFit: Boolean,
    onQuickZoom: () -> Unit,
    showInstructions: Boolean,
    signal: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val cyclePositionLabel = stringResource(R.string.console_cycle_view_pad_position)
    val movePadDescription = stringResource(R.string.console_move_view_pad)
    val movePadUpLabel = stringResource(R.string.console_move_view_pad_up)
    val movePadDownLabel = stringResource(R.string.console_move_view_pad_down)
    val movePadTopLabel = stringResource(R.string.console_move_view_pad_top)
    val movePadBottomLabel = stringResource(R.string.console_move_view_pad_bottom)
    val positionDescription = viewNavigationPositionDescription(positionFraction)
    val panZoomDescription = stringResource(R.string.console_pan_zoom_view)
    val doubleTapSlop = ViewConfiguration.get(LocalContext.current).scaledDoubleTapSlop.toFloat()
    val zoomDescription = when (scaleMode) {
        ViewportScaleMode.Fit -> stringResource(R.string.console_view_scale_fit)
        ViewportScaleMode.ActualSize -> stringResource(R.string.console_view_scale_actual_size)
        ViewportScaleMode.QuickZoom, ViewportScaleMode.Custom -> stringResource(
            R.string.console_view_scale_custom,
            stringResource(R.string.console_multiplier_format, contentScale),
        )
    }
    val toggleControlsDescription = stringResource(
        if (controlsVisible) {
            R.string.console_hide_view_controls
        } else {
            R.string.console_show_view_controls
        },
    )
    // Local function references can compare structurally equal even when they capture a replaced
    // viewport state. Keep gesture callbacks current by identity so dimension changes cannot leave
    // this long-lived pointer handler mutating a detached transform.
    val currentOnPan by rememberReferentiallyUpdatedState(onPan)
    val currentOnZoom by rememberReferentiallyUpdatedState(onZoom)
    val currentOnQuickZoom by rememberReferentiallyUpdatedState(onQuickZoom)
    val quickZoomLabel = stringResource(
        if (quickZoomReturnsToFit) R.string.console_fit_remote_view else R.string.console_quick_zoom_action,
    )
    val currentPositionFraction by rememberUpdatedState(positionFraction)
    val currentOnMoveBy by rememberUpdatedState(onMoveBy)
    val currentOnMoveTo by rememberUpdatedState(onMoveTo)
    val currentOnCyclePosition by rememberUpdatedState(onCyclePosition)
    val moveHandleDragState = rememberDraggableState { delta -> currentOnMoveBy(delta) }

    fun moveToForAccessibility(target: Float): Boolean {
        val clampedTarget = target.coerceIn(0f, 1f)
        if (clampedTarget == currentPositionFraction) return false
        currentOnMoveTo(clampedTarget)
        return true
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("view-navigation-content"),
                color = Color.Transparent,
                contentColor = consoleColors.onSurface,
                tonalElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .height(56.dp)
                        .then(
                            if (signal != null) Modifier.microphoneGlass()
                            else Modifier.background(consoleColors.controlSurfaceElevated, CircleShape)
                                .border(1.dp, consoleColors.outline, CircleShape),
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .fillMaxHeight()
                            .testTag("view-navigation-move-handle")
                            .clickable(
                                onClickLabel = cyclePositionLabel,
                                role = Role.Button,
                                onClick = currentOnCyclePosition,
                            )
                            .draggable(
                                state = moveHandleDragState,
                                orientation = Orientation.Vertical,
                            )
                            .semantics {
                                contentDescription = movePadDescription
                                stateDescription = positionDescription
                                customActions = listOf(
                                    CustomAccessibilityAction(movePadUpLabel) {
                                        moveToForAccessibility(
                                            currentPositionFraction - VIEW_NAVIGATION_ACCESSIBILITY_STEP,
                                        )
                                    },
                                    CustomAccessibilityAction(movePadDownLabel) {
                                        moveToForAccessibility(
                                            currentPositionFraction + VIEW_NAVIGATION_ACCESSIBILITY_STEP,
                                        )
                                    },
                                    CustomAccessibilityAction(movePadTopLabel) {
                                        moveToForAccessibility(0f)
                                    },
                                    CustomAccessibilityAction(movePadBottomLabel) {
                                        moveToForAccessibility(1f)
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.DragHandle,
                            contentDescription = null,
                            tint = consoleColors.onSurfaceMuted,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("view-navigation-pad")
                            .semantics {
                                contentDescription = panZoomDescription
                                stateDescription = zoomDescription
                                onClick(quickZoomLabel) {
                                    currentOnQuickZoom()
                                    true
                                }
                            }
                            .pointerInput(inputGeneration, remoteWidth, remoteHeight, doubleTapSlop) {
                                detectPanBarDoubleTap(doubleTapSlop) { currentOnQuickZoom() }
                            }
                            .pointerInput(inputGeneration, remoteWidth, remoteHeight) {
                                detectTransformGestures { _, pan, zoomChange, _ ->
                                    if (zoomChange.isFinite() && zoomChange > 0f && zoomChange != 1f) {
                                        currentOnZoom(zoomChange)
                                    }
                                    if (pan != Offset.Zero && pan.x.isFinite() && pan.y.isFinite()) {
                                        currentOnPan(FloatPoint(pan.x, pan.y))
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            signal != null -> signal()
                            showInstructions -> PanZoomHint(quickZoomReturnsToFit)
                            else -> PanBarGrip(quickZoomReturnsToFit)
                        }
                    }
                    IconButton(
                        onClick = onMinimize,
                        modifier = Modifier.testTag("view-navigation-minimize"),
                    ) {
                        Icon(
                            Icons.Default.VisibilityOff,
                            contentDescription = stringResource(R.string.console_minimize_quick_actions),
                        )
                    }
                    IconButton(
                        onClick = onToggleControls,
                        modifier = Modifier.semantics {
                            contentDescription = toggleControlsDescription
                        },
                    ) {
                        Icon(
                            if (controlsVisible) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                        )
                    }
                    RemoteScrollPad(
                        inputGeneration = inputGeneration,
                        input = input,
                        sensitivity = scrollSensitivity,
                        modifier = Modifier
                            .width(REMOTE_SCROLL_PAD_WIDTH_DP.dp)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

private class QuickZoomMotion(private val start: ViewportTransform, val target: ViewportTransform) {
    val fraction = Animatable(0f)

    fun frame(): ViewportTransform {
        val progress = fraction.value
        if (progress >= 1f) return target
        fun interpolate(a: Float, b: Float) = a + (b - a) * progress
        return target.copy(
            scaleMode = ViewportScaleMode.Custom,
            customScale = interpolate(start.contentScale, target.contentScale),
            pan = FloatPoint(interpolate(start.pan.x, target.pan.x), interpolate(start.pan.y, target.pan.y)),
        )
    }
}

private data class BarTap(val time: Long, val position: Offset, val type: PointerType)

/** Observe the completed taps without consuming any movement that belongs to pan or pinch. */
private suspend fun PointerInputScope.detectPanBarDoubleTap(
    doubleTapSlop: Float,
    onDoubleTap: () -> Unit,
) {
    var previous: BarTap? = null
    awaitEachGesture {
        val first = previous
        previous = null
        val down = awaitFirstDown()
        while (true) {
            // Any second finger, consumed movement, drag or long press breaks the pair.
            val change = awaitPointerEvent(PointerEventPass.Final).changes.singleOrNull()
                ?: return@awaitEachGesture
            if (
                change.isConsumed || change.id != down.id ||
                (change.position - down.position).getDistance() > viewConfiguration.touchSlop ||
                change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis
            ) return@awaitEachGesture
            if (change.pressed) continue
            if (
                first != null && first.type == down.type &&
                down.uptimeMillis - first.time in
                    viewConfiguration.doubleTapMinTimeMillis..viewConfiguration.doubleTapTimeoutMillis &&
                (down.position - first.position).getDistance() <= doubleTapSlop
            ) {
                onDoubleTap()
            } else {
                previous = BarTap(change.uptimeMillis, change.position, change.type)
            }
            break
        }
    }
}

@Composable
private fun PanBarGrip(returnsToFit: Boolean) {
    val colors = LocalConsoleColorScheme.current
    val progress by animateFloatAsState(
        targetValue = if (returnsToFit) 1f else 0f,
        animationSpec = tween(180),
        label = "pan bar zoom",
    )
    Canvas(Modifier.width(72.dp).height(20.dp)) {
        val color = lerp(colors.onSurfaceMuted, colors.active, progress)
        val step = 6.dp.toPx()
        val spacing = (step + 2.dp.toPx() * progress).coerceAtMost(size.width / 9f)
        for (column in -4..4) {
            for (row in -1..1) {
                drawCircle(
                    color = color,
                    alpha = 0.65f + 0.25f * progress - 0.025f * column * column,
                    radius = 1.25.dp.toPx(),
                    center = center + Offset(column * spacing, row * step),
                )
            }
        }
    }
}

@Composable
private fun PanZoomHint(returnsToFit: Boolean) {
    val colors = LocalConsoleColorScheme.current
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val scale = LocalDensity.current.fontScale
        val textWidth = maxWidth.value / scale
        if (textWidth < 80 || scale > 1.6f) {
            Icon(
                if (returnsToFit) Icons.Default.ZoomOut else Icons.Default.ZoomIn,
                contentDescription = null,
                tint = colors.onSurfaceMuted,
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(
                        if (returnsToFit) R.string.console_double_tap_fit else R.string.console_double_tap_zoom,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    color = colors.onSurface,
                )
                if (textWidth >= 138 && scale <= 1.45f) {
                    Text(
                        stringResource(R.string.console_pan_zoom_hint),
                        style = if (textWidth >= 164) MaterialTheme.typography.labelMedium
                            else MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceMuted,
                    )
                }
            }
        }
    }
}

@Composable
internal fun RemoteScrollPad(
    inputGeneration: Long,
    input: RemoteInputSink,
    sensitivity: Float,
    modifier: Modifier = Modifier,
) {
    val consoleColors = LocalConsoleColorScheme.current
    val normalizedSensitivity = normalizeScrollSensitivity(sensitivity)
    val scrollDescription = stringResource(R.string.console_scroll_remote)
    val sensitivityDescription = stringResource(
        R.string.console_sensitivity_state,
        stringResource(R.string.console_multiplier_format, normalizedSensitivity),
    )
    val scrollUpLabel = stringResource(R.string.console_scroll_remote_up)
    val scrollDownLabel = stringResource(R.string.console_scroll_remote_down)
    val scrollLeftLabel = stringResource(R.string.console_scroll_remote_left)
    val scrollRightLabel = stringResource(R.string.console_scroll_remote_right)
    val stick = remember { ScrollJoystick() }
    val stepPixels = with(LocalDensity.current) { REMOTE_SCROLL_STEP_DP.dp.toPx() }
    val haptics = LocalHapticFeedback.current
    val currentInput by rememberUpdatedState(input)

    Surface(
        modifier = modifier
            .testTag("remote-scroll-pad")
            .onGloballyPositioned { stick.coordinates = it }
            .semantics {
                contentDescription = scrollDescription
                stateDescription = sensitivityDescription
                customActions = listOf(
                    CustomAccessibilityAction(scrollUpLabel) {
                        currentInput.scrollWheel(1)
                        true
                    },
                    CustomAccessibilityAction(scrollDownLabel) {
                        currentInput.scrollWheel(-1)
                        true
                    },
                    CustomAccessibilityAction(scrollLeftLabel) {
                        currentInput.scrollHorizontal(1)
                        true
                    },
                    CustomAccessibilityAction(scrollRightLabel) {
                        currentInput.scrollHorizontal(-1)
                        true
                    },
                )
            }
            .pointerInput(inputGeneration, currentInput, normalizedSensitivity, stepPixels) {
                detectScrollPadGestures(input, stepPixels, normalizedSensitivity, stick) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            },
        shape = CircleShape,
        color = consoleColors.controlSurface,
        contentColor = consoleColors.active,
        border = BorderStroke(1.dp, consoleColors.outline),
        tonalElevation = 0.dp,
    ) {
        ScrollJoystickIndicator(stick)
    }
}

private suspend fun PointerInputScope.detectScrollPadGestures(
    input: RemoteInputSink,
    stepPixels: Float,
    sensitivity: Float,
    stick: ScrollJoystick,
    onLongPress: () -> Unit,
) = coroutineScope {
    val holdMillis = viewConfiguration.longPressTimeoutMillis
    val slop = viewConfiguration.touchSlop
    awaitEachGesture {
        val down = awaitFirstDown()
        val (upTravel, downTravel) = stick.travel(down.position.y, 64.dp.toPx(), 4.dp.toPx())
        var delta = Offset.Zero
        var repeatJob: Job? = null
        val feedback = launch {
            delay(holdMillis)
            stick.pull = 0f
            onLongPress()
        }
        try {
            var change = awaitTouchSlopOrCancellation(down.id) { pointer, overSlop ->
                pointer.consume()
                delta = overSlop
            } ?: return@awaitEachGesture
            feedback.cancel()
            if (change.id != down.id || currentEvent.changes.size != 1) return@awaitEachGesture

            // Lock the mode once. A slow swipe cannot turn into a held gesture mid-drag.
            val offset = change.position - down.position
            val held = stick.pull != null || change.uptimeMillis - down.uptimeMillis >= holdMillis
            val sustained = held && abs(offset.x) < abs(offset.y) * SCROLL_AXIS_DOMINANCE_RATIO
            stick.pull = if (sustained) 0f else null
            val accumulator = RemoteScrollAccumulator(stepPixels, sensitivity)
            while (true) {
                if (sustained) {
                    val dy = change.position.y - down.position.y
                    val previous = stick.pull ?: 0f
                    val pull = joystickPull(dy, previous, slop, if (dy < 0f) upTravel else downTravel)
                    stick.pull = pull
                    if (pull.sign != previous.sign) {
                        repeatJob?.cancel()
                        stick.phase = 0f
                        repeatJob = if (pull == 0f) null else repeatScroll(input, stick, sensitivity)
                    }
                } else {
                    val steps = accumulator.add(delta.x, delta.y)
                    if (steps.horizontal != 0) input.scrollHorizontal(steps.horizontal)
                    if (steps.vertical != 0) input.scrollWheel(steps.vertical)
                }
                change = awaitPointerEvent().changes.singleOrNull() ?: break
                if (change.id != down.id || change.isConsumed || !change.pressed) break
                delta = change.position - change.previousPosition
                change.consume()
            }
        } finally {
            feedback.cancel()
            repeatJob?.cancel()
            stick.pull = null
            stick.phase = 0f
        }
    }
}

private fun CoroutineScope.repeatScroll(input: RemoteInputSink, stick: ScrollJoystick, sensitivity: Float): Job {
    val direction = if (requireNotNull(stick.pull) < 0f) 1 else -1
    input.scrollWheel(direction)
    return launch {
        // Integrate the live speed so adjusting the stick never restarts the repeat delay.
        var last = withFrameNanos { it }
        var pending = 0f
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - last).coerceAtMost(64_000_000L) / 1_000_000_000f
            last = now
            val speed = joystickStepsPerSecond(stick.pull ?: break, sensitivity)
            stick.phase = (stick.phase + dt * (1f + speed / 10f)) % 1f
            pending += speed * dt
            if (pending >= 1f) {
                input.scrollWheel(direction)
                // Discard whole missed ticks after a stalled frame, retaining fractional travel.
                pending %= 1f
            }
        }
    }
}

@Suppress("DEPRECATION") // These arrows describe physical pan direction and must not mirror in RTL.
@Composable
private fun ViewNavigationControls(
    extraAction: @Composable () -> Unit,
    onPan: (FloatPoint) -> Unit,
    onZoom: (Float) -> Unit,
    onFit: () -> Unit,
    onActualSize: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val consoleColors = LocalConsoleColorScheme.current
    Surface(
        modifier = modifier.testTag("view-navigation-controls"),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, consoleColors.outline),
        color = consoleColors.controlSurfaceElevated,
        contentColor = consoleColors.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Two balanced rows at phone width. Zoom and pan are local controls.
            // Keep the remote keys together in the row closest to the gesture pad.
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                NavigationButton(
                    stringResource(R.string.console_pan_view_left),
                    Icons.Default.KeyboardArrowLeft,
                ) {
                    onPan(FloatPoint(VIEW_PAN_STEP_PIXELS, 0f))
                }
                NavigationButton(
                    stringResource(R.string.console_pan_view_up),
                    Icons.Default.KeyboardArrowUp,
                ) {
                    onPan(FloatPoint(0f, VIEW_PAN_STEP_PIXELS))
                }
                NavigationButton(
                    stringResource(R.string.console_pan_view_down),
                    Icons.Default.KeyboardArrowDown,
                ) {
                    onPan(FloatPoint(0f, -VIEW_PAN_STEP_PIXELS))
                }
                NavigationButton(
                    stringResource(R.string.console_pan_view_right),
                    Icons.Default.KeyboardArrowRight,
                ) {
                    onPan(FloatPoint(-VIEW_PAN_STEP_PIXELS, 0f))
                }
                NavigationButton(
                    stringResource(R.string.console_zoom_out),
                    Icons.Default.ZoomOut,
                ) { onZoom(0.8f) }
                NavigationButton(
                    stringResource(R.string.console_zoom_in),
                    Icons.Default.ZoomIn,
                ) { onZoom(1.25f) }
            }
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                extraAction()
                ViewportModeButton(
                    label = stringResource(R.string.console_fit_remote_view),
                    visibleLabel = stringResource(R.string.console_view_fit_label),
                    testTag = "viewport-fit",
                    onClick = onFit,
                )
                ViewportModeButton(
                    label = stringResource(R.string.console_actual_size_remote_view),
                    visibleLabel = stringResource(R.string.console_view_actual_size_label),
                    testTag = "viewport-actual-size",
                    onClick = onActualSize,
                )
            }
        }
    }
}

@Composable
private fun ViewportModeButton(
    label: String,
    visibleLabel: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val consoleColors = LocalConsoleColorScheme.current
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = consoleColors.active,
            disabledContentColor = consoleColors.onSurfaceMuted,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .size(52.dp, 48.dp)
            .testTag(testTag)
            .semantics { contentDescription = label },
    ) {
        Text(visibleLabel, maxLines = 1)
    }
}

@Composable
private fun NavigationButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
    ) {
        Icon(icon, contentDescription = null)
    }
}

private suspend fun PointerInputScope.detectTwoFingerTransformGestures(
    observeDesktop: Boolean,
    onStart: () -> Unit,
    onTransform: (centroid: Offset, pan: Offset, zoom: Float) -> Unit,
) {
    awaitEachGesture {
        // Desktop gestures are observed by the parent before the tap and drag detectors.
        val pass = if (observeDesktop) PointerEventPass.Initial else PointerEventPass.Main
        awaitFirstDown(requireUnconsumed = false, pass = pass)
        var transforming = false
        var previousCentroid = Offset.Zero
        var previousDistance = 0f
        var anyPressed: Boolean
        do {
            val event = awaitPointerEvent(pass)
            if (observeDesktop && event.changes.any { it.isConsumed }) return@awaitEachGesture
            val pressed = event.changes.filter { it.pressed }
            anyPressed = pressed.isNotEmpty()
            if (pressed.size >= 2) {
                val first = pressed[0].position
                val second = pressed[1].position
                val centroid = Offset((first.x + second.x) / 2f, (first.y + second.y) / 2f)
                val distance = hypot(first.x - second.x, first.y - second.y)
                if (!transforming) {
                    transforming = true
                    previousCentroid = centroid
                    previousDistance = distance
                    onStart()
                } else {
                    val zoom = if (previousDistance > 0.5f) distance / previousDistance else 1f
                    onTransform(centroid, centroid - previousCentroid, zoom)
                    previousCentroid = centroid
                    previousDistance = distance
                }
                pressed.forEach { it.consume() }
            }
        } while (anyPressed)
    }
}

@SuppressLint("ViewConstructor")
private class BackendTextureView(
    context: Context,
    videoSurface: VideoSurfaceSink,
    remoteWidth: Int,
    remoteHeight: Int,
) : TextureView(context), TextureView.SurfaceTextureListener {
    var videoSurface: VideoSurfaceSink = videoSurface
    private var outputSurface: Surface? = null
    private val contentTransform = Matrix()
    private var transformedRect: FloatRect? = null
    private var transformedViewport = IntSize.Zero
    private var remoteWidth = remoteWidth.coerceAtLeast(1)
    private var remoteHeight = remoteHeight.coerceAtLeast(1)

    init {
        isOpaque = true
        surfaceTextureListener = this
    }

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        texture.setDefaultBufferSize(remoteWidth, remoteHeight)
        outputSurface = Surface(texture).also {
            videoSurface.attachVideoSurface(it)
        }
    }

    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {
        texture.setDefaultBufferSize(remoteWidth, remoteHeight)
    }

    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        releaseSurface()
        return true
    }

    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit

    fun updateRemoteDimensions(width: Int, height: Int) {
        val normalizedWidth = width.coerceAtLeast(1)
        val normalizedHeight = height.coerceAtLeast(1)
        if (remoteWidth == normalizedWidth && remoteHeight == normalizedHeight) return
        remoteWidth = normalizedWidth
        remoteHeight = normalizedHeight
        surfaceTexture?.setDefaultBufferSize(remoteWidth, remoteHeight)
    }

    fun updateContentTransform(rect: FloatRect, viewport: IntSize) {
        if (viewport.width <= 0 || viewport.height <= 0) return
        if (transformedRect == rect && transformedViewport == viewport) return
        transformedRect = rect
        transformedViewport = viewport
        contentTransform.reset()
        contentTransform.setRectToRect(
            RectF(0f, 0f, viewport.width.toFloat(), viewport.height.toFloat()),
            RectF(rect.left, rect.top, rect.right, rect.bottom),
            Matrix.ScaleToFit.FILL,
        )
        setTransform(contentTransform)
        invalidate()
    }

    override fun onDetachedFromWindow() {
        releaseSurface()
        super.onDetachedFromWindow()
    }

    private fun releaseSurface() {
        outputSurface?.let {
            videoSurface.detachVideoSurface(it)
            it.release()
        }
        outputSurface = null
    }
}

private fun IntSize.toViewportSize(): FloatSize = if (width > 0 && height > 0) {
    FloatSize(width.toFloat(), height.toFloat())
} else {
    FloatSize(1f, 1f)
}

internal data class RemoteScrollSteps(
    val horizontal: Int = 0,
    val vertical: Int = 0,
)

internal class RemoteScrollAccumulator(
    baseStepPixels: Float,
    sensitivity: Float,
) {
    init {
        require(baseStepPixels.isFinite() && baseStepPixels > 0f)
    }

    private val threshold = baseStepPixels / normalizeScrollSensitivity(sensitivity)
    private val axisLockDistance = baseStepPixels * SCROLL_AXIS_LOCK_FRACTION
    private var axis: Axis? = null
    private var remainder = 0f
    private var pendingX = 0f
    private var pendingY = 0f

    fun add(deltaX: Float, deltaY: Float): RemoteScrollSteps {
        if (!deltaX.isFinite() || !deltaY.isFinite()) return RemoteScrollSteps()
        if (axis == null) {
            pendingX += deltaX
            pendingY += deltaY
            val absoluteX = abs(pendingX)
            val absoluteY = abs(pendingY)
            axis = when {
                absoluteX >= axisLockDistance &&
                    absoluteX >= absoluteY * SCROLL_AXIS_DOMINANCE_RATIO -> Axis.Horizontal
                absoluteY >= axisLockDistance &&
                    absoluteY >= absoluteX * SCROLL_AXIS_DOMINANCE_RATIO -> Axis.Vertical
                else -> return RemoteScrollSteps()
            }
            remainder = if (axis == Axis.Horizontal) pendingX else pendingY
            pendingX = 0f
            pendingY = 0f
        } else {
            remainder += if (axis == Axis.Horizontal) deltaX else deltaY
        }
        val fingerSteps = (remainder / threshold).toInt()
        if (fingerSteps == 0) return RemoteScrollSteps()
        remainder -= fingerSteps * threshold
        val remoteSteps = -fingerSteps
        return if (axis == Axis.Horizontal) {
            RemoteScrollSteps(horizontal = remoteSteps)
        } else {
            RemoteScrollSteps(vertical = remoteSteps)
        }
    }

    fun reset() {
        axis = null
        remainder = 0f
        pendingX = 0f
        pendingY = 0f
    }

    private enum class Axis { Horizontal, Vertical }
}

private fun nextViewNavigationPosition(position: Float): Float = when {
    position >= 0.75f -> 0.5f
    position >= 0.25f -> 0f
    else -> 1f
}

@Composable
private fun viewNavigationPositionDescription(position: Float): String = when {
    position <= 0.01f -> stringResource(R.string.console_view_position_top)
    position >= 0.99f -> stringResource(R.string.console_view_position_bottom)
    else -> stringResource(
        R.string.console_view_position_percent,
        (position * 100f).roundToInt(),
    )
}

private const val SCROLL_STEP_DP = 28
private const val REMOTE_SCROLL_STEP_DP = 20
private const val SCROLL_AXIS_LOCK_FRACTION = 0.2f
private const val SCROLL_AXIS_DOMINANCE_RATIO = 1.2f
private const val REMOTE_SCROLL_PAD_WIDTH_DP = 56
private const val VIEW_NAVIGATION_MAX_WIDTH_DP = 840
private const val VIEW_PAN_STEP_PIXELS = 72f
private const val VIEW_NAVIGATION_GAP_DP = 4
private const val VIEW_NAVIGATION_ACCESSIBILITY_STEP = 0.25f
private const val ACCESSIBILITY_POINTER_STEP = 24
private const val INPUT_ANCHOR_MAX_AGE_MILLIS = 15_000L
private const val VIEWPORT_SAVER_VALUE_COUNT = 6
