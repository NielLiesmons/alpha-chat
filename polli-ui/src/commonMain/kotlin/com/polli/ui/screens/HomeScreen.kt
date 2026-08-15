package com.polli.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import com.polli.ui.components.polliClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.polli.ui.theme.PolliFontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.polli.domain.model.InboxItem
import com.polli.ui.components.PolliIcon
import com.polli.ui.components.PolliIconName
import com.polli.ui.theme.PolliColors
import com.polli.ui.theme.PolliDimens
import com.polli.ui.theme.accent
import com.polli.ui.theme.AppInsets
import com.polli.ui.components.ArchiveLinkRow
import com.polli.ui.components.ChatInboxCard
import com.polli.ui.components.FrostedChromeSurface
import com.polli.ui.components.rememberLazyListShowTopFadeDerived
import com.polli.ui.components.PolliScreenScrim
import com.polli.ui.components.rememberPolliHazeState
import com.polli.ui.components.scrollFadeMask
import com.polli.ui.components.HomeBackHandler
import com.polli.ui.components.ProfileAvatar
import com.polli.ui.components.SelfAvatar
import com.polli.ui.components.TabCountBadge
import com.polli.ui.home.HomeSearchPanelBody
import com.polli.ui.home.HomeSearchPanelHeightMeasurer
import com.polli.ui.home.HomeSearchActionButton
import com.polli.ui.home.HomeSearchPillSurface
import com.polli.ui.home.totalUnreadMessages
import com.polli.ui.home.rememberArchiveLinkState
import com.polli.ui.home.rememberInboxItems
import com.polli.domain.repository.ChatRepository
import com.polli.core.chat.ChatCategory
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.unit.Dp

private val SearchExpandEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private const val SearchExpandDurationMs = 380

enum class HomeTab { Posts, Chats, Mail }

