package com.pablo.rate_limiter.config.redis;

import com.pablo.rate_limiter.config.ratelimit.fixedwindow.LimitHolder;
import com.pablo.rate_limiter.config.ratelimit.slidingwindow.Window;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.*;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, LimitHolder> limitHolderRedisTemplate(RedisConnectionFactory redisConnectionFactory,
            @Qualifier("customObjectMapper") ObjectMapper objectMapper) {
        RedisTemplate<String, LimitHolder> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new JacksonJsonRedisSerializer<>(objectMapper, LimitHolder.class));
        return template;
    }

    @Bean
    public RedisTemplate<String, Window> windowRedisTemplate(RedisConnectionFactory redisConnectionFactory,
            @Qualifier("customObjectMapper") ObjectMapper objectMapper) {
        RedisTemplate<String, Window> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new JacksonJsonRedisSerializer<>(objectMapper, Window.class));
        return template;
    }

    @Bean
    public RedisTemplate<String, Integer> integerRedisTemplate(RedisConnectionFactory redisConnectionFactory,
            @Qualifier("customObjectMapper") ObjectMapper objectMapper) {
        RedisTemplate<String, Integer> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new JacksonJsonRedisSerializer<>(objectMapper, Integer.class));
        return template;
    }
}
