package com.example.chatbackendservice.dto

data class ChatPayload(
    val message: String,
    val groupId: Long,
)
