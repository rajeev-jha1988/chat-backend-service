package com.example.chatbackendservice.controller

import com.example.chatbackendservice.dto.ChatPayload
import com.example.chatbackendservice.model.Message
import com.example.chatbackendservice.service.MessageService
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Controller
import java.time.Instant

@Controller
class ChatController(
    val messageService: MessageService,
) {
    // Client sends to: /app/chat.send
    @MessageMapping("/chat.send")
    fun handleIncomingMessage(
        @Payload request: ChatPayload,
        @Header("user-id") userId: String,
    ) {
        // 1. Save to Postgres Archive + Create Inbox Rows
        // 2. Broadcast to Redis
        messageService.sendMessage(
            Message(
                text = request.message,
                groupId = request.groupId,
                senderId = userId.toLong(),
                createdAt = Instant.now(),
            ),
        )
    }
}
