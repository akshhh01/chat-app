package com.chat.app.controller;

import com.chat.app.dto.ChatRoomDTO;
import com.chat.app.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatRoomController {
    
    private final ChatRoomService chatRoomService;
    
    @GetMapping("/{username}")
    public ResponseEntity<List<ChatRoomDTO>> getUserRooms(@PathVariable String username) {
        return ResponseEntity.ok(chatRoomService.getUserChatRooms(username));
    }
    
    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> createOrGetRoom(
            @RequestParam String user1) {
        String roomId = chatRoomService.getOrCreateChatRoom(user1);
        return ResponseEntity.ok(Map.of("roomId", roomId));
    }
}
