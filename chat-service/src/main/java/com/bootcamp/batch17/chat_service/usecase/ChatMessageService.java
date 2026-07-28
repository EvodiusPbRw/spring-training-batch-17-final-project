package com.bootcamp.batch17.chat_service.usecase;

import com.bootcamp.batch17.chat_service.presentation.websocket.dto.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatMessageService {
    public ChatMessage sendMessage(ChatMessage chatMessage){
        chatMessage.setContent(chatMessage.getContent());

        return chatMessage;
    }

    public void addUser(ChatMessage chatMessage){

    }
}
