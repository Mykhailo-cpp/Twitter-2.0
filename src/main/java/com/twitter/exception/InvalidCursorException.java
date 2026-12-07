package com.twitter.exception;

public class InvalidCursorException extends RuntimeException {

    public InvalidCursorException() {
        super("Invalid page cursor");
    }
}
