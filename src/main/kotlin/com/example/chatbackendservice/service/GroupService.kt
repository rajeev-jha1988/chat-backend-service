package com.example.chatbackendservice.service

import com.example.chatbackendservice.dto.GroupDto
import com.example.chatbackendservice.model.Group

interface GroupService {
    fun findByGroupId(groupId: Long): Group?

    fun create(group: GroupDto): Group
}
