package com.example.chatbackendservice.constants

import java.util.concurrent.ConcurrentHashMap

// USER1 - WS1, USER 2- WS1
val USER_WEBSOCKET_MAPPING = ConcurrentHashMap<Long, String>()

// G1 -> U1,U2,U3 only keep the mapping if user has connected on this machine
val GROUP_USER_MAPPING = ConcurrentHashMap<Long, MutableSet<Long>>()
