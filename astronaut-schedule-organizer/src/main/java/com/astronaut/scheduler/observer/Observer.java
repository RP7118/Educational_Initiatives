package com.astronaut.scheduler.observer;

/**
 * An interface for objects that observe subjects.
 * Observers are notified when the state of the subject they are observing changes.
 */
public interface Observer {
    /**
     * This method is called by the subject to notify the observer of a change.
     *
     * @param message The notification message from the subject.
     */
    void update(String message);
}
