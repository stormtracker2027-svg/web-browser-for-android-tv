package com.example.ui.browser

import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.example.data.model.CursorColorPreset
import com.example.data.model.CursorSize

/**
 * Renders the silky-smooth virtual cursor above the browser viewport.
 * Runs a 60fps physics step loop driven by [withFrameNanos] and only appears
 * once triggered via D-pad input (or explicit remote pad usage).
 */
@Composable
fun VirtualCursorOverlay(
    controller: CursorController,
    speedMultiplier: Float,
    cursorSize: CursorSize,
    colorPreset: CursorColorPreset,
    autoHideTimeoutMs: Long,
    targetWebView: View?,
    onEdgeScrollY: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Smooth fade + spring scale on D-pad wake / auto-hide
    val alpha by animateFloatAsState(
        targetValue = if (controller.isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (controller.isVisible) 150 else 280,
            easing = FastOutSlowInEasing,
        ),
        label = "cursorAlpha",
    )

    val popScale by animateFloatAsState(
        targetValue = if (controller.isVisible) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "cursorPopScale",
    )

    val clickRipple = remember { Animatable(0f) }
    val pulseScale = remember { Animatable(1f) }

    LaunchedEffect(controller.clickPulseId) {
        if (controller.clickPulseId > 0) {
            clickRipple.snapTo(0f)
            pulseScale.snapTo(0.82f)
            pulseScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
            clickRipple.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
        }
    }

    // 60fps physics & auto-hide driver
    LaunchedEffect(controller, speedMultiplier, autoHideTimeoutMs, targetWebView) {
        var lastNanos = 0L
        var hoverFrameCounter = 0
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0f else (frameNanos - lastNanos) / 1_000_000_000f
                lastNanos = frameNanos
                val prevX = controller.positionX
                val prevY = controller.positionY
                controller.step(
                    dtSeconds = dt,
                    speedMultiplier = speedMultiplier,
                    autoHideTimeoutMs = autoHideTimeoutMs,
                    onEdgeScrollY = onEdgeScrollY,
                )
                // Dispatch CSS hover events throttled gently to ~30Hz while moving
                if (controller.isVisible && (prevX != controller.positionX || prevY != controller.positionY)) {
                    hoverFrameCounter++
                    if (hoverFrameCounter % 2 == 0) {
                        controller.dispatchHover(targetWebView)
                    }
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { intSize ->
                val size = intSize.toSize()
                controller.updateViewport(size.width, size.height)
            },
    ) {
        // Click ripple at last click coordinate
        val rippleProgress = clickRipple.value
        if (rippleProgress > 0f && rippleProgress < 1f) {
            val maxRadius = 38.dp.toPx() * cursorSize.scale
            val radius = maxRadius * rippleProgress
            val ringAlpha = (1f - rippleProgress) * 0.8f
            drawCircle(
                color = colorPreset.primary.copy(alpha = ringAlpha),
                radius = radius,
                center = controller.lastClickPosition,
                style = Stroke(width = 2.5.dp.toPx()),
            )
            drawCircle(
                color = colorPreset.glow.copy(alpha = ringAlpha * 0.25f),
                radius = radius * 0.72f,
                center = controller.lastClickPosition,
            )
        }

        if (alpha <= 0.01f) return@Canvas

        val cx = controller.positionX
        val cy = controller.positionY
        val totalScale = cursorSize.scale * popScale * pulseScale.value
        val baseSize = 26.dp.toPx()

        // Soft ambient halo beneath pointer for effortless legibility on any webpage
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colorPreset.glow.copy(alpha = 0.36f * alpha),
                    colorPreset.primary.copy(alpha = 0.14f * alpha),
                    Color.Transparent,
                ),
                center = Offset(cx + 4.dp.toPx(), cy + 6.dp.toPx()),
                radius = 30.dp.toPx() * totalScale,
            ),
            radius = 30.dp.toPx() * totalScale,
            center = Offset(cx + 4.dp.toPx(), cy + 6.dp.toPx()),
        )

        // Sleek folded-silk arrow pointer anchored precisely at hotspot (0, 0)
        translate(left = cx, top = cy) {
            scale(scale = totalScale, pivot = Offset.Zero) {
                val arrowPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(baseSize * 0.18f, baseSize * 0.96f)
                    lineTo(baseSize * 0.44f, baseSize * 0.64f)
                    lineTo(baseSize * 0.86f, baseSize * 0.56f)
                    close()
                }

                // Subtle dark outline so cursor stands out cleanly on pure white pages
                drawPath(
                    path = arrowPath,
                    color = Color(0xFF060911).copy(alpha = 0.82f * alpha),
                    style = Stroke(
                        width = 3.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                // Luminous translucent silk gradient fill
                drawPath(
                    path = arrowPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.98f * alpha),
                            colorPreset.primary.copy(alpha = 0.92f * alpha),
                            colorPreset.glow.copy(alpha = 0.88f * alpha),
                        ),
                        start = Offset.Zero,
                        end = Offset(baseSize * 0.86f, baseSize * 0.96f),
                    ),
                )

                // Crisp white inner rim
                drawPath(
                    path = arrowPath,
                    color = Color.White.copy(alpha = 0.72f * alpha),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                // Pinpoint specular tip dot for pixel-accurate link targeting
                drawCircle(
                    color = colorPreset.primary.copy(alpha = 0.95f * alpha),
                    radius = 2.4.dp.toPx(),
                    center = Offset.Zero,
                )
            }
        }
    }
}
