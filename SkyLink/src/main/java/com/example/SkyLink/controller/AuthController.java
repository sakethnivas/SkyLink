package com.example.SkyLink.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.SkyLink.dto.LoginRequest;
import com.example.SkyLink.dto.RegisterRequest;
import com.example.SkyLink.dto.UserResponse;
import com.example.SkyLink.entity.User;
import com.example.SkyLink.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Validated @RequestBody RegisterRequest request) {
        UserResponse response = userService.registerCustomer(request);
        return ResponseEntity.ok(response);
    }

    // Simpler login just returns user details (no JWT)
    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Validated @RequestBody LoginRequest request) {
        User user = userService.authenticate(request.getEmail(), request.getPassword());
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole().name());
        return ResponseEntity.ok(response);
    }
}