package com.bootcamp.batch17.chat_service.presentation.websocket.dto;

import com.bootcamp.batch17.chat_service.domain.message.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessage {
    private MessageType type;
    private String content;
    private String sender;
}
