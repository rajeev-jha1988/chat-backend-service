package com.example.chatbackendservice.service

import com.example.chatbackendservice.model.User
import com.example.chatbackendservice.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserServiceImpl(
    val userRepository: UserRepository,
) : UserService {
    override fun findByUsername(username: String): User? = userRepository.findByUserName(username)
}
