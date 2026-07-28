package com.bootcamp.batch17.product_service.consumer;

import com.bootcamp.batch17.product_service.domain.constant.KafkaConstant;
import com.bootcamp.batch17.product_service.domain.constant.RedisConstant;
import com.bootcamp.batch17.product_service.domain.dto.message.PokemonTrendingTopFiveMessage;
import com.bootcamp.batch17.product_service.domain.dto.message.ProductViewMessage;
import com.bootcamp.batch17.product_service.producer.KafkaProducer;
import com.bootcamp.batch17.product_service.utils.RedisKeyHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductConsumer {
    private final RedisKeyHelper redisKeyHelper;
    private final StringRedisTemplate stringRedisTemplate;
    private final KafkaProducer<PokemonTrendingTopFiveMessage> kafkaProducer;

    @KafkaListener(
        id = KafkaConstant.TOPIC_PRODUCT_VIEW,
        topics = KafkaConstant.TOPIC_PRODUCT_VIEW,
        containerFactory = "productViewMessageConcurrentKafkaListenerContainerFactory",
        autoStartup = "true"
    )
    public void processProductView(ProductViewMessage message) {
        String trendingKey = redisKeyHelper.generateKey(RedisConstant.POKEMON_TRENDING, "global");
        stringRedisTemplate.opsForZSet().incrementScore(trendingKey, message.getPokemonName(), 1);

        Set<ZSetOperations.TypedTuple<String>> topRanked =
                stringRedisTemplate.opsForZSet().reverseRangeWithScores(trendingKey, 0, 4);

        List<PokemonTrendingTopFiveMessage.PokemonTrendingStatistic> stats = topRanked.stream()
                .map(tuple -> PokemonTrendingTopFiveMessage.PokemonTrendingStatistic.builder()
                        .pokemon(tuple.getValue())
                        .score(Objects.requireNonNull(tuple.getScore()).intValue())
                        .build())
                .collect(Collectors.toList());

        PokemonTrendingTopFiveMessage finalMessage = PokemonTrendingTopFiveMessage.builder()
                .top5(stats)
                .build();

        kafkaProducer.sendMessage(KafkaConstant.TOPIC_SSE_TRENDING, finalMessage);

        if (message.getUserId() != null) {
            String historyKey = redisKeyHelper.generateKey(RedisConstant.USER_HISTORY, message.getUserId().toString());
            stringRedisTemplate.opsForList().remove(historyKey, 0, message.getPokemonId());
            stringRedisTemplate.opsForList().leftPush(historyKey, message.getPokemonId());
            stringRedisTemplate.opsForList().trim(historyKey, 0, 4);
        }

        log.info("Processed view for Pokemon: {} by User: {}", message.getPokemonId(), message.getUserId());
    }
}
