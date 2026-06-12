package com.example.devsecops;

import java.util.List;

public class DashboardProjectDTO {
    private Long projectId;
    private String projectName;
    private String developers;
    private List<SonarStatsDTO> sonarResults;
    private List<ArgoCDStatsDTO> argoResults;

    // Getters et Setters
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getDevelopers() { return developers; }
    public void setDevelopers(String developers) { this.developers = developers; }

    public List<SonarStatsDTO> getSonarResults() { return sonarResults; }
    public void setSonarResults(List<SonarStatsDTO> sonarResults) { this.sonarResults = sonarResults; }

    public List<ArgoCDStatsDTO> getArgoResults() { return argoResults; }
    public void setArgoResults(List<ArgoCDStatsDTO> argoResults) { this.argoResults = argoResults; }
}