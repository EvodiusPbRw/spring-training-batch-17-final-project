package com.bootcamp.batch17.product_service.aspect;

import com.bootcamp.batch17.product_service.domain.constant.KafkaConstant;
import com.bootcamp.batch17.product_service.domain.constant.RedisConstant;
import com.bootcamp.batch17.product_service.domain.dto.message.ProductViewMessage;
import com.bootcamp.batch17.product_service.domain.dto.response.ResReadPokemonDto;
import com.bootcamp.batch17.product_service.producer.KafkaProducer;
import com.bootcamp.batch17.product_service.utils.DateHelper;
import com.bootcamp.batch17.product_service.utils.RedisKeyHelper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
@Order(1)
public class PokemonTrackingAspect {
    private final RedisKeyHelper redisKeyHelper;
    private final KafkaProducer<ProductViewMessage> kafkaProducer;
    private final RedisTemplate<String, Object> redisTemplate;

    @AfterReturning(
        pointcut = "execution(* com.bootcamp.batch17.product_service.service.impl.ProductServiceImpl.findById(..))",
        returning = "result"
    )
    public void trackTrending(JoinPoint joinPoint, Object result) {
        if (result instanceof ResReadPokemonDto pokemon) {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            Integer userId = null;

            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String userIdHeader = request.getHeader("X-User-Id");
                if (userIdHeader != null) {
                    userId = Integer.parseInt(userIdHeader);
                }
            }

            ProductViewMessage message = new ProductViewMessage(
                userId,
                pokemon.getId(),
                DateHelper.now()
            );

            kafkaProducer.sendMessage(KafkaConstant.TOPIC_PRODUCT_VIEW, message);
        }
    }
}