package com.chat.app.model;

import com.chat.app.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = true)
    private String password;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    private String profilePicture;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime lastSeen;
    
    @Enumerated(EnumType.STRING)
    private UserStatus status;
    
    @Column(name = "auth_provider")
    private String authProvider; // "local" or "google"
    
    @Column(name = "google_id")
    private String googleId;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = UserStatus.OFFLINE;
        if (authProvider == null) {
            authProvider = "local";
        }
    }
}
