package com.example.chatbackendservice.dto

import com.example.chatbackendservice.model.Message
import java.io.Serializable

data class RedisChatPayload(
    val serverInstanceId: String,
    val chatMessage: Message,
) : Serializable
