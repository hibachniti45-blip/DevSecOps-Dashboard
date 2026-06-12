package com.example.devsecops;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "gitlab_project_id"),
           @UniqueConstraint(columnNames = "sonar_project_key")
       })
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gitlab_project_id", unique = true)
    private Long gitlabProjectId;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String visibility;
    
    @Column(name = "sonar_key_frontend", length = 255)
    private String sonarKeyFrontend;

    @Column(name = "sonar_key_backend", length = 255)
    private String sonarKeyBackend;

    @Column(columnDefinition = "TEXT")
    private String developers;

    @Column(columnDefinition = "TEXT")
    private String managers;

    private String priority;
    private String status;
    private String tools;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs
    public Project() {}

    public Project(Long gitlabProjectId, String name, String description, String visibility,
                   String priority, String status, String developers, String managers, String tools) {
        this.gitlabProjectId = gitlabProjectId;
        this.name = name;
        this.description = description;
        this.visibility = visibility;
        this.priority = priority;
        this.status = status;
        this.developers = developers;
        this.managers = managers;
        this.tools = tools;
    }

    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (priority == null) priority = "Medium";
        if (status == null) status = "Open";
        if (tools == null) tools = "sonarqube";
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getGitlabProjectId() { return gitlabProjectId; }
    public void setGitlabProjectId(Long gitlabProjectId) { this.gitlabProjectId = gitlabProjectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
    
    
    public String getSonarKeyFrontend() { return sonarKeyFrontend; }
    public void setSonarKeyFrontend(String sonarKeyFrontend) { this.sonarKeyFrontend = sonarKeyFrontend; }

    public String getSonarKeyBackend() { return sonarKeyBackend; }
    public void setSonarKeyBackend(String sonarKeyBackend) { this.sonarKeyBackend = sonarKeyBackend; }
    

    public String getDevelopers() { return developers; }
    public void setDevelopers(String developers) { this.developers = developers; }

    public String getManagers() { return managers; }
    public void setManagers(String managers) { this.managers = managers; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTools() { return tools; }
    public void setTools(String tools) { this.tools = tools; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}