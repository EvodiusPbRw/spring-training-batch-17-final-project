package com.bootcamp.batch17.chat_service.presentation.websocket.listener;


import com.bootcamp.batch17.chat_service.domain.message.MessageType;
import com.bootcamp.batch17.chat_service.presentation.websocket.dto.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final SimpMessageSendingOperations messagingTemplate;

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        Long userId = (Long) headerAccessor.getSessionAttributes().get("idUser");

        if (userId != null) {
            log.info("User disconnected: {}", userId);
            var leaveMessage = ChatMessage.builder()
                    .type(MessageType.LEAVE)
                    .sender(userId.toString())
                    .build();
            messagingTemplate.convertAndSend("/topic/public", leaveMessage);
        }
    }

}
