package com.shashank.example.tasksphere.taskservice.service;

import com.shashank.example.tasksphere.taskservice.entity.Task;
import com.shashank.example.tasksphere.taskservice.enums.TaskStatus;
import com.shashank.example.tasksphere.taskservice.exception.TaskAlreadyExistsException;
import com.shashank.example.tasksphere.taskservice.repository.TaskRepository;
import com.shashank.example.tasksphere.taskservice.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void shouldCreateTaskWhenUniqueAndDatesValid() {
        Task task = Task.builder()
                .title("Gateway validation")
                .description("Verify task creation")
                .status(TaskStatus.IN_PROGRESS)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(1))
                .assignedUserId(1L)
                .build();

        when(taskRepository.existsByAssignedUserIdAndTitleAndStartDateAndEndDate(
                1L,
                "Gateway validation",
                task.getStartDate(),
                task.getEndDate()
        )).thenReturn(false);
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task savedTask = taskService.createTask(task);

        assertEquals("Gateway validation", savedTask.getTitle());
        verify(taskRepository).save(task);
    }

    @Test
    void shouldRejectDuplicateTaskForSameUserAndDateRange() {
        Task task = Task.builder()
                .title("Gateway validation")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(1))
                .assignedUserId(1L)
                .build();

        when(taskRepository.existsByAssignedUserIdAndTitleAndStartDateAndEndDate(
                1L,
                "Gateway validation",
                task.getStartDate(),
                task.getEndDate()
        )).thenReturn(true);

        assertThrows(TaskAlreadyExistsException.class, () -> taskService.createTask(task));
    }
}
