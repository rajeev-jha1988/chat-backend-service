package com.example.chatbackendservice.service.impl

import com.example.chatbackendservice.dto.GroupDto
import com.example.chatbackendservice.enums.GroupType
import com.example.chatbackendservice.model.Group
import com.example.chatbackendservice.repository.GroupRepository
import com.example.chatbackendservice.service.GroupService
import org.springframework.stereotype.Service

@Service
class GroupServiceImpl(
    val groupRepository: GroupRepository,
) : GroupService {
    override fun findByGroupId(groupId: Long): Group? = groupRepository.findById(groupId).orElse(null)

    override fun create(group: GroupDto): Group {
        val group = Group(name = group.name, type = GroupType.DM.name)
        groupRepository.save(group)
        return group
    }
}
