package com.bootcamp.batch17.sse_service.consumer;

import com.bootcamp.batch17.sse_service.domain.constant.CommonConstant;
import com.bootcamp.batch17.sse_service.domain.constant.KafkaConstant;
import com.bootcamp.batch17.sse_service.domain.dto.message.PokemonTrendingTopFiveMessage;
import com.bootcamp.batch17.sse_service.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductConsumer {
    private final SseService sseService;

    @KafkaListener(
        id = KafkaConstant.TOPIC_SSE_TRENDING,
        topics = KafkaConstant.TOPIC_SSE_TRENDING,
        containerFactory = "pokemonTrendingTopFiveMessageConcurrentKafkaListenerContainerFactory",
        autoStartup = "true"
    )
    public void processPokemonTrending(PokemonTrendingTopFiveMessage message){
        log.info("Processed -> Topic {}", KafkaConstant.TOPIC_SSE_TRENDING);

        sseService.sendEvent(CommonConstant.KEY_POKEMON_TRENDING, CommonConstant.EVENT_TOP_5_POKEMON_TRENDING, message);
    }
}
