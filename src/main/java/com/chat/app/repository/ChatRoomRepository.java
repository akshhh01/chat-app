package com.chat.app.repository;

import com.chat.app.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    Optional<ChatRoom> findByRoomId(String roomId);
    
    @Query("SELECT c FROM ChatRoom c WHERE c.user1Id = ?1 OR c.user2Id = ?1 ORDER BY c.lastMessageAt DESC")
    List<ChatRoom> findByUserId(String userId);
    
    @Query("SELECT c FROM ChatRoom c WHERE (c.user1Id = ?1 AND c.user2Id = ?2) OR (c.user1Id = ?2 AND c.user2Id = ?1)")
    Optional<ChatRoom> findByTwoUsers(String user1Id, String user2Id);
}
