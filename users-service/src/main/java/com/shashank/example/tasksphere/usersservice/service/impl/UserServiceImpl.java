package com.shashank.example.tasksphere.usersservice.service.impl;

import com.shashank.example.tasksphere.usersservice.dto.AuthResponse;
import com.shashank.example.tasksphere.usersservice.dto.LoginRequest;
import com.shashank.example.tasksphere.usersservice.dto.RegisterRequest;
import com.shashank.example.tasksphere.usersservice.entity.User;
import com.shashank.example.tasksphere.usersservice.enums.UserRole;
import com.shashank.example.tasksphere.usersservice.exception.UserAlreadyExistsException;
import com.shashank.example.tasksphere.usersservice.repository.UserRepository;
import com.shashank.example.tasksphere.commonutility.security.jwt.JwtUtil;
import com.shashank.example.tasksphere.usersservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link UserService}.
 *
 * Responsibilities:
 *  - Validate uniqueness of email on registration
 *  - Hash passwords with BCrypt before persisting
 *  - Delegate credential verification to Spring Security's AuthenticationManager
 *  - Issue JWT tokens via JwtUtil
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder     passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    // ─── Registration ────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Attempting registration for email: {}", request.getEmail());

        // 1. Guard: prevent duplicate accounts
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(
                "An account with email '" + request.getEmail() + "' already exists."
            );
        }

        // 2. Build and persist the User entity
        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))  // BCrypt hash
            .role(UserRole.USER)                                       // default role
            .build();

        userRepository.save(user);
        log.info("User registered successfully: {}", user.getEmail());

        // 3. Generate and return JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(),user.getId());
        return buildAuthResponse(token, user);
    }

    // ─── Login ───────────────────────────────────────────────────────────────

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        /*
         * AuthenticationManager.authenticate() internally calls
         * UserDetailsService.loadUserByUsername() and verifies the password.
         * It throws BadCredentialsException / DisabledException on failure —
         * both are handled by GlobalExceptionHandler.
         */
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = findByEmail(request.getEmail());
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(),user.getId());

        log.info("Login successful for: {}", user.getEmail());
        return buildAuthResponse(token, user);
    }

    // ─── Lookup ──────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new UsernameNotFoundException("User not found with email: " + email)
            );
    }

    // ─── Private helpers ─────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(String token, User user) {
        return AuthResponse.builder()
            .token(token)
            .tokenType("Bearer")
            .email(user.getEmail())
            .role(user.getRole().name())
            .build();
    }
}
