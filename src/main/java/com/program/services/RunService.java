package com.program.services;

import com.program.config.ConfigManager;
import com.program.exception.CompilationException;
import com.program.exception.ExecutionException;
import com.program.exception.InvalidProjectException;
import com.program.exception.JldepException;
import com.program.model.ProjectConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RunService {

    public void execute(String mainClassOverride) throws JldepException {

        File configFile = new File("jldep.xml");

        if (!configFile.exists()) {
            throw new InvalidProjectException("No jldep project found in this folder, execute 'jldep init' for initializing.");
        }

        try {
            ProjectConfig projectConfig = ConfigManager.loadConfig(configFile);

            String targetMainClass = (mainClassOverride != null && !mainClassOverride.isBlank())
                    ? mainClassOverride
                    : projectConfig.getBuildConfig().getMainClass();

            String sourceDir = projectConfig.getBuildConfig().getSourceDir();
            String outputDir = projectConfig.getBuildConfig().getOutputDir();
            String depsDir = projectConfig.getBuildConfig().getDependenciesDir();

            String classPath = buildClassPath(outputDir, depsDir);

            compileSources(sourceDir,outputDir,classPath);

            runApplication(targetMainClass, classPath);


        } catch (JldepException e) {
            throw e;
        } catch (Exception e) {
            throw new ExecutionException("Unexpected error during execution: " + e.getMessage(),e);
        }

    }

    private String buildClassPath(String outputDir, String depsDir) throws IOException {

        List<String> cpElements = new ArrayList<>();
        cpElements.add(new File(outputDir).getAbsolutePath());

        File depsFolder = new File(depsDir);

        if (depsFolder.exists() && depsFolder.isDirectory()) {
            File[] jarFiles = depsFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar"));
            if (jarFiles != null) {
                for (File jar : jarFiles) {
                    cpElements.add(jar.getAbsolutePath());
                }
            }
        }

        return String.join(File.pathSeparator,cpElements);
    }

    private void compileSources(String sourceDir, String outputDir, String classPath) throws IOException, JldepException {

        List<String> javaFiles;
        Path srcPath = Paths.get(sourceDir);

        if (!Files.exists(srcPath)) {
            throw new CompilationException("Source code directory '" + sourceDir + "' not found");
        }

        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(p -> p.toString().endsWith(".java"))
                    .map(Path::toString)
                    .collect(Collectors.toList());
        }

        if (javaFiles.isEmpty()) {
            throw new CompilationException("No java files found in '"+sourceDir+"'.");
        }

        List<String> command = new ArrayList<>();
        command.add("javac");
        command.add("-d");
        command.add(outputDir);
        command.add("-cp");
        command.add(classPath);
        command.addAll(javaFiles);

        ProcessBuilder pb = new ProcessBuilder(command);

        Process process = pb.start();
        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new CompilationException("An error occurred during compilation [exitcode: "+exitCode+"]");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CompilationException("Compilation process was cancelled.");
        }
    }

    private void runApplication(String mainClass, String classPath) throws JldepException, IOException{
        List<String> command = new ArrayList<>();
        command.add("java");
        command.add("-cp");
        command.add(classPath);
        command.add(mainClass);

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.inheritIO();

        Process process = pb.start();
        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.err.println("\n[jldep] Application closed with error code: " + exitCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExecutionException("Application execution was interrupted.",e);
        }
    }

}
