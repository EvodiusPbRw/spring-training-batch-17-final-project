package com.bootcamp.batch17.product_service.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducer<T> {

    private final KafkaTemplate<String, T> kafkaTemplate;

    public void sendMessage(String topic, T message) {
        log.info("Sending topic {} with message {}", topic, message);
        kafkaTemplate.send(topic, message);
    }
}