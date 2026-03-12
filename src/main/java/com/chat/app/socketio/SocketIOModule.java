package com.chat.app.socketio;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.ConnectListener;
import com.corundumstudio.socketio.listener.DisconnectListener;
import com.chat.app.dto.ChatMessageDTO;
import com.chat.app.dto.TypingIndicatorDTO;
import com.chat.app.service.ChatService;
import lombok.extern.slf4j.Slf4j;

import org.checkerframework.checker.units.qual.m;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SocketIOModule implements CommandLineRunner {
    
    private final SocketIOServer server;
    private final ChatService chatService;
    private final Map<String, String> userSessions = new ConcurrentHashMap<>();
    
    @Autowired
    public SocketIOModule(SocketIOServer server, ChatService chatService) {
        this.server = server;
        this.chatService = chatService;
    }
    
    @Override
    public void run(String... args) {
        server.addConnectListener(onConnected());
        server.addDisconnectListener(onDisconnected());
        
        // Listen for user join
        server.addEventListener("join", String.class, (client, username, ackSender) -> {
            log.info("User joined: {}", username);
            System.err.println(client);
            userSessions.put(client.getSessionId().toString(), username);
            client.set("username", username);
            
            // Broadcast user online status
            server.getBroadcastOperations().sendEvent("user_online", username);
            
            // Send online users list
            server.getBroadcastOperations().sendEvent("online_users", userSessions.values());
        });
        
        // Listen for messages
        server.addEventListener("send_message", ChatMessageDTO.class, (client, message, ackSender) -> {
            String username = client.get("username");
            log.info("Message from {}: {}", username, message.getContent());
            System.err.println(message);
            message.setSenderId(username);
            ChatMessageDTO saved = chatService.saveMessage(message, "1234567890123456");
            
            // Broadcast message to all clients
            server.getBroadcastOperations().sendEvent("new_message", saved);
        });
        
        // Listen for typing indicators
        server.addEventListener("typing", TypingIndicatorDTO.class, (client, typing, ackSender) -> {
            String username = client.get("username");
            typing.setUserId(username);
            
            // Broadcast typing status
            server.getBroadcastOperations().sendEvent("user_typing", typing);
        });
        
        server.start();
        log.info("Socket.IO server started on port: {}", server.getConfiguration().getPort());
    }
    
    private ConnectListener onConnected() {
        return client -> {
            log.info("Client connected: {}", client.getSessionId());
        };
    }
    
    private DisconnectListener onDisconnected() {
        return client -> {
            String username = client.get("username");
            if (username != null) {
                log.info("User disconnected: {}", username);
                userSessions.remove(client.getSessionId().toString());
                
                // Broadcast user offline status
                server.getBroadcastOperations().sendEvent("user_offline", username);
                server.getBroadcastOperations().sendEvent("online_users", userSessions.values());
            }
        };
    }
}
