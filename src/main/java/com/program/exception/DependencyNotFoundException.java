package com.program.exception;

public class DependencyNotFoundException extends JldepException {
    public DependencyNotFoundException(String path) {
        super("Specified JAR wasn't found on the specified path: " + path);
    }
}
