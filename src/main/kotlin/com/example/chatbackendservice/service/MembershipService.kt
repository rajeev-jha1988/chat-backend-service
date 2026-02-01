package com.example.chatbackendservice.service

import com.example.chatbackendservice.model.MemberShip
import java.time.Instant

interface MembershipService {
    fun findByGroupId(groupId: Long): List<MemberShip>

    fun updateLastSeen(
        userId: Long,
        groupId: Long,
        lastSeen: Instant,
    ): Int

    fun addMember(
        groupId: Long,
        userId: Long,
    ): MemberShip

    fun findByUserId(userId: Long): List<MemberShip>
}
