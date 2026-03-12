package com.chat.app.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chat.app.dto.AuthResponse;
import com.chat.app.dto.LoginRequest;
import com.chat.app.dto.SignupRequest;
import com.chat.app.dto.UserDTO;
import com.chat.app.enums.UserStatus;
import com.chat.app.model.User;
import com.chat.app.repository.UserRepository;
import com.chat.app.utils.JwtUtils;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final GoogleAuthService googleAuthService;
    private final JwtUtils jwtService;
    private final PasswordEncoder passwordEncoder;


    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return new CustomUserDetails(user);
    }
    public AuthResponse signup(SignupRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .authProvider("local")
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(
                token,
                convertToDTO(user)
        );
    }
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        user.setStatus(UserStatus.ONLINE);
        user.setLastSeen(LocalDateTime.now());

        userRepository.save(user);


        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(
                token,
                convertToDTO(user)
        );
    }

    public AuthResponse googleLogin(String idToken) {

        GoogleIdToken.Payload payload = googleAuthService.verifyToken(idToken);

        if (payload == null) {
            throw new RuntimeException("Invalid Google token");
        }

        String email = payload.getEmail();
        String googleId = payload.getSubject();
        String pictureUrl = (String) payload.get("picture");

        Optional<User> existingUser = userRepository.findByEmail(email);

        User user;

        if (existingUser.isPresent()) {
            user = existingUser.get();

            if (user.getGoogleId() == null) {
                user.setGoogleId(googleId);
            }

        } else {

            String username = email.split("@")[0] + "_" + System.currentTimeMillis();

            user = User.builder()
                    .username(username)
                    .email(email)
                    .googleId(googleId)
                    .profilePicture(pictureUrl)
                    .authProvider("google")
                    .password("")
                    .build();
        }

        user.setStatus(UserStatus.ONLINE);
        user.setLastSeen(LocalDateTime.now());

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(
                token,
                convertToDTO(user)
        );
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<UserDTO> searchUsers(String query) {
        return userRepository.findByUsernameContainingIgnoreCase(query).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToDTO(user);
    }

    public void updateUserStatus(String username, UserStatus status) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(status);
        user.setLastSeen(LocalDateTime.now());
        userRepository.save(user);
    }

    private UserDTO convertToDTO(User user) {
        return UserDTO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .profilePicture(user.getProfilePicture())
            .lastSeen(user.getLastSeen())
            .status(user.getStatus())
            .build();
    }
}


//    public UserDTO googleLogin(String idToken) {
//        GoogleIdToken.Payload payload = googleAuthService.verifyToken(idToken);
//        
//        if (payload == null) {
//            throw new RuntimeException("Invalid Google token");
//        }
//        
//        String email = payload.getEmail();
//        String googleId = payload.getSubject();
//        String name = (String) payload.get("name");
//        String pictureUrl = (String) payload.get("picture");
//        
//        // Check if user exists
//        Optional<User> existingUser = userRepository.findByEmail(email);
//        
//        User user;
//        if (existingUser.isPresent()) {
//            user = existingUser.get();
//            // Update Google ID if not set
//            if (user.getGoogleId() == null) {
//                user.setGoogleId(googleId);
//            }
//        } else {
//            // Create new user
//            String username = email.split("@")[0] + "_" + System.currentTimeMillis();
//            user = User.builder()
//                .username(username)
//                .email(email)
//                .googleId(googleId)
//                .profilePicture(pictureUrl)
//                .authProvider("google")
//                .password("") // No password for Google users
//                .build();
//        }
//        
//        user.setStatus(UserStatus.ONLINE);
//        user.setLastSeen(LocalDateTime.now());
//        user = userRepository.save(user);
//        
//        return convertToDTO(user);
//    }
