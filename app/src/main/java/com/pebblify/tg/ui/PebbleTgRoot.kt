package com.pebblify.tg.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pebblify.tg.tg.AuthStage
import com.pebblify.tg.tg.UserItem
import com.pebblify.tg.ui.components.PebbleBottomBar
import com.pebblify.tg.ui.components.PebbleTab
import com.pebblify.tg.ui.screens.ChatFilesScreen
import com.pebblify.tg.ui.screens.ChatsScreen
import com.pebblify.tg.ui.screens.DownloadsScreen
import com.pebblify.tg.ui.screens.LoginScreen
import com.pebblify.tg.ui.screens.YouScreen
import com.pebblify.tg.ui.theme.pebble

/** The app's one screen: sign-in first, then three tabs and a chat's files over them. */
@Composable
fun PebbleTgRoot(
    stage: AuthStage,
    me: UserItem?,
    error: String?,
    hasCredentials: Boolean,
    theme: String,
    onSaveCredentials: (Int, String) -> Unit,
    onPhone: (String) -> Unit,
    onCode: (String) -> Unit,
    onPassword: (String) -> Unit,
    onSetTheme: (String) -> Unit,
    onLogout: () -> Unit,
) {
    if (stage != AuthStage.Ready) {
        LoginScreen(
            stage = stage,
            hasCredentials = hasCredentials,
            error = error,
            onSaveCredentials = onSaveCredentials,
            onPhone = onPhone,
            onCode = onCode,
            onPassword = onPassword,
        )
        return
    }

    var tab by rememberSaveable { mutableStateOf(PebbleTab.Chats) }
    var openChatId by rememberSaveable { mutableStateOf(-1L) }
    var openChatTitle by rememberSaveable { mutableStateOf("") }

    BackHandler(enabled = openChatId != -1L) { openChatId = -1L }

    Box(modifier = Modifier.fillMaxSize().background(pebble.bg)) {
        Scaffold(
            containerColor = pebble.bg,
            bottomBar = { PebbleBottomBar(selected = tab, onSelect = { tab = it }) },
        ) { padding ->
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    (slideInHorizontally { width -> if (forward) width / 8 else -width / 8 } + fadeIn()) togetherWith
                        (slideOutHorizontally { width -> if (forward) -width / 8 else width / 8 } + fadeOut())
                },
                label = "tab",
                modifier = Modifier.fillMaxSize().padding(padding),
            ) { current ->
                when (current) {
                    PebbleTab.Chats ->
                        ChatsScreen(
                            signedInName = me?.name.orEmpty(),
                            onOpenChat = { chat ->
                                openChatId = chat.id
                                openChatTitle = chat.title
                            },
                        )

                    PebbleTab.Downloads -> DownloadsScreen()

                    PebbleTab.You ->
                        YouScreen(
                            me = me,
                            theme = theme,
                            onSetTheme = onSetTheme,
                            onLogout = onLogout,
                        )
                }
            }
        }

        AnimatedVisibility(
            visible = openChatId != -1L,
            enter = slideInHorizontally { width -> width },
            exit = slideOutHorizontally { width -> width },
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = pebble.bg) {
                ChatFilesScreen(
                    chatId = openChatId,
                    title = openChatTitle,
                    onBack = { openChatId = -1L },
                )
            }
        }
    }
}
