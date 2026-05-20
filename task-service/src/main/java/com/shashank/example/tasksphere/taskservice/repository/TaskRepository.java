package com.shashank.example.tasksphere.taskservice.repository;

import com.shashank.example.tasksphere.taskservice.entity.Task;
import com.shashank.example.tasksphere.taskservice.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for performing CRUD and custom queries on Task entities.
 *
 * Uses Spring Data JPA method naming conventions to generate queries automatically.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Returns all tasks belonging to a specific user.
     *
     * @param assignedUserId the ID of the user who owns the tasks
     * @return list of tasks for the given user
     */
    List<Task> findByAssignedUserId(Long assignedUserId);

    /**
     * Returns a specific task by its ID and assigned user ID.
     * Ensures that users can only access their own tasks.
     *
     * @param id the ID of the task
     * @param assignedUserId the ID of the user who owns the task
     * @return an Optional containing the task if found, otherwise empty
     */
    Optional<Task> findByIdAndAssignedUserId(Long id, Long assignedUserId);

    /**
     * Checks whether a task already exists for a given user with the same
     * title and date range (start date and end date).
     *
     * Used to prevent duplicate task creation.
     *
     * @param assignedUserId the ID of the user who owns the task
     * @param title the title of the task
     * @param startDate the start date of the task
     * @param endDate the end date of the task
     * @return true if a matching task exists, false otherwise
     */
    boolean existsByAssignedUserIdAndTitleAndStartDateAndEndDate(
            Long assignedUserId,
            String title,
            LocalDate startDate,
            LocalDate endDate
    );

    /**
     * Returns tasks filtered by both assigned user ID and task status.
     *
     * @param assignedUserId the ID of the user who owns the tasks
     * @param status the status to filter tasks by (e.g., IN_PROGRESS, COMPLETED)
     * @return list of tasks matching the given user and status
     */
    List<Task> findByAssignedUserIdAndStatus(Long assignedUserId, TaskStatus status);
}
