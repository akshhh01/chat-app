package com.chat.app.dto;

import java.time.Instant;

import com.chat.app.enums.MessageStatus;
import com.chat.app.enums.MessageType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDTO {
    private Long id;
    private String senderId;
    private String receiverId;
    private String content;
    private String encryptedContent;
    private String timestamp;
    private MessageStatus status;
    private MessageType type;
    private String roomId;
}
