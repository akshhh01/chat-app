package com.chat.app.service;

import com.chat.app.dto.UserStatusDTO;
import com.chat.app.enums.UserStatus;
import com.chat.app.model.UserStatusEntity;
import com.chat.app.repository.UserStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserStatusService {
    
    private final UserStatusRepository userStatusRepository;
    
    public void updateUserStatus(String userId, UserStatus status) {
        UserStatusEntity userStatus = userStatusRepository.findById(userId)
            .orElse(UserStatusEntity.builder()
                .userId(userId)
                .build());
        
        userStatus.setStatus(status);
        userStatus.setLastSeen(LocalDateTime.now());
        userStatusRepository.save(userStatus);
    }
    
    public UserStatusDTO getUserStatus(String userId) {
        return userStatusRepository.findById(userId)
            .map(status -> UserStatusDTO.builder()
                .userId(status.getUserId())
                .status(status.getStatus())
                .lastSeen(status.getLastSeen())
                .build())
            .orElse(null);
    }
}
