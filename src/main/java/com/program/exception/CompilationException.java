package com.program.exception;

public class CompilationException extends JldepException {
    public CompilationException(String details) {
        super("Fail on project compiling: " + details);
    }
}
