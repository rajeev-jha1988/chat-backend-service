package com.example.chatbackendservice.service.impl

import com.example.chatbackendservice.service.RedisCacheService
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.util.concurrent.TimeUnit

@Service
class RedisCacheServiceImpl(
    private val redisTemplate: RedisTemplate<String, Any>,
) : RedisCacheService {
    override fun <T> storeIn(
        prefix: String,
        key: String,
        value: T,
        ttl: Long,
    ): T {
        val fullKey = "$prefix::$key"
        if (ttl > 0) {
            redisTemplate.opsForValue().set(fullKey, value!!, ttl, TimeUnit.SECONDS)
        } else {
            redisTemplate.opsForValue().set(fullKey, value!!)
        }
        return value
    }

    override fun removeByKey(
        prefix: String,
        key: String,
    ) {
        val fullKey = "$prefix::$key"
        redisTemplate.delete(fullKey)
    }

    override fun getValue(
        prefix: String,
        key: String,
    ): Any? {
        val fullKey = "$prefix::$key"
        return redisTemplate.opsForValue().get(fullKey)
    }
}
