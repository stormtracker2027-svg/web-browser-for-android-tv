package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.HistoryEntity
import com.example.data.model.CuratedDiscoverPicks
import com.example.data.model.DiscoverPick
import com.example.data.model.SearchEngine
import com.example.data.repository.BrowserRepository
import com.example.ui.theme.ArcticCyan
import com.example.ui.theme.ElectricSky
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncognitoContainer
import com.example.ui.theme.IncognitoPurple
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.SilkIndigo
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun SilkHomeScreen(
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    searchEngine: SearchEngine,
    isIncognito: Boolean,
    tabCount: Int,
    onNavigate: (String) -> Unit,
    onOpenUrl: (String, String?) -> Unit,
    onAddBookmarkClick: () -> Unit,
    onOpenAiPanel: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleRemotePad: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchText by remember { mutableStateOf("") }
    var clockText by remember { mutableStateOf(formatCurrentTime()) }
    var greetingText by remember { mutableStateOf(formatGreeting()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatCurrentTime()
            greetingText = formatGreeting()
            delay(30_000L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        // Atmospheric Silk-glass ambient backdrop
        Image(
            painter = painterResource(id = R.drawable.img_tv_hero_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (isIncognito) 0.42f else 0.78f,
            modifier = Modifier.fillMaxSize(),
        )

        // Layered radial & vertical vignette for effortless 10-foot legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBase.copy(alpha = 0.48f),
                            ObsidianBase.copy(alpha = 0.72f),
                            ObsidianBase.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Top Living-Room Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isIncognito) IncognitoContainer else GlassSurfaceElevated.copy(alpha = 0.85f),
                            border = BorderStroke(
                                1.dp,
                                if (isIncognito) IncognitoPurple.copy(alpha = 0.5f) else ArcticCyan.copy(alpha = 0.45f),
                            ),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Icon(
                                    imageVector = if (isIncognito) Icons.Rounded.PrivacyTip else Icons.Rounded.Language,
                                    contentDescription = "Lumen TV brand icon",
                                    tint = if (isIncognito) IncognitoPurple else ArcticCyan,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isIncognito) "Lumen Private" else "Lumen TV",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = if (isIncognito) "History & cache disabled" else greetingText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                        HomeHeaderAction(
                            icon = Icons.Rounded.Gamepad,
                            contentDescription = "Toggle on-screen TV remote",
                            testTag = "home_remote_button",
                            onClick = onToggleRemotePad,
                        )
                        HomeHeaderAction(
                            icon = Icons.Rounded.Tab,
                            contentDescription = "Open tabs ($tabCount)",
                            testTag = "home_tabs_button",
                            badgeText = tabCount.toString(),
                            onClick = onOpenTabs,
                        )
                        HomeHeaderAction(
                            icon = Icons.Rounded.History,
                            contentDescription = "Bookmarks and history",
                            testTag = "home_library_button",
                            onClick = onOpenLibrary,
                        )
                        HomeHeaderAction(
                            icon = Icons.Rounded.Settings,
                            contentDescription = "Browser and cursor settings",
                            testTag = "home_settings_button",
                            onClick = onOpenSettings,
                        )
                    }
                }
            }

            // Hero Silk-style Floating Omnibox
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Explore the web on the big screen.",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    var isOmniboxFocused by remember { mutableStateOf(false) }
                    val borderColor by animateColorAsState(
                        targetValue = if (isOmniboxFocused) ArcticCyan else HairlineBorder.copy(alpha = 0.9f),
                        label = "omniboxBorder",
                    )

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = GlassSurface.copy(alpha = 0.90f),
                        border = BorderStroke(if (isOmniboxFocused) 1.5.dp else 1.dp, borderColor),
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = if (isOmniboxFocused) ArcticCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )

                            BasicTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(ArcticCyan),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        if (searchText.isNotBlank()) {
                                            onNavigate(searchText)
                                        }
                                    },
                                ),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (searchText.isEmpty()) {
                                            Text(
                                                text = "Search ${searchEngine.label} or enter URL…",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_search_input")
                                    .onFocusChanged { isOmniboxFocused = it.isFocused },
                            )

                            if (searchText.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchText = "" },
                                    modifier = Modifier.testTag("home_search_clear"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            // Glowing AI shortcut pill
                            Surface(
                                onClick = onOpenAiPanel,
                                shape = RoundedCornerShape(14.dp),
                                color = SilkIndigo.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, SilkIndigo.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("home_ai_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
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
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    if (searchText.isNotBlank()) onNavigate(searchText)
                                },
                                shape = CircleShape,
                                color = if (searchText.isNotBlank()) ArcticCyan else GlassSurfaceHighlight,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("home_search_go"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Go",
                                        tint = if (searchText.isNotBlank()) ObsidianBase else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Subtle living-room cursor hint pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = ArcticCyan.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Cursor wakes automatically on D-pad input • Tap Remote icon to test glide",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                            maxLines = 2,
                        )
                    }
                }
            }

            // Quick Access Bookmarks Shelf (Silk Speed Dial)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Quick Access",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            onClick = onAddBookmarkClick,
                            shape = RoundedCornerShape(12.dp),
                            color = GlassSurfaceElevated.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.testTag("add_bookmark_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Pin site",
                                    tint = ArcticCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Pin Site",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    if (bookmarks.isEmpty()) {
                        EmptyShelfNotice(
                            text = "Pin your favorite streaming guides, news, and web apps.",
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(end = 12.dp),
                        ) {
                            items(bookmarks, key = { it.id }) { bookmark ->
                                QuickAccessTile(
                                    bookmark = bookmark,
                                    onClick = { onOpenUrl(bookmark.url, bookmark.title) },
                                )
                            }
                        }
                    }
                }
            }

            // Living-Room Picks (Silk-style editorial cards)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Living-Room Picks",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(end = 12.dp),
                    ) {
                        items(CuratedDiscoverPicks, key = { it.url }) { pick ->
                            DiscoverCard(
                                pick = pick,
                                onClick = { onOpenUrl(pick.url, pick.title) },
                            )
                        }
                    }
                }
            }

            // Recently Visited
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 28.dp),
                ) {
                    Text(
                        text = "Recently Visited",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (history.isEmpty()) {
                        EmptyShelfNotice(
                            text = "Sites you visit will appear here for one-click return.",
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 12.dp),
                        ) {
                            items(history.take(10), key = { it.id }) { entry ->
                                RecentHistoryChip(
                                    entry = entry,
                                    onClick = { onOpenUrl(entry.url, entry.title) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    testTag: String,
    badgeText: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = GlassSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp),
        ) {
            if (badgeText != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .border(1.5.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(6.dp)),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    bookmark: BookmarkEntity,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.045f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tileScale",
    )
    val accent = Color(bookmark.accentHex)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GlassSurface.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) ArcticCyan else HairlineBorder,
        ),
        shadowElevation = if (focused) 14.dp else 4.dp,
        modifier = Modifier
            .width(156.dp)
            .height(112.dp)
            .scale(scale)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .testTag("bookmark_tile_${bookmark.title.lowercase().replace(" ", "_")}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle accent glow gradient from top edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.24f), Color.Transparent),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                    ) {
                        Text(
                            text = bookmark.title.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                    }
                    Text(
                        text = bookmark.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Column {
                    Text(
                        text = bookmark.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = BrowserRepository.extractDomain(bookmark.url),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverCard(
    pick: DiscoverPick,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.035f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "discoverScale",
    )
    val accent = Color(pick.accentHex)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GlassSurfaceElevated.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) ArcticCyan else HairlineBorder,
        ),
        modifier = Modifier
            .width(248.dp)
            .height(132.dp)
            .scale(scale)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .testTag("discover_card_${pick.category.lowercase()}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                    ),
                )
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = pick.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = pick.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = pick.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentHistoryChip(
    entry: HistoryEntity,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = GlassSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .widthIn(min = 140.dp, max = 230.dp)
            .testTag("history_chip_${entry.id}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = ArcticCyan,
                modifier = Modifier.size(16.dp),
            )
            Column {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = BrowserRepository.extractDomain(entry.url),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun EmptyShelfNotice(text: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GlassSurface.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}

private fun formatCurrentTime(): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
}

private fun formatGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Late-night browsing"
    }
}
