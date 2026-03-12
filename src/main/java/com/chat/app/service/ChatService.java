package com.chat.app.service;

import com.chat.app.dto.ChatMessageDTO;
import com.chat.app.enums.MessageStatus;
import com.chat.app.model.ChatMessage;
import com.chat.app.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {
    
    private final ChatMessageRepository messageRepository;
    private final EncryptionService encryptionService;
    
    public ChatMessageDTO saveMessage(ChatMessageDTO messageDTO, String encryptionKey) {
        try {
            String encrypted = encryptionService.encrypt(messageDTO.getContent(), encryptionKey);
            ChatMessage message = ChatMessage.builder()
                .senderId(messageDTO.getSenderId())
                .receiverId(messageDTO.getReceiverId())
                .encryptedContent(encrypted)
                .timestamp(Instant.now())
                .status(MessageStatus.SENT)
                .type(messageDTO.getType())
                .roomId(messageDTO.getRoomId())
                .build();
            
            ChatMessage saved = messageRepository.save(message);
            return convertToDTO(saved, null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt and save message", e);
        }
    }
    
    public List<ChatMessageDTO> getChatHistory(String roomId, String encryptionKey) {
        List<ChatMessage> messages = messageRepository.findByRoomIdOrderByTimestampAsc(roomId);
        return messages.stream()
            .map(msg -> convertToDTO(msg, encryptionKey))
            .collect(Collectors.toList());
    }
    
    public void updateMessageStatus(Long messageId, MessageStatus status) {
        messageRepository.findById(messageId).ifPresent(message -> {
            message.setStatus(status);
            messageRepository.save(message);
        });
    }
    
    private ChatMessageDTO convertToDTO(ChatMessage message, String encryptionKey) {
        String decryptedContent = null;
        if (encryptionKey != null) {
            try {
                decryptedContent = encryptionService.decrypt(message.getEncryptedContent(), encryptionKey);
            } catch (Exception e) {
                decryptedContent = "[Encrypted]";
            }
        }
        
        return ChatMessageDTO.builder()
            .id(message.getId())
            .senderId(message.getSenderId())
            .receiverId(message.getReceiverId())
            .content(decryptedContent)
            .encryptedContent(message.getEncryptedContent())
            .status(message.getStatus())
            .type(message.getType())
            .roomId(message.getRoomId())
            .build();
    }
}
