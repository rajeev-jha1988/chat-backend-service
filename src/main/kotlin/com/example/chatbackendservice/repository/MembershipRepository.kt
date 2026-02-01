package com.example.chatbackendservice.repository

import com.example.chatbackendservice.model.MemberShip
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface MembershipRepository : JpaRepository<MemberShip, Long> {
    fun findByGroupId(groupId: Long): List<MemberShip>

    @Modifying
    @Query("update MemberShip m set m.lastSeenGroup = ?1 where m.userId = ?2")
    fun updateByUserId(
        lastSeen: Instant,
        userId: Long,
    ): Int

    fun findByUserId(userId: Long): List<MemberShip>
}
