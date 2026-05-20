package com.shashank.example.tasksphere.usersservice.runner.service;

import com.shashank.example.tasksphere.commonutility.security.jwt.JwtUtil;
import com.shashank.example.tasksphere.usersservice.dto.AuthResponse;
import com.shashank.example.tasksphere.usersservice.dto.LoginRequest;
import com.shashank.example.tasksphere.usersservice.dto.RegisterRequest;
import com.shashank.example.tasksphere.usersservice.entity.User;
import com.shashank.example.tasksphere.usersservice.enums.UserRole;
import com.shashank.example.tasksphere.usersservice.exception.UserAlreadyExistsException;
import com.shashank.example.tasksphere.usersservice.repository.UserRepository;
import com.shashank.example.tasksphere.usersservice.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Shashank");
        request.setEmail("test@example.com");
        request.setPassword("password");

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("hashed");
        when(jwtUtil.generateToken(any(), any(), any())).thenReturn("mock-token");

        AuthResponse response = userService.register(request);

        assertNotNull(response);
        assertEquals("mock-token", response.getToken());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowException_whenUserAlreadyExists() {

        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");

        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.register(request);
        });
    }

    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password");

        User user = User.builder()
                .email("test@example.com")
                .role(UserRole.USER)
                .build();

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(jwtUtil.generateToken(any(), any(), any()))
                .thenReturn("jwt-token");

        AuthResponse response = userService.login(request);

        assertEquals("jwt-token", response.getToken());

        verify(authenticationManager).authenticate(any());
    }
}
