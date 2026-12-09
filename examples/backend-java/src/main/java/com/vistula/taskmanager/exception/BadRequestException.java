package com.vistula.taskmanager.exception;

/** Thrown when the client sent invalid data (e.g. a categoryId that does not exist). Turned into 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
