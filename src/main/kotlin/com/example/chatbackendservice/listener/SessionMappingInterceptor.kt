package com.example.chatbackendservice.listener

import com.example.chatbackendservice.constants.GROUP_USER_MAPPING
import com.example.chatbackendservice.constants.USER_WEBSOCKET_MAPPING
import com.example.chatbackendservice.service.MembershipService
import org.springframework.messaging.Message
import org.springframework.messaging.MessageChannel
import org.springframework.messaging.simp.stomp.StompCommand
import org.springframework.messaging.simp.stomp.StompHeaderAccessor
import org.springframework.messaging.support.ChannelInterceptor
import org.springframework.messaging.support.MessageHeaderAccessor
import org.springframework.stereotype.Component
import java.security.Principal

@Component
class SessionMappingInterceptor(
    val membershipService: MembershipService,
) : ChannelInterceptor {
    override fun preSend(
        message: Message<*>,
        channel: MessageChannel,
    ): Message<*>? {
        val accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor::class.java)!!

        if (StompCommand.CONNECT == accessor.command) {
            val userIdStr = accessor.getNativeHeader("user-id")?.firstOrNull()
            val sessionId = accessor.sessionId

            if (userIdStr != null && sessionId != null) {
                val userId = userIdStr.toLong()

                // 1. Update in-memory session mapping
                USER_WEBSOCKET_MAPPING[userId] = sessionId

                // 2. Refresh Group Mappings
                membershipService.findByUserId(userId).forEach {
                    GROUP_USER_MAPPING
                        .computeIfAbsent(it.groupId) { mutableSetOf() }
                        .add(userId)
                }

                // 3. Set the Principal
                // This 'userIdStr' is what convertAndSendToUser(userIdStr, ...) looks for
                accessor.user = SimplePrincipal(userIdStr)
                accessor.setLeaveMutable(true)

                println("User $userId connected on session $sessionId")
            }
        }
        return message
    }

    // Inner class that implements Principal
    private class SimplePrincipal(
        private val name: String,
    ) : Principal {
        override fun getName(): String = name
    }
}
