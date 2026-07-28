package com.program.exception;

public class ProjectAlreadyInitializedException extends JldepException {
    public ProjectAlreadyInitializedException(String path) {
        super("There is an already initialized project at: " + path);
    }
}
