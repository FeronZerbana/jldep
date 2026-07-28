package com.program.model;

public class BuildConfig {

    private String mainClass;
    private String sourceDir;
    private String outputDir;
    private String dependenciesDir;

    public BuildConfig(String mainClass, String sourceDir, String outputDir, String dependenciesDir) {
        this.mainClass = mainClass;
        this.sourceDir = sourceDir;
        this.outputDir = outputDir;
        this.dependenciesDir = dependenciesDir;
    }

    public void setMainClass(String mainClass) {
        this.mainClass = mainClass;
    }

    public String getMainClass() {
        return mainClass;
    }

    public String getSourceDir() {
        return sourceDir;
    }

    public String getOutputDir() {
        return outputDir;
    }

    public String getDependenciesDir() {
        return dependenciesDir;
    }
}
