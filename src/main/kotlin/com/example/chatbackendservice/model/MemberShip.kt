package com.example.chatbackendservice.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "memberships")
data class MemberShip(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Column(name = "group_id", nullable = false)
    val groupId: Long,
    @Column(name = "user_id", nullable = false)
    val userId: Long,
    @Column(name = "last_seen_group", nullable = true)
    val lastSeenGroup: Instant? = null,
)
