package com.shashank.example.tasksphere.taskservice.enums;
/**
 * Represents the lifecycle states of a Task.
 */
public enum TaskStatus {

    /** Task is actively being worked on. */
    IN_PROGRESS,

    /** Task has been finished successfully. */
    COMPLETED,

    /** Task was abandoned before completion. */
    CANCELLED,

    /** Task is temporarily paused. */
    ON_HOLD
}
