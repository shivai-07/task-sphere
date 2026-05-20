package com.shashank.example.tasksphere.usersservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a registration attempt is made with an email
 * that already exists in the database.
 *
 * @ResponseStatus maps this directly to HTTP 409 Conflict,
 * which accurately signals that the resource (user account)
 * already exists and a conflict occurred.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
