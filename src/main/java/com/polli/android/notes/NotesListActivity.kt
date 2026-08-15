package com.polli.android.notes

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import com.polli.android.BaseComposeActivity
import com.polli.android.navigation.AppNav
import com.polli.android.settings.AppPrefs
import com.polli.android.theme.PolliTheme
import com.polli.android.ui.AppInsets
import com.polli.android.ui.RoundBackButton
import com.polli.ui.home.HomeNote
import com.polli.ui.screens.NotesListScreen

class NotesListActivity : BaseComposeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = AppPrefs(this)
        setContent {
            PolliTheme(prefs = prefs) {
                NotesListHost(
                    onBack = { finish() },
                    onNewNote = { AppNav.openNewNote(this) },
                    onOpenNote = { msgId -> AppNav.openNoteEditor(this, msgId) },
                )
            }
        }
    }

    companion object {
        @JvmStatic
        fun intent(context: Context): Intent =
            Intent(context, NotesListActivity::class.java)
    }
}

@Composable
private fun NotesListHost(
    onBack: () -> Unit,
    onNewNote: () -> Unit,
    onOpenNote: (Int) -> Unit,
) {
    val notes = rememberNotes().map { it.toHomeNote() }
    NotesListScreen(
        notes = notes,
        onBack = onBack,
        onNewNote = onNewNote,
        onOpenNote = onOpenNote,
        topInset = AppInsets.statusBarTop(),
        backButton = { RoundBackButton(onClick = onBack) },
    )
}

private fun Note.toHomeNote() =
    HomeNote(
        msgId = msgId,
        title = title,
        preview = preview,
        body = body,
        timestamp = timestamp,
        hasAttachment = hasAttachment,
    )
