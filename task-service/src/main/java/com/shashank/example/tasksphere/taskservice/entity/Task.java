package com.shashank.example.tasksphere.taskservice.entity;

import com.shashank.example.tasksphere.taskservice.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

import com.shashank.example.tasksphere.commonutility.entity.BaseEntity;

/**
 * Persistent Task entity stored in the `tasks` table.
 *
 * Extends BaseEntity for automatic createdAt / updatedAt auditing.
 * The assignedUserId is a foreign key to the users table managed by user-service.
 * In a microservice world we do NOT use a JPA @ManyToOne across service boundaries —
 * we store only the ID and resolve the user via a REST/gRPC call if needed.
 */
@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TaskStatus status = TaskStatus.IN_PROGRESS;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    /**
     * ID of the user who owns this task.
     * Populated from the JWT subject when the task is created.
     */
    @Column(name = "assigned_user_id", nullable = false)
    private Long assignedUserId;
}
