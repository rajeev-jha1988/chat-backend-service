package com.example.chatbackendservice.service.impl

import com.example.chatbackendservice.constants.GROUP_USER_MAPPING
import com.example.chatbackendservice.constants.USER_WEBSOCKET_MAPPING
import com.example.chatbackendservice.dto.RedisChatPayload
import com.example.chatbackendservice.model.Message
import com.example.chatbackendservice.repository.MessageRepository
import com.example.chatbackendservice.service.MessageService
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.messaging.simp.SimpMessageHeaderAccessor
import org.springframework.messaging.simp.SimpMessageType
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper

@Service
class MessageServiceImpl(
    val messageRepository: MessageRepository,
    private val messagingTemplate: SimpMessagingTemplate,
    private val redisTemplate: RedisTemplate<String, Any>,
    private val objectMapper: ObjectMapper,
    @Value("#{serverInstanceId}") private val myServerId: String,
) : MessageService {
    override fun findByGroupId(groupId: Long): List<Message> = messageRepository.findByGroupId(groupId)

    override fun findByMessageId(messageId: Long): Message = messageRepository.findById(messageId).orElse(null)

    override fun create(message: Message): Message {
        messageRepository.save(message)
        return message
    }

    @Transactional
    override fun sendMessage(message: Message): Boolean {
        create(message)
        sendMessageToLocalUser(message)

        val payload = RedisChatPayload(myServerId, message)
        redisTemplate.convertAndSend(
            "chat_channel",
            payload,
        )

        return true
    }

    fun sendMessageToLocalUser(message: Message) {
        GROUP_USER_MAPPING[message.groupId]?.forEach { user ->
            if (user != message.senderId) {
                USER_WEBSOCKET_MAPPING[user]?.let { session ->
                    run {
                        sendToSpecificSession(user, session, message.text)
                        print("Message sent to users who has connected with same machine!")
                    }
                }
            }
        }
    }

    fun sendToSpecificSession(
        userId: Long,
        sessionId: String,
        payload: Any,
    ) {
        val headerAccessor = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE) // Add MESSAGE type
        headerAccessor.sessionId = sessionId
        headerAccessor.setLeaveMutable(true)

        // Option A: Use the User-Destination (Best for Private/Group Chat reliability)
        // Client subscribes to: /user/queue/messages
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/queue/messages",
            payload,
            headerAccessor.messageHeaders,
        )
    }

    override fun onRedisMessage(redisPayload: String) {
        val payload = objectMapper.readValue(redisPayload, RedisChatPayload::class.java)

        if (payload.serverInstanceId == myServerId) {
            println("Message ignored: Sent from this machine.")
            return
        }

        sendMessageToLocalUser(payload.chatMessage)
        print("Message sent to users who has connected with other machine!")
    }
}
