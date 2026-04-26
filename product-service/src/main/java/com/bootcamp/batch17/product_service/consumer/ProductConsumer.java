package com.bootcamp.batch17.product_service.consumer;

import com.bootcamp.batch17.product_service.domain.constant.KafkaConstant;
import com.bootcamp.batch17.product_service.domain.constant.RedisConstant;
import com.bootcamp.batch17.product_service.domain.dto.message.ProductViewMessage;
import com.bootcamp.batch17.product_service.utils.RedisKeyHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductConsumer {
    private final RedisKeyHelper redisKeyHelper;
    private final StringRedisTemplate stringRedisTemplate;

    @KafkaListener(
        id = KafkaConstant.TOPIC_PRODUCT_VIEW,
        topics = KafkaConstant.TOPIC_PRODUCT_VIEW,
        containerFactory = "productViewMessageConcurrentKafkaListenerContainerFactory",
        autoStartup = "true"
    )
    public void processProductView(ProductViewMessage message) {
        String trendingKey = redisKeyHelper.generateKey(RedisConstant.POKEMON_TRENDING, "global");
        stringRedisTemplate.opsForZSet().incrementScore(trendingKey, message.getPokemonId(), 1);

        if (message.getUserId() != null) {
            String historyKey = redisKeyHelper.generateKey(RedisConstant.USER_HISTORY, message.getUserId().toString());
            stringRedisTemplate.opsForList().remove(historyKey, 0, message.getPokemonId());
            stringRedisTemplate.opsForList().leftPush(historyKey, message.getPokemonId());
            stringRedisTemplate.opsForList().trim(historyKey, 0, 4);
        }

        log.info("Processed view for Pokemon: {} by User: {}", message.getPokemonId(), message.getUserId());
    }
}
