package com.example.devsecops;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SonarStatsDTO {

    private String projectName;
    private String projectKey;
    private String subProjectType;

    private int bugs;
    private int vulnerabilities;
    private int codeSmells;

    private double coverage;
    private double duplications;

    private String qualityGate;

    private OffsetDateTime analysisDate;
    
    private List<SonarIssueDTO> issues = new ArrayList<>();
    
    private Map<String, Integer> severityCounts;


    // GETTERS & SETTERS

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getProjectKey() { return projectKey; }
    public void setProjectKey(String projectKey) { this.projectKey = projectKey; }
    
    public String getSubProjectType() { return subProjectType; }
    public void setSubProjectType(String subProjectType) { this.subProjectType = subProjectType; }

    public int getBugs() { return bugs; }
    public void setBugs(int bugs) { this.bugs = bugs; }

    public int getVulnerabilities() { return vulnerabilities; }
    public void setVulnerabilities(int vulnerabilities) { this.vulnerabilities = vulnerabilities; }

    public int getCodeSmells() { return codeSmells; }
    public void setCodeSmells(int codeSmells) { this.codeSmells = codeSmells; }

    public double getCoverage() { return coverage; }
    public void setCoverage(double coverage) { this.coverage = coverage; }

    public double getDuplications() { return duplications; }
    public void setDuplications(double duplications) { this.duplications = duplications; }

    public String getQualityGate() { return qualityGate; }
    public void setQualityGate(String qualityGate) { this.qualityGate = qualityGate; }

    public OffsetDateTime getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(OffsetDateTime analysisDate) { this.analysisDate = analysisDate; }
    
    
    public List<SonarIssueDTO> getIssues() { return issues; }
    public void setIssues(List<SonarIssueDTO> issues) { this.issues = issues != null ? issues : new ArrayList<>(); }
    
    
    public Map<String, Integer> getSeverityCounts() { return severityCounts; }
    public void setSeverityCounts(Map<String, Integer> severityCounts) {
        this.severityCounts = severityCounts;
    }
}
