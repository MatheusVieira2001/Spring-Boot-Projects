package com.microservico.matheus.config;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservico.matheus.dto.ProdutoCardapioResponse;

@Configuration
@EnableCaching
public class CacheConfig {
    @Bean
    RedisCacheConfiguration redisCacheConfiguration(
            @Value("${spring.cache.redis.time-to-live:10m}") Duration timeToLive) {
        ObjectMapper objectMapper = new ObjectMapper();
        JavaType catalogType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, ProdutoCardapioResponse.class);
        Jackson2JsonRedisSerializer<List<ProdutoCardapioResponse>> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, catalogType);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(timeToLive)
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(serializer));
    }
}
