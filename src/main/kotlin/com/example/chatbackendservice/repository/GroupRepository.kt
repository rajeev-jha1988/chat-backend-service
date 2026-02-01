package com.example.chatbackendservice.repository

import com.example.chatbackendservice.model.Group
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface GroupRepository : JpaRepository<Group, Long> {
    fun findByName(name: String): Group?

    fun id(id: Long): MutableList<Group>
}
