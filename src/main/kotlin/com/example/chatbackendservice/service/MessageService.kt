package com.example.chatbackendservice.service

import com.example.chatbackendservice.model.Message

interface MessageService {
    fun findByGroupId(groupId: Long): List<Message>

    fun findByMessageId(messageId: Long): Message

    fun create(message: Message): Message

    fun sendMessage(message: Message): Boolean

    fun onRedisMessage(redisPayload: String)
}
