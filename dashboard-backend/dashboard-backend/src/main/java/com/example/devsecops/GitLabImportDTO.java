package com.example.devsecops;

public class GitLabImportDTO {
    private Long gitlabProjectId;
    private String name;
    private String description;
    private String visibility;
    private String sonarKey;       

    // Getters & Setters
    public Long getGitlabProjectId() { return gitlabProjectId; }
    public void setGitlabProjectId(Long gitlabProjectId) { this.gitlabProjectId = gitlabProjectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public String getSonarKey() { return sonarKey; }
    public void setSonarKey(String sonarKey) { this.sonarKey = sonarKey; }
}