package com.example.chatbackendservice.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.io.Serializable
import java.time.Instant

@Table(name = "messages")
@Entity
data class Message(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Column(name = "text")
    val text: String,
    @Column(name = "group_id")
    val groupId: Long,
    @Column(name = "sender_id")
    val senderId: Long,
    @Column(name = "created_at")
    val createdAt: Instant,
    @Column(name = "attachment_id", nullable = true)
    val attachmentId: Long? = null,
) : Serializable

data class Attachment(
    val id: Long,
    val url: String,
    val fileName: String,
    val fileSize: Long,
    val fileType: String,
) : Serializable
