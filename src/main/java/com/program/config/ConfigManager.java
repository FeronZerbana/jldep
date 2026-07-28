package com.program.config;

import com.program.model.BuildConfig;
import com.program.model.Dependency;
import com.program.model.ProjectConfig;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;

public class ConfigManager {

    public static void saveConfig(File xmlFile, ProjectConfig config) throws Exception{

        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
        Document document = docBuilder.newDocument();

        //Tag raiz <project>
        Element rootElement = document.createElement("project");
        document.appendChild(rootElement);

        //Meta
        Element name = document.createElement("name");
        name.setTextContent(config.getName());
        rootElement.appendChild(name);

        Element version = document.createElement("version");
        version.setTextContent(config.getVersion());
        rootElement.appendChild(version);

        //Tag <build>

        Element build = document.createElement("build");

        Element mainClass = document.createElement("mainClass");
        mainClass.setTextContent(config.getBuildConfig().getMainClass());
        build.appendChild(mainClass);

        Element sourceDir = document.createElement("sourceDir");
        sourceDir.setTextContent(config.getBuildConfig().getSourceDir());
        build.appendChild(sourceDir);

        Element outputDir = document.createElement("outputDir");
        outputDir.setTextContent(config.getBuildConfig().getOutputDir());
        build.appendChild(outputDir);

        Element dependenciesDir = document.createElement("dependenciesDir");
        dependenciesDir.setTextContent(config.getBuildConfig().getDependenciesDir());
        build.appendChild(dependenciesDir);

        rootElement.appendChild(build);

        //Tag <dependencies>

        Element dependencies = document.createElement("dependencies");
        for (Dependency dep : config.getDependencies()) {
            Element dependency = document.createElement("dependency");

            Element depName = document.createElement("name");
            depName.setTextContent(dep.getName());
            dependency.appendChild(depName);

            Element depPath = document.createElement("path");
            depPath.setTextContent(dep.getPath());
            dependency.appendChild(depPath);

            dependencies.appendChild(dependency);
        }
        rootElement.appendChild(dependencies);

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(document);
        StreamResult result = new StreamResult(xmlFile);
        transformer.transform(source, result);

    }

    public static ProjectConfig loadConfig(File xmlFile) throws Exception {

        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
        Document doc = docBuilder.parse(xmlFile);
        doc.getDocumentElement().normalize();

        String name = doc.getElementsByTagName("name").item(0).getTextContent();
        String version = doc.getElementsByTagName("version").item(0).getTextContent();

        Element buildElem = (Element) doc.getElementsByTagName("build").item(0);
        String mainClass = buildElem.getElementsByTagName("mainClass").item(0).getTextContent();
        String sourceDir = buildElem.getElementsByTagName("sourceDir").item(0).getTextContent();
        String outputDir = buildElem.getElementsByTagName("outputDir").item(0).getTextContent();
        String dependenciesDir = buildElem.getElementsByTagName("dependenciesDir").item(0).getTextContent();

        BuildConfig buildConfig = new BuildConfig(mainClass,sourceDir,outputDir,dependenciesDir);
        ProjectConfig projectConfig = new ProjectConfig(name,version,buildConfig);

        NodeList depList = doc.getElementsByTagName("dependency");
        for (int i = 0; i<depList.getLength(); i++) {
            Node node = depList.item(i);

            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element depElem = (Element) node;
                String depName = depElem.getElementsByTagName("name").item(0).getTextContent();
                String depPath = depElem.getElementsByTagName("path").item(0).getTextContent();
                projectConfig.addDependency(new Dependency(depName, depPath));
            }
        }

        return projectConfig;
    }

}
