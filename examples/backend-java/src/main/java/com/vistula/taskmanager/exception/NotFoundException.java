package com.vistula.taskmanager.exception;

/** Thrown when a record does not exist. Turned into 404 Not Found. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
