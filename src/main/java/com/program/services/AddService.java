package com.program.services;

import com.program.config.ConfigManager;
import com.program.exception.DependencyNotFoundException;
import com.program.exception.InvalidProjectException;
import com.program.exception.JldepException;
import com.program.model.Dependency;
import com.program.model.ProjectConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class AddService {

    public void execute(String jarFilePath) throws JldepException {
        File configFile = new File("jldep.xml");

        if (!configFile.exists()) {
            throw new InvalidProjectException("No jldep project found in this folder, execute 'jldep init' for initializing.");
        }

        Path sourcePath = Paths.get(jarFilePath);
        if (!Files.exists(sourcePath)) {
            throw new DependencyNotFoundException(jarFilePath);
        }

        try {
            ProjectConfig config = ConfigManager.loadConfig(configFile);
            String depsDirName = config.getBuildConfig().getDependenciesDir();

            Path depsDirPath = Paths.get(depsDirName);
            if (!Files.exists(depsDirPath)) {
                Files.createDirectory(depsDirPath);
            }

            String fileName = sourcePath.getFileName().toString();
            Path destinationPath = depsDirPath.resolve(fileName);

            Files.copy(sourcePath,destinationPath, StandardCopyOption.REPLACE_EXISTING);

            String relativePath = destinationPath.toString().replace("\\","/");

            boolean alreadyExists = config.getDependencies().stream()
                    .anyMatch(dep -> dep.getName().equals(fileName));

            if (!alreadyExists) {
                config.addDependency(new Dependency(fileName, relativePath));
                ConfigManager.saveConfig(configFile, config);
                System.out.println("Dependency '" + fileName + "' added successfully!");
            } else {
                System.out.println("Dependency '" + fileName + "' updated on directory: " + depsDirName);
            }

        } catch (IOException e) {
            throw new JldepException("Error while copying JAR file: " + e.getMessage(),e);
        } catch (Exception e) {
            throw new JldepException("Error while updating config file: " + e.getMessage(),e);
        }

    }

}
