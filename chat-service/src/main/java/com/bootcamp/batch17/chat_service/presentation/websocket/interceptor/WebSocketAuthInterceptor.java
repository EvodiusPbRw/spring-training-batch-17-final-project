package com.bootcamp.batch17.chat_service.presentation.websocket.interceptor;

import com.bootcamp.batch17.chat_service.domain.constant.RedisConstant;
import com.bootcamp.batch17.chat_service.domain.message.RedisSessionMessage;
import com.bootcamp.batch17.chat_service.utils.RedisKeyHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisKeyHelper redisKeyHelper;
    private final ObjectMapper objectMapper;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String sessionId = accessor.getFirstNativeHeader("X-Session-Id");

            if (sessionId == null || sessionId.isEmpty()) {
                log.warn("WebSocket CONNECT - No sessionId found in headers");
                throw new MessageDeliveryException("Missing sessionId");
            }

            String fullKey = redisKeyHelper.generateKey(RedisConstant.AUTH_SESSION, sessionId);
            String sessionDataJson = stringRedisTemplate.opsForValue().get(fullKey);

            if (sessionDataJson == null) {
                log.warn("WebSocket CONNECT - Session not found or expired in Redis: {}", sessionId);
                throw new MessageDeliveryException("Session expired or invalid");
            }

            try {
                RedisSessionMessage sessionData = objectMapper.readValue(sessionDataJson, RedisSessionMessage.class);

                Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
                if (sessionAttributes != null) {
                    sessionAttributes.put("userId", sessionData.getId());
                    sessionAttributes.put("userName", sessionData.getName());
                    sessionAttributes.put("email", sessionData.getEmail());
                }

                log.info("WebSocket Authenticated: User {} (ID: {})", sessionData.getName(), sessionData.getId());

            } catch (JsonProcessingException e) {
                log.error("WebSocket CONNECT - Failed to parse session data", e);
                throw new MessageDeliveryException("Internal authentication error");
            }
        }

        return message;
    }
}