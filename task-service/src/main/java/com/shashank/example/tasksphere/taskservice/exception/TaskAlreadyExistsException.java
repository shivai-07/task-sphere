package com.shashank.example.tasksphere.taskservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when an attempt is made to create a task
 * that already exists in the system.
 *
 * @ResponseStatus maps this directly to HTTP 409 Conflict,
 * which accurately indicates that the request could not be
 * completed due to an existing resource conflict.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class TaskAlreadyExistsException extends RuntimeException {

    public TaskAlreadyExistsException(String message) {
        super(message);
    }
}