package com.example.devsecops;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "argocd_result")
public class ArgoCDResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(name = "application_name", nullable = false, unique = true, length = 255)
    private String applicationName;
    
    @Column(name = "source_project_name")
    private String sourceProjectName;

    @Column(name = "project_name", length = 255)
    private String projectName;

    @Column(name = "sync_status", length = 50)
    private String syncStatus;

    @Column(name = "health_status", length = 50)
    private String healthStatus;

    @Column(name = "revision", length = 100)
    private String revision;

    @Column(name = "namespace", length = 100)
    private String namespace;

    @Column(name = "server", length = 255)
    private String server;

    @Column(name = "last_sync_date")
    private LocalDateTime lastSyncDate;

    @Column(name = "sync_message", columnDefinition = "TEXT")
    private String syncMessage;

    @Column(name = "health_message", columnDefinition = "TEXT")
    private String healthMessage;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    //getters et setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public String getApplicationName() {
        return applicationName;
    }

    public void setApplicationName(String applicationName) {
        this.applicationName = applicationName;
    }
    
    public String getSourceProjectName() { return sourceProjectName; }
    public void setSourceProjectName(String sourceProjectName) { this.sourceProjectName = sourceProjectName; }


    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getRevision() {
        return revision;
    }

    public void setRevision(String revision) {
        this.revision = revision;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getServer() {
        return server;
    }

    public void setServer(String server) {
        this.server = server;
    }

    public LocalDateTime getLastSyncDate() {
        return lastSyncDate;
    }

    public void setLastSyncDate(LocalDateTime lastSyncDate) {
        this.lastSyncDate = lastSyncDate;
    }

    public String getSyncMessage() {
        return syncMessage;
    }

    public void setSyncMessage(String syncMessage) {
        this.syncMessage = syncMessage;
    }

    public String getHealthMessage() {
        return healthMessage;
    }

    public void setHealthMessage(String healthMessage) {
        this.healthMessage = healthMessage;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}