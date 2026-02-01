package com.example.chatbackendservice.service

import com.example.chatbackendservice.model.User

interface UserService {
    fun findByUsername(username: String): User?
}
