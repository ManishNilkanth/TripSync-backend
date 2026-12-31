package com.tripsync.common.exceptions;

public class UserExistsWithEmailException extends RuntimeException{

    public UserExistsWithEmailException(String message)
    {
        super(message);
    }
}
