package com.astronaut.scheduler.service;


import com.astronaut.scheduler.exception.TaskNotFoundException;
import com.astronaut.scheduler.model.Priority;
import com.astronaut.scheduler.model.Task;
import com.astronaut.scheduler.observer.Observer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Manages all tasks in the schedule using the Singleton pattern.
 * This class is the central hub for all schedule operations, including
 * adding, removing, viewing, and editing tasks. It also implements the
 * subject part of the Observer pattern to notify observers of events.
 */
public class ScheduleManager {
    private static final Logger LOGGER = Logger.getLogger(ScheduleManager.class.getName());
    private static ScheduleManager instance;
    private final List<Task> tasks;
    private final List<Observer> observers;

    /**
     * Private constructor to prevent instantiation from outside the class.
     */
    private ScheduleManager() {
        tasks = new ArrayList<>();
        observers = new ArrayList<>();
    }

    /**
     * Returns the single instance of ScheduleManager.
     *
     * @return The singleton instance.
     */
    public static synchronized ScheduleManager getInstance() {
        if (instance == null) {
            instance = new ScheduleManager();
        }
        return instance;
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    private void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }

    /**
     * Adds a new task to the schedule after checking for conflicts.
     *
     * @param newTask The task to be added.
     * @return true if the task was added successfully, false otherwise.
     */
    public boolean addTask(Task newTask) {
        for (Task existingTask : tasks) {
            // Conflict check: newStart < existingEnd AND newEnd > existingStart
            if (newTask.getStartTime().isBefore(existingTask.getEndTime()) &&
                    newTask.getEndTime().isAfter(existingTask.getStartTime())) {
                String conflictMessage = String.format("Error: Task conflicts with existing task \"%s\".", existingTask.getDescription());
                notifyObservers(conflictMessage);
                LOGGER.warning("Conflict detected when trying to add task: " + newTask.getDescription());
                return false;
            }
        }
        tasks.add(newTask);
        notifyObservers("Task added successfully. No conflicts.");
        LOGGER.info("Task added: " + newTask.getDescription());
        return true;
    }

    /**
     * Removes a task from the schedule by its description.
     *
     * @param description The description of the task to remove.
     * @throws TaskNotFoundException if no task with the given description is found.
     */
    public void removeTask(String description) throws TaskNotFoundException {
        boolean removed = tasks.removeIf(task -> task.getDescription().equalsIgnoreCase(description.trim()));
        if (!removed) {
            LOGGER.warning("Attempted to remove non-existent task: " + description);
            throw new TaskNotFoundException("Error: Task not found.");
        }
        notifyObservers("Task removed successfully.");
        LOGGER.info("Task removed: " + description);
    }

    /**
     * Retrieves all tasks, sorted by start time.
     *
     * @return A sorted list of all tasks.
     */
    public List<Task> getTasks() {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getStartTime))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves tasks filtered by a specific priority, sorted by start time.
     *
     * @param priority The priority to filter by.
     * @return A sorted list of tasks matching the priority.
     */
    public List<Task> getTasksByPriority(Priority priority) {
        return tasks.stream()
                .filter(task -> task.getPriority() == priority)
                .sorted(Comparator.comparing(Task::getStartTime))
                .collect(Collectors.toList());
    }

    /**
     * Marks a task as completed.
     *
     * @param description The description of the task to mark as completed.
     * @throws TaskNotFoundException if the task is not found.
     */
    public void markTaskCompleted(String description) throws TaskNotFoundException {
        Optional<Task> taskToMark = findTaskByDescription(description);
        if (taskToMark.isPresent()) {
            taskToMark.get().setCompleted(true);
            notifyObservers("Task '" + description + "' marked as completed.");
            LOGGER.info("Task marked completed: " + description);
        } else {
            LOGGER.warning("Attempted to mark non-existent task as completed: " + description);
            throw new TaskNotFoundException("Error: Task not found.");
        }
    }

    /**
     * Edits an existing task.
     *
     * @param oldDescription The description of the task to edit.
     * @param updatedTask The task with the new details.
     * @throws TaskNotFoundException if the original task is not found.
     */
    public boolean editTask(String oldDescription, Task updatedTask) throws TaskNotFoundException {
        Optional<Task> existingTaskOpt = findTaskByDescription(oldDescription);
        if (!existingTaskOpt.isPresent()) {
            throw new TaskNotFoundException("Error: Task to edit not found.");
        }

        // Check for conflicts with all other tasks
        for (Task task : tasks) {
            if (!task.getDescription().equalsIgnoreCase(oldDescription)) {
                if (updatedTask.getStartTime().isBefore(task.getEndTime()) &&
                        updatedTask.getEndTime().isAfter(task.getStartTime())) {
                    String conflictMessage = String.format("Error: Edited task conflicts with existing task \"%s\".", task.getDescription());
                    notifyObservers(conflictMessage);
                    LOGGER.warning("Conflict detected while editing task: " + oldDescription);
                    return false;
                }
            }
        }

        // Remove old task and add the new one
        tasks.remove(existingTaskOpt.get());
        tasks.add(updatedTask);
        notifyObservers("Task edited successfully.");
        LOGGER.info("Task edited: " + oldDescription + " to " + updatedTask.getDescription());
        return true;
    }

    private Optional<Task> findTaskByDescription(String description) {
        return tasks.stream()
                .filter(task -> task.getDescription().equalsIgnoreCase(description.trim()))
                .findFirst();
    }
}
