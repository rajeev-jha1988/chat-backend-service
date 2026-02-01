package com.example.chatbackendservice.dto

data class GroupDto(
    val userId: Long,
    val name: String,
)

data class GroupMember(
    val userId: Long,
    val groupId: Long,
)
