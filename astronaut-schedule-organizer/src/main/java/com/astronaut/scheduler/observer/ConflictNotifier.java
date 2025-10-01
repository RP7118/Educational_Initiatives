package com.astronaut.scheduler.observer;

/**
 * A concrete observer that prints notification messages to the console.
 * This is used to display conflict errors and other status updates to the user.
 */
public class ConflictNotifier implements Observer {
    /**
     * Prints the received message to the standard output.
     *
     * @param message The notification message from the subject.
     */
    @Override
    public void update(String message) {
        System.out.println(message);
    }
}
