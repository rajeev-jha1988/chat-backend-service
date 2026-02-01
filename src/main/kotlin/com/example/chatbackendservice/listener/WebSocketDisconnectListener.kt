package com.example.chatbackendservice.listener

import com.example.chatbackendservice.constants.GROUP_USER_MAPPING
import com.example.chatbackendservice.constants.USER_WEBSOCKET_MAPPING
import com.example.chatbackendservice.repository.MembershipRepository
import org.springframework.context.event.EventListener
import org.springframework.messaging.simp.stomp.StompHeaderAccessor
import org.springframework.stereotype.Component
import org.springframework.web.socket.messaging.SessionDisconnectEvent
import java.time.Instant

@Component
class WebSocketDisconnectListener(
    val membershipRepository: MembershipRepository,
) {
    @EventListener
    fun handleWebSocketDisconnectListener(eventListener: SessionDisconnectEvent) {
        val headerAccessor = StompHeaderAccessor.wrap(eventListener.message)
        val userId = headerAccessor.user?.name
        if (userId != null) {
            // 1. Remove from your local "Active Users" Map/Redis
            // 2. Update Postgres
            USER_WEBSOCKET_MAPPING.remove(userId.toLong())

            for (group in GROUP_USER_MAPPING.keys) {
                GROUP_USER_MAPPING[group]?.remove(userId.toLong())
                if (GROUP_USER_MAPPING[group]?.isEmpty() == true) {
                    GROUP_USER_MAPPING.remove(group)
                }
            }

            membershipRepository.updateByUserId(lastSeen = Instant.now(), userId = userId.toLong())
            println("User $userId disconnected")
        }
    }
}
