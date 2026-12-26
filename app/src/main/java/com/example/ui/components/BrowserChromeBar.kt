package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BrowserTab
import com.example.data.repository.BrowserRepository
import com.example.ui.theme.ArcticCyan
import com.example.ui.theme.ElectricSky
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncognitoPurple
import com.example.ui.theme.SilkIndigo
import com.example.ui.theme.WarmAmber

@Composable
fun BrowserChromeBar(
    visible: Boolean,
    tab: BrowserTab,
    tabCount: Int,
    isBookmarked: Boolean,
    isRemotePadVisible: Boolean,
    isCursorVisible: Boolean,
    onHome: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onNavigateInput: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleRemotePad: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAi: () -> Unit,
    onHideBar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var addressText by remember(tab.id) { mutableStateOf(tab.url) }
    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(tab.url, isEditing) {
        if (!isEditing) {
            addressText = tab.url
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier,
    ) {
        Surface(
            color = GlassSurface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.9f)),
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(onClick = onHome, modifier = Modifier.testTag("chrome_home_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Home",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onBack,
                        enabled = tab.canGoBack,
                        modifier = Modifier.testTag("chrome_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = if (tab.canGoBack) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onForward,
                        enabled = tab.canGoForward,
                        modifier = Modifier.testTag("chrome_forward_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (tab.canGoForward) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onReloadOrStop,
                        modifier = Modifier.testTag("chrome_reload_button"),
                    ) {
                        Icon(
                            imageVector = if (tab.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                            contentDescription = if (tab.isLoading) "Stop loading" else "Reload",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    // Interactive Address Omnibox
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlassSurfaceElevated,
                        border = BorderStroke(
                            width = if (isEditing) 1.5.dp else 1.dp,
                            color = if (isEditing) ArcticCyan else HairlineBorder,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 110.dp)
                            .height(42.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = when {
                                    tab.isIncognito -> Icons.Rounded.PrivacyTip
                                    tab.isSecure -> Icons.Rounded.Lock
                                    else -> Icons.Rounded.Public
                                },
                                contentDescription = null,
                                tint = when {
                                    tab.isIncognito -> IncognitoPurple
                                    tab.isSecure -> EmeraldSafe
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(14.dp),
                            )

                            BasicTextField(
                                value = if (isEditing) addressText else BrowserRepository.extractDomain(tab.url).ifBlank { tab.url },
                                onValueChange = { addressText = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(ArcticCyan),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        isEditing = false
                                        onNavigateInput(addressText)
                                    },
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chrome_url_input")
                                    .onFocusChanged { focusState ->
                                        isEditing = focusState.isFocused
                                        if (focusState.isFocused) {
                                            addressText = tab.url
                                        }
                                    },
                            )

                            if (isCursorVisible) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(ArcticCyan, RoundedCornerShape(4.dp)),
                                )
                            }
                        }
                    }

                    // Secondary actions scroll horizontally cleanly on narrow phone screens
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("chrome_bookmark_button"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove bookmark" else "Pin bookmark",
                                tint = if (isBookmarked) WarmAmber else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onToggleDesktopMode,
                            modifier = Modifier.testTag("chrome_desktop_toggle"),
                        ) {
                            Icon(
                                imageVector = if (tab.isDesktopMode) Icons.Rounded.DesktopWindows else Icons.Rounded.Tv,
                                contentDescription = if (tab.isDesktopMode) "Switch to TV mobile view" else "Switch to Desktop view",
                                tint = if (tab.isDesktopMode) ArcticCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        IconButton(
                            onClick = onToggleRemotePad,
                            modifier = Modifier.testTag("chrome_remote_toggle"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Gamepad,
                                contentDescription = "Toggle TV remote pad",
                                tint = if (isRemotePadVisible) ArcticCyan else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onOpenTabs,
                            modifier = Modifier.testTag("chrome_tabs_button"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(21.dp)
                                    .border(1.5.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(6.dp)),
                            ) {
                                Text(
                                    text = tabCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("chrome_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        // Glowing AI Pill
                        Surface(
                            onClick = onOpenAi,
                            shape = RoundedCornerShape(12.dp),
                            color = SilkIndigo.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, SilkIndigo.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .testTag("chrome_ai_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Open Lumen AI",
                                    tint = ElectricSky,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "AI",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            }
                        }
                        IconButton(
                            onClick = onHideBar,
                            modifier = Modifier.testTag("chrome_hide_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Collapse toolbar",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                if (tab.isLoading) {
                    LinearProgressIndicator(
                        progress = { tab.progress.coerceIn(0.05f, 1f) },
                        color = ArcticCyan,
                        trackColor = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                    )
                }
            }
        }
    }
}
