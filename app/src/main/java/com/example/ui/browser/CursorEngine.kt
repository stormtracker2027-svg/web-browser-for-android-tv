package com.example.ui.browser

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlin.math.hypot

/**
 * Silky-smooth 60fps virtual cursor controller tailored for Android TV D-pads.
 *
 * Key behavior requested by the user:
 * - Stays hidden until a D-pad directional key is used.
 * - Immediately wakes & fades in on first D-pad movement.
 * - Accelerates smoothly with velocity ramp-up and glides gently on release (inertia).
 * - Smoothly auto-scrolls the active WebView when pushed against the top or bottom edges.
 * - Auto-hides cleanly after inactivity (configurable in Settings).
 * - Hides right away if the user taps directly via touchscreen.
 */
@Stable
class CursorController {
    var positionX by mutableFloatStateOf(0f)
        private set
    var positionY by mutableFloatStateOf(0f)
        private set

    var viewportWidth by mutableFloatStateOf(0f)
        private set
    var viewportHeight by mutableFloatStateOf(0f)
        private set

    /** Only becomes true once the user interacts via D-pad (or explicitly summons cursor). */
    var isVisible by mutableStateOf(false)
        private set

    var isMoving by mutableStateOf(false)
        private set

    var clickPulseId by mutableIntStateOf(0)
        private set
    var lastClickPosition by mutableStateOf(Offset.Zero)
        private set

    var lastInteractionMs by mutableLongStateOf(0L)
        private set

    var activeDirX by mutableFloatStateOf(0f)
        private set
    var activeDirY by mutableFloatStateOf(0f)
        private set

    var velocityX by mutableFloatStateOf(0f)
        private set
    var velocityY by mutableFloatStateOf(0f)
        private set

    private var hasInitializedCenter = false
    private var dpadUpHeld = false
    private var dpadDownHeld = false
    private var dpadLeftHeld = false
    private var dpadRightHeld = false

    fun updateViewport(widthPx: Float, heightPx: Float) {
        if (widthPx <= 0f || heightPx <= 0f) return
        viewportWidth = widthPx
        viewportHeight = heightPx
        if (!hasInitializedCenter) {
            positionX = widthPx * 0.5f
            positionY = heightPx * 0.48f
            hasInitializedCenter = true
        } else {
            positionX = positionX.coerceIn(EDGE_PADDING_PX, widthPx - EDGE_PADDING_PX)
            positionY = positionY.coerceIn(EDGE_PADDING_PX, heightPx - EDGE_PADDING_PX)
        }
    }

    /** Wakes the cursor immediately upon any D-pad usage and refreshes the auto-hide timer. */
    fun wakeFromDpad() {
        val now = SystemClock.uptimeMillis()
        lastInteractionMs = now
        if (!isVisible) {
            isVisible = true
        }
    }

    /** Hides cursor cleanly (e.g., when user switches to direct touch or auto-hide fires). */
    fun hide() {
        isVisible = false
        clearDirections()
        velocityX = 0f
        velocityY = 0f
        isMoving = false
    }

    fun setDirection(
        up: Boolean = dpadUpHeld,
        down: Boolean = dpadDownHeld,
        left: Boolean = dpadLeftHeld,
        right: Boolean = dpadRightHeld,
    ) {
        dpadUpHeld = up
        dpadDownHeld = down
        dpadLeftHeld = left
        dpadRightHeld = right

        val rawX = (if (dpadRightHeld) 1f else 0f) - (if (dpadLeftHeld) 1f else 0f)
        val rawY = (if (dpadDownHeld) 1f else 0f) - (if (dpadUpHeld) 1f else 0f)
        val len = hypot(rawX, rawY)
        if (len > 0f) {
            activeDirX = rawX / len
            activeDirY = rawY / len
            wakeFromDpad()
        } else {
            activeDirX = 0f
            activeDirY = 0f
        }
    }

    fun clearDirections() {
        dpadUpHeld = false
        dpadDownHeld = false
        dpadLeftHeld = false
        dpadRightHeld = false
        activeDirX = 0f
        activeDirY = 0f
    }

