package com.tripsync.exceptions;

public class UserExistsWithEmailException extends RuntimeException{

    public UserExistsWithEmailException(String message)
    {
        super(message);
    }
}
