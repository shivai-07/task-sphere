package com.shashank.example.tasksphere.usersservice.controller;

import com.shashank.example.tasksphere.usersservice.dto.UserResponse;
import com.shashank.example.tasksphere.usersservice.entity.User;
import com.shashank.example.tasksphere.usersservice.mapper.DTOMapper;
import com.shashank.example.tasksphere.usersservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Protected user endpoints — require a valid JWT in the Authorization header.
 *
 * Header format:
 *   Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * GET /api/users/me
     *
     * Returns the profile of the currently authenticated user.
     * @AuthenticationPrincipal injects the UserDetails that the
     * JwtAuthenticationFilter placed in the SecurityContext.
     */
    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {

        Map<String, Object> claims = (Map)authentication.getPrincipal();
        User user = userService.findByEmail(claims.get("email").toString());
        UserResponse userResponse = DTOMapper.toUserResponse(user);
        userResponse = userResponse.message("User profile loaded successful.");
        return ResponseEntity.ok(userResponse);
    }

    /**
     * GET /api/admin/users
     *
     * Example admin-only endpoint — demonstrates role-based access control.
     * Only users with the ADMIN role can reach this endpoint.
     * Returns a 403 Forbidden for any USER-role token.
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get admin-only user panel")
    public ResponseEntity<UserResponse> adminEndpoint(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        UserResponse userResponse = DTOMapper.toUserResponse(user);
        userResponse = userResponse.message("Welcome to Admin Panel");
        return ResponseEntity.ok(userResponse);
    }
}
