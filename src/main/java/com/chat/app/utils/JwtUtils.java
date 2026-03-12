package com.chat.app.utils;
import java.util.Date;

import org.springframework.data.repository.support.Repositories;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.chat.app.model.User;
import com.chat.app.repository.UserRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtUtils {

	private final UserRepository userRepository;

	   private static final String SECRET_KEY =
	            "my-secret-key-my-secret-key-my-secret-key";

	    public String generateToken(String email) {

	        return Jwts.builder()
	                .setSubject(email)
	                .setIssuedAt(new Date())
	                .setExpiration(new Date(System.currentTimeMillis() + 86400000))
	                .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))
	                .compact();
	    }

	    public String extractEmail(String token) {

	        return Jwts.parserBuilder()
	                .setSigningKey(SECRET_KEY.getBytes())
	                .build()
	                .parseClaimsJws(token)
	                .getBody()
	                .getSubject();
	    }

	    public boolean validateToken(String token, String email) {
	        return email.equals(extractEmail(token));
	    }
	    
	    

	    public User getCurrentUser() {

	        Authentication authentication =
	                SecurityContextHolder.getContext().getAuthentication();

	        if (authentication == null || !authentication.isAuthenticated()) {
	            return null;
	        }

	        return userRepository
	                .findByEmail(authentication.getName())
	                .orElse(null);
	    }
}