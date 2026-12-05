package com.clearpath.exception;

public class DuplicateSubjectException extends RuntimeException {

    public DuplicateSubjectException() {
        super("Subject code already exists.");
    }

    public DuplicateSubjectException(String message) {
        super(message);
    }
}
