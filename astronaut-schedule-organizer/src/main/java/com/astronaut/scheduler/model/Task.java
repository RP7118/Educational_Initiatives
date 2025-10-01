package com.astronaut.scheduler.model;


import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Represents a single task in the astronaut's schedule.
 * This class holds all information related to a task, including its description,
 * time frame, priority, and completion status.
 */
public class Task {
    private final String description;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final Priority priority;
    private boolean isCompleted;

    /**
     * Constructs a new Task.
     *
     * @param description A non-empty string describing the task.
     * @param startTime The time the task begins.
     * @param endTime The time the task ends. Must be after startTime.
     * @param priority The priority level of the task.
     */
    public Task(String description, LocalTime startTime, LocalTime endTime, Priority priority) {
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.priority = priority;
        this.isCompleted = false; // Tasks are not completed by default.
    }

    // Getters
    public String getDescription() {
        return description;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Priority getPriority() {
        return priority;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    // Setter for completion status
    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String status = isCompleted ? " [Completed]" : "";
        return String.format("%s - %s: %s [%s]%s",
                startTime.format(formatter),
                endTime.format(formatter),
                description,
                priority,
                status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return description.equalsIgnoreCase(task.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(description.toLowerCase());
    }
}
