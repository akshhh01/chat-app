package com.chat.app.controller;

import com.chat.app.dto.ChatMessageDTO;
import com.chat.app.dto.UserStatusDTO;
import com.chat.app.service.ChatService;
import com.chat.app.service.EncryptionService;
import com.chat.app.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatRestController {
    
    private final ChatService chatService;
    private final UserStatusService userStatusService;
    private final EncryptionService encryptionService;
    
    @GetMapping("/history/{roomId}")
    public ResponseEntity<List<ChatMessageDTO>> getChatHistory(@PathVariable String roomId) {
        String encryptionKey = "1234567890123456"; // In production, use proper key management
        return ResponseEntity.ok(chatService.getChatHistory(roomId, encryptionKey));
    }
    
    @GetMapping("/user/status/{userId}")
    public ResponseEntity<UserStatusDTO> getUserStatus(@PathVariable String userId) {
        return ResponseEntity.ok(userStatusService.getUserStatus(userId));
    }
    
    @GetMapping("/encryption/key")
    public ResponseEntity<String> generateEncryptionKey() {
        try {
            return ResponseEntity.ok(encryptionService.generateKey());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
