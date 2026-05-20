package com.shashank.example.tasksphere.usersservice.repository;


import com.shashank.example.tasksphere.usersservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for the User entity.
 * <p>
 * Spring auto-generates all standard CRUD implementations at startup —
 * no SQL or boilerplate needed.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Lookup a user by their email address.
     * Used during login and JWT filter authentication.
     */
    Optional<User> findByEmail(String email);

    /**
     * Quick existence check used during registration to prevent
     * duplicate accounts without loading the full entity.
     */
    boolean existsByEmail(String email);
}