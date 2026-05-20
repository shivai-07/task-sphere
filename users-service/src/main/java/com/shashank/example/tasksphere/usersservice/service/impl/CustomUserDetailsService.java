package com.shashank.example.tasksphere.usersservice.service.impl;

import com.shashank.example.tasksphere.usersservice.entity.User;
import com.shashank.example.tasksphere.usersservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

// ─── CustomUserDetailsService ──────────────────────────────────────────────────

/**
 * UserDetailsService adapter.
 *
 * Spring Security calls this with the username (email in our case)
 * to load and verify credentials during login.
 */

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;  // ← depends only on repo, no cycle

    @Override
    public UserDetails loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with email: " + email)
                );
        return buildUserDetails(user);
    }

    /** Converts our domain User into a Spring Security UserDetails. */
    private UserDetails buildUserDetails(User user) {
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}
