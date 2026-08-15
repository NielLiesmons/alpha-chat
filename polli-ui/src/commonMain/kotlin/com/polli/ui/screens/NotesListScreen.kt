package com.polli.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.polli.ui.components.DetailScreenHeader
import com.polli.ui.components.ShellDivider
import com.polli.ui.home.HomeNote
import com.polli.ui.home.NotesTab
import com.polli.ui.theme.PolliColors

/** Personal notes list — opened from Profiles (no longer a home tab). */
@Composable
fun NotesListScreen(
    notes: List<HomeNote>,
    onBack: () -> Unit,
    onNewNote: () -> Unit,
    onOpenNote: (Int) -> Unit,
    modifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    backButton: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PolliColors.Background)
            .padding(top = topInset),
    ) {
        DetailScreenHeader(
            title = "Notes",
            backButton = backButton,
        )
        ShellDivider(screenPad = 0.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            NotesTab(
                notes = notes,
                onNewNote = onNewNote,
                onOpenNote = onOpenNote,
            )
        }
    }
}
