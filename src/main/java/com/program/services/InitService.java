package com.program.services;

import com.program.config.ConfigManager;
import com.program.exception.JldepException;
import com.program.exception.ProjectAlreadyInitializedException;
import com.program.model.BuildConfig;
import com.program.model.ProjectConfig;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class InitService {

    public void execute(String projectName) throws JldepException {

        File projectDir = new File(projectName);
        File configFile = new File(projectDir,"jldep.xml");

        if (configFile.exists()) {
            throw new ProjectAlreadyInitializedException(projectDir.getAbsolutePath());
        }

        try {
            //Definition of the standard settings
            String sourceDir = "src";
            String outputDir = "build";
            String depsDir = ".deps";
            String mainClass = "com.example.Main";

            Path packagePath = Paths.get(projectName,sourceDir, "com","example");
            Path mainFile = Paths.get(packagePath.toString(), "Main.java");

            Path projectDepsPath = Paths.get(projectName,depsDir);
            Path projectOutputPath = Paths.get(projectName,outputDir);

            //Creation of the standard project directory
            createDirectory(packagePath.toString());
            createDirectory(projectDepsPath.toString());
            createDirectory(projectOutputPath.toString());

            //Template creation
            createTemplateMainClass(mainFile.toString());

            BuildConfig buildConfig = new BuildConfig(mainClass,sourceDir,outputDir,depsDir);
            ProjectConfig projectConfig = new ProjectConfig(projectName, "1.0.0", buildConfig);

            ConfigManager.saveConfig(configFile,projectConfig);
        } catch (IOException e) {
            throw new JldepException("Error while creating standard project directories");
        } catch (Exception e) {
            throw new JldepException("Error while saving config file");
        }

    }

    private void createDirectory(String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void createTemplateMainClass(String filePath) throws IOException {
        File file = new File(filePath);
        if (file.exists()) return;

        try (FileWriter writer = new FileWriter(file)) {

            writer.write("package com.example;\n\n");
            writer.write("public class Main {\n");
            writer.write("    public static void main(String[] args) {\n");
            writer.write("        System.out.println(\"Project initialized!\");\n");
            writer.write("    }\n");
            writer.write("}\n");

        }
    }

}
