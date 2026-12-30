package com.pebblify.tg.tg

import android.content.Context
import com.pebblify.tg.dl.DownloadManager
import io.github.tdlibandroid.ktx.TdClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import java.io.File

/** Where the sign-in is. TDLib moves through these in order. */
sealed interface AuthStage {
    data object Starting : AuthStage

    data object NeedsPhone : AuthStage

    data object NeedsCode : AuthStage

    data class NeedsPassword(val hint: String?) : AuthStage

    data object Ready : AuthStage

    data class Failed(val message: String) : AuthStage
}

/**
 * The Telegram client: one TDLib client for the whole app.
 *
 * TDLib owns the session (it lives in filesDir/tdlib), the chat database and the download queue.
 * Every call goes through [send] on the ktx wrapper, and the updates arrive on [updates].
 */
object Td {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var client: TdClient? = null

    private val _auth = MutableStateFlow<AuthStage>(AuthStage.Starting)
    val auth: StateFlow<AuthStage> = _auth.asStateFlow()

    private val _me = MutableStateFlow<UserItem?>(null)
    val me: StateFlow<UserItem?> = _me.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun start(context: Context, apiId: Int, apiHash: String) {
        if (client != null) return
        val td =
            TdClient(
                filesDir = File(context.filesDir, "tdlib").absolutePath,
                verbosityLevel = 1,
                apiId = apiId,
                apiHash = apiHash,
            )
        client = td
        td.init()
        scope.launch {
            td.updates.collect { update -> onUpdate(update) }
        }
    }

    private fun onUpdate(update: TdApi.Update) {
        when (update) {
            is TdApi.UpdateAuthorizationState -> onAuthState(update.authorizationState)
            is TdApi.UpdateFile -> DownloadManager.onFileUpdate(update.file)
            is TdApi.UpdateFileDownloads -> DownloadManager.onTotals(update)
            else -> Unit
        }
    }

    private fun onAuthState(state: TdApi.AuthorizationState) {
        when (state) {
            is TdApi.AuthorizationStateWaitPhoneNumber -> _auth.value = AuthStage.NeedsPhone
            is TdApi.AuthorizationStateWaitCode -> _auth.value = AuthStage.NeedsCode
            is TdApi.AuthorizationStateWaitPassword -> _auth.value = AuthStage.NeedsPassword(state.passwordHint)
            is TdApi.AuthorizationStateReady -> {
                _auth.value = AuthStage.Ready
                scope.launch { loadMe() }
            }

            is TdApi.AuthorizationStateClosed -> _auth.value = AuthStage.Starting
            else -> Unit
        }
    }

    private suspend fun loadMe() {
        val td = client ?: return
        runCatching { td.send(TdApi.GetMe()) }
            .onSuccess { user ->
                _me.value =
                    UserItem(
                        id = user.id,
                        name =
                            listOf(user.firstName, user.lastName)
                                .filter { it.isNotBlank() }
                                .joinToString(" ")
                                .ifBlank { "Telegram user" },
                        phone = user.phoneNumber,
                    )
            }
    }

    fun submitPhone(phone: String) {
        val td = client ?: return
        scope.launch {
            _error.value = null
            runCatching { td.send(TdApi.SetAuthenticationPhoneNumber(phone, null)) }
                .onFailure { _error.value = it.message ?: "Could not send the code" }
        }
    }

    fun submitCode(code: String) {
        val td = client ?: return
        scope.launch {
            _error.value = null
            runCatching { td.send(TdApi.CheckAuthenticationCode(code)) }
                .onFailure { _error.value = it.message ?: "Wrong code" }
        }
    }

    fun submitPassword(password: String) {
        val td = client ?: return
        scope.launch {
            _error.value = null
            runCatching { td.send(TdApi.CheckAuthenticationPassword(password)) }
                .onFailure { _error.value = it.message ?: "Wrong password" }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun logOut() {
        val td = client ?: return
        scope.launch {
            runCatching { td.send(TdApi.LogOut()) }
            _me.value = null
        }
    }

    suspend fun chats(limit: Int = 100): List<ChatItem> {
        val td = client ?: return emptyList()
        // LoadChats says "not found" once every chat is already in the database; that is fine.
        runCatching { td.send(TdApi.LoadChats(TdApi.ChatListMain(), limit)) }
        val chats = td.send(TdApi.GetChats(TdApi.ChatListMain(), limit))
        return chats.chatIds.toList().mapNotNull { id ->
            runCatching { td.send(TdApi.GetChat(id)) }.getOrNull()?.toItem()
        }
    }

    suspend fun chatFiles(chatId: Long, limit: Int = 100): List<FileItem> {
        val td = client ?: return emptyList()
        val found =
            td.send(
                TdApi.SearchChatMessages(
                    chatId,
                    null,
                    "",
                    null,
                    0L,
                    0,
                    limit,
                    TdApi.SearchMessagesFilterDocument(),
                ),
            )
        return found.messages.mapNotNull { it.toFileItem() }
    }

    suspend fun download(fileId: Int) {
        val td = client ?: return
        runCatching { td.send(TdApi.DownloadFile(fileId, 32, 0L, 0L, false)) }
    }

    suspend fun cancelDownload(fileId: Int) {
        val td = client ?: return
        runCatching { td.send(TdApi.CancelDownloadFile(fileId, false)) }
    }
}

private fun TdApi.Chat.toItem(): ChatItem =
    ChatItem(
        id = id,
        title = title.ifBlank { "Saved Messages" },
        kind =
            when (type) {
                is TdApi.ChatTypePrivate -> "Private chat"
                is TdApi.ChatTypeBasicGroup -> "Group"
                is TdApi.ChatTypeSupergroup -> "Channel"
                is TdApi.ChatTypeSecret -> "Secret chat"
                else -> ""
            },
        unread = unreadCount,
        lastDate = lastMessage?.date ?: 0,
    )

private fun TdApi.Message.toFileItem(): FileItem? {
    val content = content as? TdApi.MessageDocument ?: return null
    val document = content.document ?: return null
    val file = document.document ?: return null
    return FileItem(
        fileId = file.id,
        chatId = chatId,
        messageId = id,
        name = document.fileName.ifBlank { "file_${file.id}" },
        size = file.size,
        date = date,
        mime = document.mimeType,
    )
}
