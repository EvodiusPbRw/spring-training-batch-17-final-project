package com.bootcamp.batch17.product_service.config;

import com.bootcamp.batch17.product_service.domain.constant.RedisConstant;
import com.bootcamp.batch17.product_service.domain.dto.response.ResReadPokemonDto;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.*;
import redis.clients.jedis.JedisPoolConfig;

import java.time.Duration;
import java.util.List;

@Slf4j
@Configuration
public class RedisConfig {

    @Value("${spring.cache.host:localhost}")
    private String redisHost;

    @Value("${spring.cache.username}")
    private String redisUsername;

    @Value("${spring.cache.password}")
    private String redisPassword;

    @Value("${spring.cache.port:6379}")
    private int redisPort;

    @Value("${spring.cache.isCredential:false}")
    private boolean isCredential;

    @Value("${spring.cache.prefix}")
    private String cachePrefix;

    @Value("${spring.cache.default-ttl:60}")
    private long defaultTimeToLiveMinutes;

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        var serverConfig = config.useSingleServer()
                .setAddress("redis://" + redisHost + ":" + redisPort);

        if (isCredential) {
            serverConfig.setPassword(redisPassword)
                    .setUsername(redisUsername);
        }
        return Redisson.create(config);
    }

    @Bean
    public JedisConnectionFactory connectionFactory() {
        RedisStandaloneConfiguration conf = new RedisStandaloneConfiguration(redisHost, redisPort);
        if (isCredential) {
            conf.setUsername(redisUsername);
            conf.setPassword(RedisPassword.of(redisPassword));
        }

        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(100);
        poolConfig.setMaxIdle(80);
        poolConfig.setMinIdle(20);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestWhileIdle(false);

        JedisClientConfiguration jedisClientConfig = JedisClientConfiguration.builder()
                .connectTimeout(Duration.ofMillis(15000))
                .readTimeout(Duration.ofMillis(15000))
                .usePooling().poolConfig(poolConfig)
                .build();

        return new JedisConnectionFactory(conf, jedisClientConfig);
    }

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer(
        ObjectMapper redisObjectMapper
    ) {
        return builder -> {
            RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                    .entryTtl(Duration.ofMinutes(defaultTimeToLiveMinutes))
                    .computePrefixWith(cacheName -> cachePrefix + ":" + cacheName + ":")
                    .disableCachingNullValues();

            builder
                    .withCacheConfiguration(
                        RedisConstant.POKEMON_LIST,
                        createListCacheConfig(
                            defaultConfig, redisObjectMapper, defaultTimeToLiveMinutes,
                            ResReadPokemonDto.class
                        )
                    )
                    .withCacheConfiguration(
                        RedisConstant.POKEMON_DETAIL,
                        createCacheConfig(
                            defaultConfig, redisObjectMapper, defaultTimeToLiveMinutes,
                            ResReadPokemonDto.class
                        )
                    );

        };
    }

    private <T> RedisCacheConfiguration createCacheConfig(
            RedisCacheConfiguration baseConfig,
            ObjectMapper mapper,
            Long ttlMinutes,
            Class<T> type
    ) {
        return baseConfig
                .entryTtl(Duration.ofMinutes(ttlMinutes))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new Jackson2JsonRedisSerializer<>(mapper, type)
                        )
                );
    }

    private <T> RedisCacheConfiguration createListCacheConfig(
            RedisCacheConfiguration baseConfig,
            ObjectMapper mapper,
            Long ttlMinutes,
            Class<T> elementType
    ) {
        JavaType type = mapper.getTypeFactory().constructCollectionType(List.class, elementType);

        return baseConfig
                .entryTtl(Duration.ofMinutes(ttlMinutes))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new Jackson2JsonRedisSerializer<>(mapper, type)
                        )
                );
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(JedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }
}
