package com.shashank.example.tasksphere.usersservice.controller;

import com.shashank.example.tasksphere.usersservice.dto.AuthResponse;
import com.shashank.example.tasksphere.usersservice.dto.LoginRequest;
import com.shashank.example.tasksphere.usersservice.dto.RegisterRequest;
import com.shashank.example.tasksphere.usersservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Public authentication endpoints — accessible without a JWT token.
 *
 * Mapped to /auth/** which is permit-all in SecurityConfig.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * POST /auth/register
     *
     * Creates a new user account and returns a JWT so the
     * client is immediately authenticated after sign-up.
     *
     * Request body:
     * {
     *   "name":     "John Doe",
     *   "email":    "john@example.com",
     *   "password": "password123"
     * }
     *
     * Response (201 Created):
     * {
     *   "token":     "eyJhbGciOiJIUzI1NiIsInR5...",
     *   "tokenType": "Bearer",
     *   "email":     "john@example.com",
     *   "role":      "USER"
     * }
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AuthResponse> register(
        @Valid @RequestBody RegisterRequest request
    ) {
        AuthResponse response = userService.register(request);
        response.setMessage("User registered successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /auth/login
     *
     * Authenticates an existing user and returns a fresh JWT.
     *
     * Request body:
     * {
     *   "email":    "john@example.com",
     *   "password": "password123"
     * }
     *
     * Response (200 OK):
     * {
     *   "token":     "eyJhbGciOiJIUzI1NiIsInR5...",
     *   "tokenType": "Bearer",
     *   "email":     "john@example.com",
     *   "role":      "USER"
     * }
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate a user and return JWT")
    public ResponseEntity<AuthResponse> login(
        @Valid @RequestBody LoginRequest request
    ) {
        AuthResponse response = userService.login(request);
        response.setMessage("Login successful");
        return ResponseEntity.ok(response);
    }
}
