package com.chat.app.service;

import com.chat.app.dto.ChatRoomDTO;
import com.chat.app.dto.UserDTO;
import com.chat.app.model.ChatRoom;
import com.chat.app.repository.ChatRoomRepository;
import com.chat.app.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatRoomService {
    
    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository messageRepository;
    private final UserService userService;
    
    public String getOrCreateChatRoom(String user1, String user2) {
    	
        return chatRoomRepository.findByTwoUsers(user1, user2)
            .map(ChatRoom::getRoomId)
            .orElseGet(() -> createChatRoom(user1, user2));
    }
    
    private String createChatRoom(String user1, String user2) {
        String roomId = UUID.randomUUID().toString();
        
        ChatRoom chatRoom = ChatRoom.builder()
            .roomId(roomId)
            .user1Id(user1)
            .user2Id(user2)
            .build();
        
        chatRoomRepository.save(chatRoom);
        return roomId;
    }
    
    public List<ChatRoomDTO> getUserChatRooms(String username) {
        List<ChatRoom> rooms = chatRoomRepository.findByUserId(username);
        
        return rooms.stream()
            .map(room -> {
                String otherUsername = room.getUser1Id().equals(username) 
                    ? room.getUser2Id() 
                    : room.getUser1Id();
                
                UserDTO otherUser = userService.getUserByUsername(otherUsername);
                
                // Get last message (simplified - you can enhance this)
                var messages = messageRepository.findByRoomIdOrderByTimestampAsc(room.getRoomId());
                String lastMessage = messages.isEmpty() ? "" : messages.get(messages.size() - 1).getEncryptedContent();
                
                return ChatRoomDTO.builder()
                    .id(room.getId())
                    .roomId(room.getRoomId())
                    .otherUser(otherUser)
                    .lastMessage(lastMessage)
                    .lastMessageAt(room.getLastMessageAt())
                    .unreadCount(0) // TODO: Implement unread count
                    .build();
            })
            .collect(Collectors.toList());
    }
}
