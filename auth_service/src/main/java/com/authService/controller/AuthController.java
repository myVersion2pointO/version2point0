package com.authService.controller;

import com.authService.config.JwtUtil;
import com.authService.entity.AuthRequest;
import com.authService.entity.AuthResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")

public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
    System.out.println("enters into the login");
        // Testing GitHub Pull Request workflow
        if ("admin".equals(request.getUsername()) &&
                "password".equals(request.getPassword())) {

            String token = jwtUtil.generateToken(request.getUsername());

            // ✅ Store token in Redis
            redisTemplate.opsForValue().set(
                    token,
                    request.getUsername(),
                    1, TimeUnit.HOURS
            );

            return ResponseEntity.ok(new AuthResponse(token));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    // ✅ Logout API
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String header) {

        String token = header.substring(7);
        redisTemplate.delete(token);

        return ResponseEntity.ok("Logged out successfully");
    }
}