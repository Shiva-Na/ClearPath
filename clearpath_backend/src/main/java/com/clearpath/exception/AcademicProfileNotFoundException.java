package com.clearpath.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;

public class AcademicProfileNotFoundException extends RuntimeException{

    public AcademicProfileNotFoundException() {
        super("Academic profile not found.");
    }

    public AcademicProfileNotFoundException(String message){
        super(message);
    }
}
