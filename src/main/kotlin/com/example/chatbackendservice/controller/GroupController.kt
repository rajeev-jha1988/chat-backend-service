package com.example.chatbackendservice.controller

import com.example.chatbackendservice.dto.GroupDto
import com.example.chatbackendservice.dto.GroupMember
import com.example.chatbackendservice.service.GroupService
import com.example.chatbackendservice.service.MembershipService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/groups")
class GroupController(
    private val groupService: GroupService,
    private val membershipService: MembershipService,
) {
    @PostMapping
    fun createGroup(
        @RequestBody groupDto: GroupDto,
    ) {
        groupService.create(groupDto)
    }

    @PostMapping("/members")
    fun createGroupMembership(
        @RequestBody groupMember: GroupMember,
    ) {
        membershipService.addMember(groupId = groupMember.groupId, userId = groupMember.userId)
    }
}
