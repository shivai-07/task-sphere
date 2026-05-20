package com.shashank.example.tasksphere.taskservice.service.impl;

import com.shashank.example.tasksphere.taskservice.entity.Task;
import com.shashank.example.tasksphere.taskservice.enums.TaskStatus;
import com.shashank.example.tasksphere.taskservice.exception.TaskAlreadyExistsException;
import com.shashank.example.tasksphere.taskservice.exception.TaskNotFoundException;
import com.shashank.example.tasksphere.taskservice.repository.TaskRepository;
import com.shashank.example.tasksphere.taskservice.service.TaskService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional
@Service
@AllArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    /**
     * Creates a new task for a user.
     *
     * @param task the task entity to be created
     * @return the saved task
     * @throws TaskAlreadyExistsException if a duplicate task exists or dates are invalid
     */
    @Override
    public Task createTask(Task task) {

        validateDates(task);

        boolean exists = taskRepository
                .existsByAssignedUserIdAndTitleAndStartDateAndEndDate(
                        task.getAssignedUserId(),
                        task.getTitle(),
                        task.getStartDate(),
                        task.getEndDate()
                );

        if (exists) {
            throw new TaskAlreadyExistsException("Task already exists for given title and date range");
        }

        return taskRepository.save(task);
    }

    /**
     * Retrieves all tasks belonging to a specific user.
     *
     * @param userId the ID of the user
     * @return list of tasks assigned to the user
     */
    @Override
    @Transactional(readOnly = true)
    public List<Task> getAllTasksForUser(Long userId) {
        return taskRepository.findByAssignedUserId(userId);
    }

    /**
     * Retrieves a task by its ID and user ID.
     *
     * @param id     the task ID
     * @param userId the user ID
     * @return the task if found
     * @throws TaskNotFoundException if task is not found or access is denied
     */
    @Override
    @Transactional(readOnly = true)
    public Task getTaskById(Long id, Long userId) {
        return taskRepository.findByIdAndAssignedUserId(id, userId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found or access denied"));
    }

    /**
     * Updates an existing task.
     *
     * @param id          the ID of the task to update
     * @param updatedTask the updated task data
     * @param userId      the ID of the user performing the update
     * @return the updated task
     * @throws RuntimeException if task is not found
     * @throws TaskNotFoundException if dates are invalid
     */
    @Override
    public Task updateTask(Long id, Task updatedTask, Long userId) {

        Task existingTask = getTaskById(id, userId);

        validateDates(updatedTask);

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setStartDate(updatedTask.getStartDate());
        existingTask.setEndDate(updatedTask.getEndDate());
        existingTask.setStatus(updatedTask.getStatus());

        return taskRepository.save(existingTask);
    }

    /**
     * Updates the status of a task.
     *
     * @param id     the task ID
     * @param status the new status as a string
     * @param userId the user ID
     * @return the updated task
     * @throws IllegalArgumentException if status is invalid
     */
    @Override
    public Task updateStatus(Long id, String status, Long userId) {

        Task task = getTaskById(id, userId);

        TaskStatus taskStatus;
        try {
            taskStatus = TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid task status: " + status);
        }

        task.setStatus(taskStatus);

        return taskRepository.save(task);
    }

    /**
     * Deletes a task for a given user.
     *
     * @param taskId the ID of the task to delete
     * @param userId the user ID
     * @throws TaskNotFoundException if task is not found
     */
    @Override
    public void deleteTask(Long taskId, Long userId) {

        Task task = this.getTaskById(taskId, userId);

        taskRepository.delete(task);
    }

    /**
     * Validates that the task's start date is not after the end date.
     *
     * @param task the task to validate
     * @throws IllegalArgumentException if date validation fails
     */
    private void validateDates(Task task) {
        if (task.getStartDate() != null &&
                task.getEndDate() != null &&
                task.getStartDate().isAfter(task.getEndDate())) {

            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }
}
