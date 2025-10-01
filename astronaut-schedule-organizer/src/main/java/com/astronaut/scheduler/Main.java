package com.astronaut.scheduler;

import com.astronaut.scheduler.exception.TaskNotFoundException;
import com.astronaut.scheduler.factory.TaskFactory;
import com.astronaut.scheduler.model.Priority;
import com.astronaut.scheduler.model.Task;
import com.astronaut.scheduler.observer.ConflictNotifier;
import com.astronaut.scheduler.service.ScheduleManager;

import java.util.List;
import java.util.Scanner;
import java.util.logging.*;

/**
 * The main entry point for the Astronaut Daily Schedule Organizer application.
 * This class handles user input, processes commands, and displays output.
 */
public class Main {
    private static final Logger LOGGER = Logger.getLogger("AstronautScheduleLogger");
    private static final ScheduleManager scheduleManager = ScheduleManager.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        setupLogger();
        scheduleManager.addObserver(new ConflictNotifier());

        LOGGER.info("Application started.");
        System.out.println("--- Astronaut Daily Schedule Organizer ---");

        boolean running = true;
        while (running) {
            printMenu();
            String command = scanner.nextLine().trim().toLowerCase();

            try {
                switch (command) {
                    case "1":
                    case "add":
                        addTask();
                        break;
                    case "2":
                    case "remove":
                        removeTask();
                        break;
                    case "3":
                    case "view":
                        viewTasks();
                        break;
                    case "4":
                    case "edit":
                        editTask();
                        break;
                    case "5":
                    case "complete":
                        markTaskCompleted();
                        break;
                    case "6":
                    case "viewp":
                        viewTasksByPriority();
                        break;
                    case "7":
                    case "exit":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid command. Please try again.");
                }
            } catch (Exception e) {
                // Gracefully handle any unexpected errors
                System.err.println("An unexpected error occurred: " + e.getMessage());
                LOGGER.log(Level.SEVERE, "Unexpected error in main loop", e);
            }
        }

        System.out.println("Exiting application. Goodbye!");
        LOGGER.info("Application stopped.");
        scanner.close();
    }

    private static void setupLogger() {
        try {
            LOGGER.setLevel(Level.ALL);

            // Console Handler for outputting to console
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(new SimpleFormatter());
            consoleHandler.setLevel(Level.INFO); // Set console to show INFO and above

            // File Handler for logging to a file
            FileHandler fileHandler = new FileHandler("schedule_organizer.log", true); // 'true' to append
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.ALL); // Log all levels to file

            LOGGER.addHandler(consoleHandler);
            LOGGER.addHandler(fileHandler);

            LOGGER.setUseParentHandlers(false); // Avoid duplicate console logs
        } catch (java.io.IOException e) {
            LOGGER.log(Level.SEVERE, "Could not set up logger file.", e);
        }
    }

    private static void printMenu() {
        System.out.println("\nAvailable Commands:");
        System.out.println("1. add       - Add a new task");
        System.out.println("2. remove    - Remove a task");
        System.out.println("3. view      - View all tasks");
        System.out.println("4. edit      - Edit a task");
        System.out.println("5. complete  - Mark a task as completed");
        System.out.println("6. viewp     - View tasks by priority");
        System.out.println("7. exit      - Exit the application");
        System.out.print("> ");
    }

    private static void addTask() {
        try {
            System.out.print("Enter task description: ");
            String description = scanner.nextLine();
            System.out.print("Enter start time (HH:mm): ");
            String startTime = scanner.nextLine();
            System.out.print("Enter end time (HH:mm): ");
            String endTime = scanner.nextLine();
            System.out.print("Enter priority (High, Medium, Low): ");
            String priority = scanner.nextLine();

            Task task = TaskFactory.createTask(description, startTime, endTime, priority);
            scheduleManager.addTask(task);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            LOGGER.warning("Failed to add task due to invalid input: " + e.getMessage());
        }
    }

    private static void removeTask() {
        System.out.print("Enter description of task to remove: ");
        String description = scanner.nextLine();
        try {
            scheduleManager.removeTask(description);
        } catch (TaskNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewTasks() {
        List<Task> tasks = scheduleManager.getTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled for the day.");
        } else {
            System.out.println("\n--- Daily Schedule ---");
            tasks.forEach(System.out::println);
            System.out.println("----------------------");
        }
    }

    private static void editTask() {
        System.out.print("Enter description of the task to edit: ");
        String oldDescription = scanner.nextLine();

        try {
            System.out.println("Enter new details for the task:");
            System.out.print("New description: ");
            String newDescription = scanner.nextLine();
            System.out.print("New start time (HH:mm): ");
            String newStartTime = scanner.nextLine();
            System.out.print("New end time (HH:mm): ");
            String newEndTime = scanner.nextLine();
            System.out.print("New priority (High, Medium, Low): ");
            String newPriority = scanner.nextLine();

            Task updatedTask = TaskFactory.createTask(newDescription, newStartTime, newEndTime, newPriority);
            scheduleManager.editTask(oldDescription, updatedTask);

        } catch (IllegalArgumentException | TaskNotFoundException e) {
            System.out.println(e.getMessage());
            LOGGER.warning("Failed to edit task: " + e.getMessage());
        }
    }

    private static void markTaskCompleted() {
        System.out.print("Enter description of task to mark as completed: ");
        String description = scanner.nextLine();
        try {
            scheduleManager.markTaskCompleted(description);
        } catch (TaskNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewTasksByPriority() {
        System.out.print("Enter priority to view (High, Medium, Low): ");
        String priorityStr = scanner.nextLine();
        try {
            Priority priority = Priority.valueOf(priorityStr.toUpperCase());
            List<Task> tasks = scheduleManager.getTasksByPriority(priority);
            if (tasks.isEmpty()) {
                System.out.println("No tasks found with priority: " + priority);
            } else {
                System.out.println("\n--- Tasks with priority " + priority + " ---");
                tasks.forEach(System.out::println);
                System.out.println("---------------------------------");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Invalid priority specified.");
        }
    }
}