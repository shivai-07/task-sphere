package com.shashank.example.tasksphere.usersservice.entity;



import com.shashank.example.tasksphere.usersservice.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import com.shashank.example.tasksphere.commonutility.entity.BaseEntity;

/**
 * Persistent User entity stored in the `users` table.
 *
 * Extends BaseEntity to inherit createdAt / updatedAt audit fields.
 * Implements UserDetails indirectly via the security adapter in UserServiceImpl.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** Must be unique across the system — used as the login identifier. */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** BCrypt-hashed password — never store plain text. */
    @Column(nullable = false)
    private String password;

    /** Authorization role; defaults to USER on registration. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;
}
