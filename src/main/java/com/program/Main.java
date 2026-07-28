package com.program;

import com.program.exception.JldepException;
import com.program.services.AddService;
import com.program.services.InitService;
import com.program.services.RunService;

public class Main {

    private static final InitService initService = new InitService();
    private static final AddService addService = new AddService();
    private static final RunService runService = new RunService();

    static void main(String[] args) {

        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args [0].toLowerCase();

        try {
            switch (command) {
                case "init" -> handleInit(args);
                case "add" -> handleAdd(args);
                case "run" -> handleRun(args);

                case "--help" -> printUsage();
                case "-h" -> printUsage();
                case "help" -> printUsage();

                default -> {
                    System.err.println("[ERROR] Unknown command: '"+command+"'");
                    printUsage();
                    System.exit(1);
                }
            }
        } catch (JldepException e) {
            System.err.println("\n[jldep ERROR] " + e.getLocalizedMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("[jldep UNEXPECTED ERROR] " + e.getMessage());
            System.exit(1);
        }

    }

    private static void handleInit(String[] args) throws JldepException {

        String projectName = "my-app";

        if (args.length > 1 && !args[1].startsWith("-")) {
            projectName = args[1];
        }

        initService.execute(projectName);
        System.out.println("Project: '" + projectName + "' successfully initialized!");

    }

    private static void handleAdd(String[] args) throws JldepException {
        if (args.length < 2) {
            System.err.println("[ERROR] Expecting: 'jldep add path/folder/file.jar'");
            System.exit(1);
        }

        String jarPath = args[1];
        addService.execute(jarPath);
    }

    private static void handleRun(String[] args) throws JldepException {
        String mainClassOverride = null;

        for (int i = 1; i < args.length; i++) {
            if ("--main".equals(args[i]) || "-m".equals(args[i])) {
                if (i+1 < args.length) {
                    mainClassOverride = args[i+1];
                    break;
                } else {
                    System.err.println("[ERROR] Flas --main requires mainClass name");
                    System.exit(1);
                }
            }
        }

        runService.execute(mainClassOverride);
    }

    private static void printUsage() {
        System.out.println("jldep - Local simplified dependencies manager for java");
        System.out.println("Use:");
        System.out.println("    jldep init [project-name]                Initializes jldep project directories tree.");
        System.out.println("    jldep add <path-to-jar-file/file.jar>    Adds and copy a jar file to the project.");
        System.out.println("    jldep run [--main class.Main]            Compile and execute application.");
        System.out.println("\n    jldep help                               Shows this message.");
    }

}