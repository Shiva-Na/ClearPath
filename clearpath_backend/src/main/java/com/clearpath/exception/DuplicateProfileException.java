package com.clearpath.exception;

public class DuplicateProfileException extends RuntimeException{

    public DuplicateProfileException(){
        super("Academic profile already exists.");
    }

    public DuplicateProfileException(String message){
        super(message);
    }
}
