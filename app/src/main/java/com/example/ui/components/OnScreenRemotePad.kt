package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcticCyan
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceHighlight
import com.example.ui.theme.HairlineBorder

/**
 * Optional floating translucent TV D-pad remote control so users on touchscreens
 * or emulators can test the smooth virtual cursor glide, edge-scroll, and click ripple.
 * Holding any directional arrow wakes the cursor immediately and glides continuously.
 */
@Composable
fun OnScreenRemotePad(
    onDirectionChanged: (up: Boolean, down: Boolean, left: Boolean, right: Boolean) -> Unit,
    onCenterClick: () -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.testTag("on_screen_remote_pad"),
        shape = RoundedCornerShape(26.dp),
        color = GlassSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.85f)),
        tonalElevation = 12.dp,
        shadowElevation = 16.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.width(172.dp),
            ) {
                Text(
                    text = "TV REMOTE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_remote_pad_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hide TV remote pad",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Directional D-pad ring
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HoldableDirectionButton(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Move cursor up",
                    testTag = "dpad_up_button",
                    onPressChange = { pressed -> onDirectionChanged(pressed, false, false, false) },
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    HoldableDirectionButton(
                        icon = Icons.Rounded.KeyboardArrowLeft,
                        contentDescription = "Move cursor left",
                        testTag = "dpad_left_button",
                        onPressChange = { pressed -> onDirectionChanged(false, false, pressed, false) },
                    )
                    Surface(
                        onClick = onCenterClick,
                        shape = CircleShape,
                        color = ArcticCyan,
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("dpad_ok_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = "Click at cursor",
                                tint = Color(0xFF060B14),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    HoldableDirectionButton(
                        icon = Icons.Rounded.KeyboardArrowRight,
                        contentDescription = "Move cursor right",
                        testTag = "dpad_right_button",
                        onPressChange = { pressed -> onDirectionChanged(false, false, false, pressed) },
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                HoldableDirectionButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Move cursor down",
                    testTag = "dpad_down_button",
                    onPressChange = { pressed -> onDirectionChanged(false, pressed, false, false) },
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    color = GlassSurfaceElevated,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.testTag("remote_back_button"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(width = 66.dp, height = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Surface(
                    onClick = onHome,
                    shape = RoundedCornerShape(14.dp),
                    color = GlassSurfaceElevated,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.testTag("remote_home_button"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(width = 66.dp, height = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Home",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldableDirectionButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onPressChange: (Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (pressed) GlassSurfaceHighlight else GlassSurfaceElevated,
        border = BorderStroke(
            width = if (pressed) 1.5.dp else 1.dp,
            color = if (pressed) ArcticCyan else HairlineBorder,
        ),
        modifier = Modifier
            .size(50.dp)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChange(true)
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        pressed = false
                        onPressChange(false)
                    }
                }
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (pressed) ArcticCyan else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
