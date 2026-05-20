package com.shashank.example.tasksphere.taskservice.service;

import com.shashank.example.tasksphere.taskservice.entity.Task;

import java.util.List;

public interface TaskService {

    Task createTask(Task task);

    List<Task> getAllTasksForUser(Long userId);

    Task getTaskById(Long id, Long userId);

    Task updateTask(Long id, Task task, Long userId);

    Task updateStatus(Long id, String status, Long userId);

    void deleteTask(Long taskId, Long userId);
}
