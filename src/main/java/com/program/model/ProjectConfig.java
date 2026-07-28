package com.program.model;

import java.util.ArrayList;
import java.util.List;

public class ProjectConfig {

    private String name;
    private String version;
    private BuildConfig buildConfig;
    private List<Dependency> dependencies = new ArrayList<>();

    public ProjectConfig(String name, String version, BuildConfig buildConfig) {
        this.name = name;
        this.version = version;
        this.buildConfig = buildConfig;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public BuildConfig getBuildConfig() {
        return buildConfig;
    }

    public List<Dependency> getDependencies() {
        return dependencies;
    }

    public void addDependency(Dependency dependency) {
        this.dependencies.add(dependency);
    }
}
