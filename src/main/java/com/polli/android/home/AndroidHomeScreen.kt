package com.polli.android.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.polli.android.R
import com.polli.android.data.engine.PolliRepositories
import com.polli.android.ui.PolliAvatar
import com.polli.android.ui.SelfAvatar
import com.polli.ui.theme.PolliDimens
import com.polli.ui.screens.HomeScreen

/** Android host for the shared [HomeScreen] — supplies engine-backed avatars. */
@Composable
fun AndroidHomeScreen(
    profileName: String,
    profileSeed: String,
    shareRelayTitle: String? = null,
    onProfileClick: () -> Unit,
    onPlusClick: () -> Unit,
    onChatClick: (Int) -> Unit,
    onChannelClick: (Int) -> Unit = {},
    onArchiveClick: () -> Unit = {},
    onNewNote: () -> Unit = {},
) {
    val context = LocalContext.current
    val chatRepository = remember(context) { PolliRepositories.chat(context) }

    HomeScreen(
        profileName = profileName,
        profileSeed = profileSeed,
        chatRepository = chatRepository,
        archivedChatsTitle = stringResource(R.string.chat_archived_chats_title),
        onProfileClick = onProfileClick,
        onPlusClick = onPlusClick,
        onChatClick = onChatClick,
        onChannelClick = onChannelClick,
        onArchiveClick = onArchiveClick,
        onNewNote = onNewNote,
        shareRelayTitle = shareRelayTitle,
        chatAvatar = { item, size ->
            PolliAvatar(
                name = item.name,
                seed = item.colorSeed,
                size = size,
                chatId = item.chatId,
            )
        },
        selfAvatar = { name, size, onClick ->
            SelfAvatar(name = name, size = size, onClick = onClick)
        },
    )
}
