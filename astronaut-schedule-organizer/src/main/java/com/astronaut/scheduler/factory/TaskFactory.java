package com.astronaut.scheduler.factory;


import com.astronaut.scheduler.model.Priority;
import com.astronaut.scheduler.model.Task;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * A factory class for creating Task objects.
 * This class encapsulates the logic for parsing and validating task details
 * before instantiating a Task.
 */
public class TaskFactory {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Creates a new Task object from string inputs.
     *
     * @param description The description of the task.
     * @param startTimeStr The start time in "HH:mm" format.
     * @param endTimeStr The end time in "HH:mm" format.
     * @param priorityStr The priority of the task (e.g., "High", "Medium", "Low").
     * @return A new Task object.
     * @throws IllegalArgumentException if any of the inputs are invalid.
     */
    public static Task createTask(String description, String startTimeStr, String endTimeStr, String priorityStr) throws IllegalArgumentException {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Error: Description cannot be empty.");
        }

        LocalTime startTime;
        LocalTime endTime;
        try {
            startTime = LocalTime.parse(startTimeStr, TIME_FORMATTER);
            endTime = LocalTime.parse(endTimeStr, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Error: Invalid time format. Please use HH:mm.");
        }

        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("Error: End time must be after start time.");
        }

        Priority priority;
        try {
            priority = Priority.valueOf(priorityStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Error: Invalid priority. Please use High, Medium, or Low.");
        }

        return new Task(description.trim(), startTime, endTime, priority);
    }
}
