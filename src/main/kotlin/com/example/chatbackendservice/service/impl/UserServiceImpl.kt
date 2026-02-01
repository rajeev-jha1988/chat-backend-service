package com.example.chatbackendservice.service.impl

import com.example.chatbackendservice.model.User
import com.example.chatbackendservice.repository.UserRepository
import com.example.chatbackendservice.service.UserService
import org.springframework.stereotype.Service

@Service
class UserServiceImpl(
    val userRepository: UserRepository,
) : UserService {
    override fun findByUsername(username: String): User? = userRepository.findByUserName(username)
}
