package com.example.chatbackendservice.service.impl

import com.example.chatbackendservice.model.MemberShip
import com.example.chatbackendservice.repository.MembershipRepository
import com.example.chatbackendservice.service.MembershipService
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class MembershipServiceImpl(
    val membershipRepository: MembershipRepository,
) : MembershipService {
    override fun findByGroupId(groupId: Long): List<MemberShip> = membershipRepository.findByGroupId(groupId)

    override fun updateLastSeen(
        userId: Long,
        groupId: Long,
        lastSeen: Instant,
    ): Int = membershipRepository.updateByUserId(userId = userId, lastSeen = lastSeen)

    override fun addMember(
        groupId: Long,
        userId: Long,
    ): MemberShip =
        membershipRepository.save(
            MemberShip(
                userId = userId,
                groupId = groupId,
                lastSeenGroup = Instant.now(),
            ),
        )

    override fun findByUserId(userId: Long): List<MemberShip> = membershipRepository.findByUserId(userId)
}
