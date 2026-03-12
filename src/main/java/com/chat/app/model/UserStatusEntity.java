package com.chat.app.model;

import com.chat.app.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_status")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusEntity {
    
    @Id
    private String userId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;
    
    @Column(nullable = false)
    private LocalDateTime lastSeen;
}
