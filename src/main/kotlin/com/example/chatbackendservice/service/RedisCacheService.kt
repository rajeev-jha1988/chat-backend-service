package com.example.chatbackendservice.service

interface RedisCacheService {
    fun <T> storeIn(
        prefix: String,
        key: String,
        value: T,
        ttl: Long,
    ): T

    fun removeByKey(
        prefix: String,
        key: String,
    )

    fun getValue(
        prefix: String,
        key: String,
    ): Any?
}
