package com.pebblify.tg.tg

data class UserItem(
    val id: Long,
    val name: String,
    val phone: String,
)

data class ChatItem(
    val id: Long,
    val title: String,
    val kind: String,
    val unread: Int,
    val lastDate: Int,
)

/** One document in a chat. */
data class FileItem(
    val fileId: Int,
    val chatId: Long,
    val messageId: Long,
    val name: String,
    val size: Long,
    val date: Int,
    val mime: String,
)
