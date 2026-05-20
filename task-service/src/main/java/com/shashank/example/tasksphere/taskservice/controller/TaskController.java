package com.shashank.example.tasksphere.taskservice.controller;

import com.shashank.example.tasksphere.commonutility.security.jwt.JwtUtil;
import com.shashank.example.tasksphere.taskservice.entity.Task;
import com.shashank.example.tasksphere.taskservice.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing tasks.
 *
 * <p>This controller uses JWT-based authentication.
 * The JwtAuthenticationFilter populates SecurityContext,
 * and we extract user details from it.</p>
 *
 * <p><b>Base URL:</b> /api/tasks</p>
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;
    private final JwtUtil jwtUtil;

    /**
     * Create a new task for the authenticated user.
     *
     * @param task incoming task payload
     * @param request HTTP request (used to extract JWT)
     * @return created task
     */
    @PostMapping
    @Operation(summary = "Create a task for the authenticated user")
    public ResponseEntity<Task> createTask(
            @RequestBody Task task,
            HttpServletRequest request
    ) {
        System.out.println(task.toString());
        Long userId = extractUserIdFromRequest(request);
        task.setAssignedUserId(userId);

        Task createdTask = taskService.createTask(task);
        return ResponseEntity.ok(createdTask);
    }

    /**
     * Get all tasks for logged-in user.
     *
     * @param request HTTP request containing JWT
     * @return list of tasks
     */
    @GetMapping
    @Operation(summary = "Get all tasks for the authenticated user")
    public ResponseEntity<List<Task>> getAllTasks(HttpServletRequest request) {

        System.out.println(request);
        Long userId = extractUserIdFromRequest(request);

        List<Task> tasks = taskService.getAllTasksForUser(userId);
        return ResponseEntity.ok(tasks);
    }

    /**
     * Get task by ID (only if owned by user).
     *
     * @param id task ID
     * @param request HTTP request
     * @return task
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get a task by id")
    public ResponseEntity<Task> getTaskById(
            @PathVariable Long id,
            HttpServletRequest request
    ) {

        Long userId = extractUserIdFromRequest(request);

        Task task = taskService.getTaskById(id, userId);
        return ResponseEntity.ok(task);
    }

    /**
     * Update full task details.
     *
     * @param id task ID
     * @param task updated payload
     * @param request HTTP request
     * @return updated task
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @RequestBody Task task,
            HttpServletRequest request
    ) {

        Long userId = extractUserIdFromRequest(request);

        Task updatedTask = taskService.updateTask(id, task, userId);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Update only task status.
     *
     * @param id task ID
     * @param status new status
     * @param request HTTP request
     * @return updated task
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update task status")
    public ResponseEntity<Task> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            HttpServletRequest request
    ) {

        Long userId = extractUserIdFromRequest(request);

        Task updatedTask = taskService.updateStatus(id, status, userId);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Delete a task.
     *
     * @param id task ID
     * @param request HTTP request
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            HttpServletRequest request
    ) {

        Long userId = extractUserIdFromRequest(request);

        taskService.deleteTask(id, userId);
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────────────────────────
    // 🔐 JWT Helper Method
    // ─────────────────────────────────────────────────────────────

    /**
     * Extracts userId from JWT token present in Authorization header.
     *
     * Flow:
     * 1. Read "Authorization: Bearer <token>"
     * 2. Remove "Bearer "
     * 3. Extract userId using JwtUtil
     *
     * @param request HTTP request
     * @return userId from JWT
     */
    private Long extractUserIdFromRequest(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        return jwtUtil.extractUserId(token);
    }
}