    /**
     * Advances physics by [dtSeconds] and returns any vertical edge auto-scroll delta (in px).
     */
    fun step(
        dtSeconds: Float,
        speedMultiplier: Float,
        autoHideTimeoutMs: Long,
        onEdgeScrollY: (Int) -> Unit,
    ) {
        val dt = dtSeconds.coerceIn(0f, 0.05f)
        if (viewportWidth <= 0f || viewportHeight <= 0f) return

        val hasInput = activeDirX != 0f || activeDirY != 0f
        if (hasInput) {
            lastInteractionMs = SystemClock.uptimeMillis()
            val maxSpeed = BASE_MAX_SPEED_PX_PER_SEC * speedMultiplier
            val accel = BASE_ACCEL_PX_PER_SEC2 * speedMultiplier
            val targetVx = activeDirX * maxSpeed
            val targetVy = activeDirY * maxSpeed
            val blend = (accel * dt / maxSpeed).coerceIn(0f, 1f)
            velocityX += (targetVx - velocityX) * blend
            velocityY += (targetVy - velocityY) * blend
        } else {
            // Smooth exponential inertia damping when D-pad is released
            val decay = kotlin.math.exp((-FRICTION_COEFF * dt).toDouble()).toFloat()
            velocityX *= decay
            velocityY *= decay
            if (hypot(velocityX, velocityY) < 8f) {
                velocityX = 0f
                velocityY = 0f
            }
        }

        val speedMag = hypot(velocityX, velocityY)
        isMoving = speedMag > 12f

        if (isMoving) {
            positionX = (positionX + velocityX * dt).coerceIn(EDGE_PADDING_PX, viewportWidth - EDGE_PADDING_PX)
            positionY = (positionY + velocityY * dt).coerceIn(EDGE_PADDING_PX, viewportHeight - EDGE_PADDING_PX)

            // Smooth edge auto-scroll when pushing toward top or bottom edge
            val scrollZone = (viewportHeight * 0.13f).coerceAtLeast(72f)
            val scrollStrength = BASE_EDGE_SCROLL_PX_PER_SEC * speedMultiplier
            if (positionY <= scrollZone && activeDirY < 0f) {
                val factor = ((scrollZone - positionY) / scrollZone).coerceIn(0.25f, 1f)
                onEdgeScrollY(-(scrollStrength * factor * dt).toInt())
            } else if (positionY >= viewportHeight - scrollZone && activeDirY > 0f) {
                val factor = ((positionY - (viewportHeight - scrollZone)) / scrollZone).coerceIn(0.25f, 1f)
                onEdgeScrollY((scrollStrength * factor * dt).toInt())
            }
        }

        // Auto-hide smoothly after inactivity if timeout > 0
        if (isVisible && !hasInput && !isMoving && autoHideTimeoutMs > 0L) {
            val elapsed = SystemClock.uptimeMillis() - lastInteractionMs
            if (elapsed >= autoHideTimeoutMs) {
                isVisible = false
            }
        }
    }

    /** Triggers luminous ripple and synthesizes real tap event into the target WebView/View. */
    fun performClick(targetView: View?) {
        wakeFromDpad()
        lastClickPosition = Offset(positionX, positionY)
        clickPulseId++

        if (targetView != null) {
            val downTime = SystemClock.uptimeMillis()
            val downEvent = MotionEvent.obtain(
                downTime,
                downTime,
                MotionEvent.ACTION_DOWN,
                positionX,
                positionY,
                0,
            )
            val upEvent = MotionEvent.obtain(
                downTime,
                downTime + 45L,
                MotionEvent.ACTION_UP,
                positionX,
                positionY,
                0,
            )
            targetView.dispatchTouchEvent(downEvent)
            targetView.dispatchTouchEvent(upEvent)
            downEvent.recycle()
            upEvent.recycle()
        }
    }

    /** Dispatches a hover event so CSS :hover states and tooltips respond as the cursor glides. */
    fun dispatchHover(targetView: View?) {
        if (!isVisible || targetView == null) return
        val now = SystemClock.uptimeMillis()
        val hover = MotionEvent.obtain(
            now,
            now,
            MotionEvent.ACTION_HOVER_MOVE,
            positionX,
            positionY,
            0,
        )
        hover.source = android.view.InputDevice.SOURCE_MOUSE
        targetView.dispatchGenericMotionEvent(hover)
        hover.recycle()
    }

    companion object {
        private const val EDGE_PADDING_PX = 14f
        private const val BASE_MAX_SPEED_PX_PER_SEC = 920f
        private const val BASE_ACCEL_PX_PER_SEC2 = 4400f
        private const val FRICTION_COEFF = 13f
        private const val BASE_EDGE_SCROLL_PX_PER_SEC = 680f
    }
}