@Composable
fun HomeScreen(
    profileName: String,
    profileSeed: String,
    chatRepository: ChatRepository,
    archivedChatsTitle: String = "Archived chats",
    homeEmptyHint: String = "No chats yet. Start a conversation to see it here.",
    onProfileClick: () -> Unit,
    onPlusClick: () -> Unit,
    onChatClick: (Int) -> Unit,
    onChannelClick: (Int) -> Unit = {},
    onSearch: (String) -> Unit = {},
    onArchiveClick: () -> Unit = {},
    onNewNote: () -> Unit = {},
    shareRelayTitle: String? = null,
    chatAvatar: @Composable (InboxItem, Dp) -> Unit = { item, size ->
        ProfileAvatar(name = item.name, seed = item.colorSeed, size = size)
    },
    selfAvatar: @Composable (String, Dp, () -> Unit) -> Unit = { name, size, onClick ->
        SelfAvatar(name = name, size = size, onClick = onClick)
    },
) {
    var searchPanelOpen by remember { mutableStateOf(false) }
    var dragExpandProgress by remember { mutableFloatStateOf(0f) }
    var isDraggingExpand by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(HomeTab.Chats) }
    val listState = rememberLazyListState()
    val showTopFade by rememberLazyListShowTopFadeDerived(listState)
    val focusRequester = remember { FocusRequester() }
    val hazeState = rememberPolliHazeState()

    val expandTarget = when {
        isDraggingExpand -> dragExpandProgress
        searchPanelOpen -> 1f
        else -> 0f
    }
    val expandProgress by animateFloatAsState(
        targetValue = expandTarget,
        animationSpec = if (isDraggingExpand) {
            snap()
        } else {
            tween(durationMillis = SearchExpandDurationMs, easing = SearchExpandEasing)
        },
        label = "searchExpand",
    )

    val loadedItems = rememberInboxItems(chatRepository, query)
    val nowSec = remember { System.currentTimeMillis() / 1000 }
    val archiveLink = rememberArchiveLinkState(chatRepository)
    val postItems =
        remember(loadedItems) {
            loadedItems
                .filter { it.category == ChatCategory.Channel }
                .sortedByDescending { it.updatedAt }
        }
    val chatItems =
        remember(loadedItems) {
            loadedItems
                .filter {
                    it.category == ChatCategory.Space || it.category == ChatCategory.Mail
                }
                .sortedByDescending { it.updatedAt }
        }
    val postsUnreadTotal = remember(postItems) { totalUnreadMessages(postItems) }
    val chatsUnreadTotal = remember(chatItems) { totalUnreadMessages(chatItems) }

    fun openSearchPanel() {
        isDraggingExpand = false
        searchPanelOpen = true
    }

    fun closeSearchPanel() {
        isDraggingExpand = false
        searchPanelOpen = false
        dragExpandProgress = 0f
        query = ""
        onSearch("")
    }

    fun snapSearchPanelOpen() {
        isDraggingExpand = false
        searchPanelOpen = true
    }

    LaunchedEffect(searchPanelOpen) {
        if (searchPanelOpen) {
            focusRequester.requestFocus()
        }
    }

    HomeBackHandler(enabled = searchPanelOpen || expandProgress > 0.05f) {
        closeSearchPanel()
    }

    val density = LocalDensity.current
    val expandDragDistancePx = with(density) { PolliDimens.HomeSearchExpandDragDistance.toPx() }
    val snapThreshold = PolliDimens.HomeSearchExpandSnapThreshold
    val expandNestedScroll = remember(listState, searchPanelOpen, snapThreshold) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (searchPanelOpen) return Offset.Zero
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                if (!atTop || available.y <= 0f) return Offset.Zero

                isDraggingExpand = true
                val damped = 1f - dragExpandProgress * 0.45f
                val delta = (available.y / expandDragDistancePx) * damped
                dragExpandProgress = (dragExpandProgress + delta).coerceIn(0f, 1f)

                if (dragExpandProgress >= snapThreshold) {
                    snapSearchPanelOpen()
                }
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!isDraggingExpand) return Velocity.Zero
                isDraggingExpand = false
                if (dragExpandProgress >= snapThreshold) {
                    snapSearchPanelOpen()
                } else {
                    searchPanelOpen = false
                    dragExpandProgress = 0f
                }
                return Velocity.Zero
            }
        }
    }

    val feedAlpha = (1f - expandProgress * 0.92f).coerceIn(0f, 1f)
    val chromeAlpha = (1f - expandProgress * 0.88f).coerceIn(0f, 1f)
    val barTopInset = (PolliDimens.HomeProfileSize - PolliDimens.HomeBarHeight) / 2
    val searchExpanded = searchPanelOpen || expandProgress > 0.05f
    val navBottomPad = maxOf(
        PolliDimens.HomeBottomNavBottomMin,
        AppInsets.navigationBarBottom(),
    )
    val feedBottomPad =
        PolliDimens.HomeBottomNavHeight +
            navBottomPad +
            PolliDimens.HomeBottomNavClearanceExtra

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PolliColors.Background)
            .padding(top = AppInsets.statusBarTop()),
    ) {
        var searchPanelBodyHeight by remember {
            mutableStateOf(PolliDimens.HomeSearchPanelExpandedHeight - PolliDimens.HomeBarHeight)
        }
        HomeSearchPanelHeightMeasurer { measured ->
            if (measured > 0.dp) searchPanelBodyHeight = measured
        }
        val expandedPanelHeight = PolliDimens.HomeBarHeight + searchPanelBodyHeight
        val panelHeight = lerp(PolliDimens.HomeBarHeight, expandedPanelHeight, expandProgress)
        val headerBlockHeight = PolliDimens.HomeBarVerticalPad + maxOf(
            PolliDimens.HomeProfileSize,
            barTopInset + panelHeight,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState),
        ) {
            Spacer(modifier = Modifier.height(headerBlockHeight))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(chromeAlpha),
            ) {
                shareRelayTitle?.let { title ->
                    Text(
                        text = title,
                        color = PolliColors.Text66,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PolliDimens.HomeBarPadding)
                            .padding(bottom = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(PolliDimens.TabSectionGap))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(PolliColors.Background)
                    .alpha(feedAlpha),
            ) {
                when (tab) {
                    HomeTab.Mail -> MailPlaceholderTab()
                    HomeTab.Posts, HomeTab.Chats -> {
                        val filtered = when (tab) {
                            HomeTab.Posts -> postItems
                            HomeTab.Chats -> chatItems
                            HomeTab.Mail -> emptyList()
                        }
                        val showArchiveRow = tab == HomeTab.Chats && archiveLink.visible
                        val showFeed = filtered.isNotEmpty() || showArchiveRow

                        if (!showFeed) {
                            val hint = when (tab) {
                                HomeTab.Posts ->
                                    "No posts yet. Broadcast channels and mailing lists appear here."
                                HomeTab.Chats ->
                                    if (loadedItems.isEmpty()) homeEmptyHint
                                    else "No chats yet. Spaces and direct mail land here."
                                HomeTab.Mail -> ""
                            }
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = hint,
                                    color = PolliColors.Text33,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .nestedScroll(expandNestedScroll)
                                    .scrollFadeMask(showTopFade),
                                contentPadding = PaddingValues(
                                    start = PolliDimens.HomeBarPadding,
                                    end = PolliDimens.HomeBarPadding,
                                    bottom = feedBottomPad,
                                ),
                                verticalArrangement = Arrangement.spacedBy(PolliDimens.TabSectionGap),
                            ) {
                                if (showArchiveRow) {
                                    item(key = "archive-link") {
                                        ArchiveLinkRow(
                                            label = archivedChatsTitle,
                                            unreadCount = archiveLink.unreadCount,
                                            onClick = onArchiveClick,
                                        )
                                    }
                                }
                                items(filtered, key = { it.chatId }) { item ->
                                    ChatInboxCard(
                                        item = item,
                                        onClick = {
                                            if (item.category == ChatCategory.Channel) {
                                                onChannelClick(item.chatId)
                                            } else {
                                                onChatClick(item.chatId)
                                            }
                                        },
                                        nowSec = nowSec,
                                        avatar = {
                                            chatAvatar(item, PolliDimens.AvatarSize)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (searchExpanded) {
            PolliScreenScrim(onDismiss = { closeSearchPanel() })
        }

        HomeExpandableSearchHeader(
            expandProgress = expandProgress,
            panelHeight = panelHeight,
            profileName = profileName,
            query = query,
            searchPanelOpen = searchPanelOpen,
            hazeState = hazeState,
            onProfileClick = onProfileClick,
            onOpenSearch = { openSearchPanel() },
            onCloseSearch = { closeSearchPanel() },
            onQueryChange = { query = it; onSearch(it) },
            onPlusClick = onPlusClick,
            focusRequester = focusRequester,
            onCreateNote = {
                closeSearchPanel()
                onNewNote()
            },
            selfAvatar = selfAvatar,
        )

        if (expandProgress < 0.92f) {
            HomeBottomNav(
                active = tab,
                onSelect = { tab = it },
                postsUnreadCount = postsUnreadTotal,
                chatsUnreadCount = chatsUnreadTotal,
                hazeState = hazeState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .alpha(chromeAlpha),
            )
        }
    }
}

@Composable
private fun HomeExpandableSearchHeader(
    expandProgress: Float,
    panelHeight: androidx.compose.ui.unit.Dp,
    profileName: String,
    query: String,
    searchPanelOpen: Boolean,
    hazeState: HazeState,
    onProfileClick: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onPlusClick: () -> Unit,
    focusRequester: FocusRequester,
    onCreateNote: () -> Unit,
    selfAvatar: @Composable (String, Dp, () -> Unit) -> Unit,
) {
    val cornerRadius = lerp(PolliDimens.HomeBarHeight / 2, 20.dp, expandProgress)
    val profileSlotWidth = lerp(
        PolliDimens.HomeProfileSize + PolliDimens.HomeProfileGap,
        0.dp,
        expandProgress,
    )
    val profileAlpha = (1f - expandProgress).coerceIn(0f, 1f)
    val barTopInset = (PolliDimens.HomeProfileSize - PolliDimens.HomeBarHeight) / 2
    val showField = searchPanelOpen || expandProgress > 0.08f

    Column(
        modifier = Modifier
            .padding(horizontal = PolliDimens.HomeBarPadding)
            .padding(top = PolliDimens.HomeBarVerticalPad),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .width(profileSlotWidth)
                    .height(PolliDimens.HomeProfileSize)
                    .clipToBounds()
                    .alpha(profileAlpha),
                contentAlignment = Alignment.CenterStart,
            ) {
                selfAvatar(
                    profileName,
                    PolliDimens.HomeProfileSize,
                    onProfileClick,
                )
            }

            HomeSearchPillSurface(
                cornerRadius = cornerRadius,
                hazeState = hazeState,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = barTopInset)
                    .height(panelHeight)
                    .clipToBounds(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(PolliDimens.HomeBarHeight)
                            .then(
                                if (!showField) {
                                    Modifier.polliClickable(onClick = onOpenSearch)
                                } else {
                                    Modifier
                                },
                            )
                            .padding(
                                start = PolliDimens.HomePillInsetBeforeSearch,
                                end = 6.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PolliIcon(
                            PolliIconName.Search,
                            PolliDimens.HomeSearchGlyphSize,
                            PolliColors.Text33,
                        )
                        if (showField) {
                            BasicTextField(
                                value = query,
                                onValueChange = onQueryChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = PolliDimens.HomeSearchGapAfterGlyph)
                                    .focusRequester(focusRequester),
                                textStyle = MaterialTheme.typography.labelMedium.copy(
                                    color = PolliColors.Text,
                                ),
                                cursorBrush = SolidColor(PolliColors.White),
                                singleLine = true,
                                decorationBox = { inner ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (query.isEmpty()) {
                                            Text("Search", color = PolliColors.Text16)
                                        }
                                        inner()
                                    }
                                },
                            )
                        } else {
                            Spacer(modifier = Modifier.width(PolliDimens.HomeSearchGapAfterGlyph))
                            Text(
                                "Search",
                                color = PolliColors.Text16,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        HomeSearchActionButton(
                            expandProgress = expandProgress,
                            searchPanelOpen = searchPanelOpen,
                            onPlusClick = onPlusClick,
                            onCloseClick = onCloseSearch,
                        )
                    }

                    HomeSearchPanelBody(
                        expandProgress = expandProgress,
                        onRecentSelect = { term ->
                            onQueryChange(term)
                            onOpenSearch()
                        },
                        onCreateNote = onCreateNote,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBottomNav(
    active: HomeTab,
    onSelect: (HomeTab) -> Unit,
    postsUnreadCount: Int,
    chatsUnreadCount: Int,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val bottomPad = maxOf(
        PolliDimens.HomeBottomNavBottomMin,
        AppInsets.navigationBarBottom(),
    )
    FrostedChromeSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PolliDimens.HomeBottomNavHPadding)
            .padding(bottom = bottomPad)
            .height(PolliDimens.HomeBottomNavHeight),
        shape = RoundedCornerShape(PolliDimens.HomeBottomNavSegmentRadius),
        tint = PolliColors.Foreground66,
        borderColor = PolliColors.Border,
        hazeState = hazeState,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(PolliDimens.HomeBottomNavInnerPad),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeBottomNavSegment(
                label = "Posts",
                selected = active == HomeTab.Posts,
                unreadCount = postsUnreadCount,
                onClick = { onSelect(HomeTab.Posts) },
                modifier = Modifier.weight(1f),
            )
            HomeBottomNavSegment(
                label = "Chats",
                selected = active == HomeTab.Chats,
                unreadCount = chatsUnreadCount,
                onClick = { onSelect(HomeTab.Chats) },
                modifier = Modifier.weight(1f),
            )
            HomeBottomNavSegment(
                label = "Mail",
                selected = active == HomeTab.Mail,
                unreadCount = 0,
                onClick = { onSelect(HomeTab.Mail) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HomeBottomNavSegment(
    label: String,
    selected: Boolean,
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(PolliDimens.HomeBottomNavSegmentRadius))
            .then(
                if (selected) {
                    Modifier.background(accent().gradientBrush(0.66f))
                } else {
                    Modifier
                },
            )
            .polliClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) PolliColors.White else PolliColors.Text66,
            style = TextStyle(
                fontFamily = PolliFontFamily,
                fontSize = if (selected) 14.5.sp else 13.5.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 16.sp,
            ),
        )
        if (unreadCount > 0) {
            TabCountBadge(
                count = unreadCount,
                selected = selected,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 6.dp),
            )
        }
    }
}

@Composable
private fun MailPlaceholderTab() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Mail",
                color = PolliColors.Text,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Real email for your Polli address is coming soon. Chats and spaces stay in the Chats tab.",
                color = PolliColors.Text33,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}
