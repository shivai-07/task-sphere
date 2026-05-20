package com.shashank.example.tasksphere.taskservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a requested task cannot be found in the system.
 *
 * @ResponseStatus maps this directly to HTTP 404 Not Found,
 * which indicates that the requested resource does not exist.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String message) {
        super(message);
    }
}
