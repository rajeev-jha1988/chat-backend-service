package com.example.chatbackendservice.repository

import com.example.chatbackendservice.model.Message
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MessageRepository : JpaRepository<Message, Long> {
    fun findByGroupId(groupId: Long): List<Message>
}
