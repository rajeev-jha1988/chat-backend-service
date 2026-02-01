package com.example.chatbackendservice.config

import com.example.chatbackendservice.service.MessageService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.connection.RedisStandaloneConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.listener.ChannelTopic
import org.springframework.data.redis.listener.RedisMessageListenerContainer
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer
import org.springframework.data.redis.serializer.StringRedisSerializer
import tools.jackson.databind.ObjectMapper

@Suppress("DEPRECATION")
@Configuration
class RedisConfig {
    // Redis configuration beans would go here

    @Bean
    fun redisConnectionFactory(): LettuceConnectionFactory {
        // Configure and return RedisConnectionFactory
        val redisConfig = RedisStandaloneConfiguration("localhost", 6379)

        val clientConfig =
            LettucePoolingClientConfiguration
                .builder()
                .build()

        val factory = LettuceConnectionFactory(redisConfig, clientConfig)
        factory.afterPropertiesSet() // Initialize the factory
        return factory
    }

    @Bean
    fun redisTemplate(objectMapper: ObjectMapper): RedisTemplate<String, Any> {
        val template = RedisTemplate<String, Any>()
        val stringSerializer = StringRedisSerializer()

        // 2. Use GenericJacksonJsonRedisSerializer (The modern way)
        val jsonSerializer = GenericJacksonJsonRedisSerializer(objectMapper)

        template.connectionFactory = redisConnectionFactory()
        template.keySerializer = stringSerializer
        template.valueSerializer = jsonSerializer
        template.hashKeySerializer = stringSerializer
        template.hashValueSerializer = jsonSerializer
        template.afterPropertiesSet()
        return template
    }

    @Bean fun objectMapper(): ObjectMapper = ObjectMapper()

    @Bean
    fun topic(): ChannelTopic = ChannelTopic("chat_channel")

    @Bean
    fun redisContainer(
        connectionFactory: RedisConnectionFactory,
        messageListener: MessageListenerAdapter,
        topic: ChannelTopic,
    ): RedisMessageListenerContainer {
        val container = RedisMessageListenerContainer()
        container.setConnectionFactory(connectionFactory)

        // THE LINK: Add the listener and associate it with the topic
        container.addMessageListener(messageListener, topic)

        return container
    }

    @Bean
    fun messageListener(messageService: MessageService): MessageListenerAdapter {
        // chatService is your @Service that has the onRedisMessage(message: String) function
        val adapter = MessageListenerAdapter(messageService, "onRedisMessage")
        adapter.setSerializer(StringRedisSerializer())
        // adapter.serializer = StringRedisSerializer()

        return adapter
    }
}
