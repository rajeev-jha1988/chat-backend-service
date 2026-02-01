package com.example.chatbackendservice.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.UUID

@Configuration
class InstanceConfig {
    @Bean
    fun serverInstanceId(): String {
        // Generates something like "chat-server-550e8400-e29b..."
        return "chat-server-${UUID.randomUUID()}"
    }
}
