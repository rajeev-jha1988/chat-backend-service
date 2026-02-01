package com.example.chatbackendservice.repository

import com.example.chatbackendservice.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long> {
    fun findByUserName(username: String): User?
}
