package com.shashank.example.tasksphere.usersservice.service;


import com.shashank.example.tasksphere.usersservice.dto.AuthResponse;
import com.shashank.example.tasksphere.usersservice.dto.LoginRequest;
import com.shashank.example.tasksphere.usersservice.dto.RegisterRequest;
import com.shashank.example.tasksphere.usersservice.entity.User;

/**
 * Contract for user-facing business operations.
 *
 * Programming to an interface decouples the controller from the
 * implementation, making it straightforward to swap or mock the
 * service in tests.
 */
public interface UserService {

    /**
     * Registers a new user account.
     *
     * @param request validated registration payload
     * @return JWT token wrapped in AuthResponse
     * @throws com.shashank.example.tasksphere.usersservice.exception.UserAlreadyExistsException if email is taken
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticates an existing user.
     *
     * @param request validated login payload
     * @return JWT token wrapped in AuthResponse
     * @throws org.springframework.security.core.AuthenticationException on bad credentials
     */
    AuthResponse login(LoginRequest request);

    /**
     * Loads a User by email — used by the JWT filter to rehydrate
     * the security context on every authenticated request.
     *
     * @param email the unique email identifier
     * @return the User entity
     * @throws org.springframework.security.core.userdetails.UsernameNotFoundException if not found
     */
    User findByEmail(String email);
}

