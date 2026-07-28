package com.program.exception;

public class JldepException extends Exception{

    public JldepException(String message) {
        super(message);
    }

    public JldepException(String message, Throwable cause) {
        super(message,cause);
    }

}
