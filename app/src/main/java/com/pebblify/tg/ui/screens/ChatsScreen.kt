package com.pebblify.tg.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pebblify.tg.R
import com.pebblify.tg.tg.ChatItem
import com.pebblify.tg.tg.Td
import com.pebblify.tg.ui.components.ChatRow
import com.pebblify.tg.ui.theme.pebble

private sealed interface ChatsState {
    data object Loading : ChatsState

    data class Ready(val chats: List<ChatItem>) : ChatsState

    data class Failed(val message: String) : ChatsState
}

@Composable
fun ChatsScreen(
    signedInName: String,
    onOpenChat: (ChatItem) -> Unit,
) {
    var state by remember { mutableStateOf<ChatsState>(ChatsState.Loading) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        state = ChatsState.Loading
        state =
            runCatching { Td.chats() }
                .fold(
                    onSuccess = { ChatsState.Ready(it) },
                    onFailure = { ChatsState.Failed(it.message ?: "Could not load chats") },
                )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "header") {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = stringResource(R.string.chats),
                    style = MaterialTheme.typography.headlineLarge,
                    color = pebble.ink,
                )
                if (signedInName.isNotBlank()) {
                    Text(
                        text = signedInName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = pebble.muted,
                    )
                }
            }
        }

        when (val current = state) {
            is ChatsState.Loading ->
                item(key = "loading") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(color = pebble.accent)
                    }
                }

            is ChatsState.Failed ->
                item(key = "error") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(current.message, style = MaterialTheme.typography.bodyMedium, color = pebble.muted)
                        TextButton(onClick = { attempt++ }) { Text(stringResource(R.string.retry)) }
                    }
                }

            is ChatsState.Ready ->
                if (current.chats.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            text = stringResource(R.string.chats_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = pebble.muted,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                } else {
                    items(current.chats, key = { it.id }) { chat ->
                        ChatRow(chat = chat, onClick = { onOpenChat(chat) })
                    }
                }
        }
    }
}
