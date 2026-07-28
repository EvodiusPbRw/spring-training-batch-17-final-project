package com.bootcamp.batch17.chat_service.presentation.websocket.controller;

import com.bootcamp.batch17.chat_service.domain.message.MessageType;
import com.bootcamp.batch17.chat_service.presentation.websocket.dto.ChatMessage;
import com.bootcamp.batch17.chat_service.usecase.ChatMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatController {
    private final ChatMessageService chatMessageService;

    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        String userName = (String) headerAccessor.getSessionAttributes().get("userName");
        chatMessage.setSender(userName);

        return chatMessageService.sendMessage(chatMessage);
    }

    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload(required = false) String body,
                               SimpMessageHeaderAccessor headerAccessor) {
        String userName = (String) headerAccessor.getSessionAttributes().get("userName");

        ChatMessage joinMessage = ChatMessage.builder()
                .type(MessageType.JOIN)
                .sender(userName)
                .build();

        chatMessageService.addUser(joinMessage);
        return joinMessage;
    }
}
