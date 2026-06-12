package com.example.devsecops;

public class ArgoCDStatsDTO {
    private String projectName;
    private String applicationName;
    private String syncStatus;
    private String healthStatus;
    private String revision;
    private String namespace;
    private String server;
    private String lastSyncDate;
    private String syncMessage;
    private String healthMessage;

    // Getters and Setters
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getApplicationName() { return applicationName; }
    public void setApplicationName(String applicationName) { this.applicationName = applicationName; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }

    public String getRevision() { return revision; }
    public void setRevision(String revision) { this.revision = revision; }

    public String getNamespace() { return namespace; }
    public void setNamespace(String namespace) { this.namespace = namespace; }

    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }

    public String getLastSyncDate() { return lastSyncDate; }
    public void setLastSyncDate(String lastSyncDate) { this.lastSyncDate = lastSyncDate; }

    public String getSyncMessage() { return syncMessage; }
    public void setSyncMessage(String syncMessage) { this.syncMessage = syncMessage; }

    public String getHealthMessage() { return healthMessage; }
    public void setHealthMessage(String healthMessage) { this.healthMessage = healthMessage; }
}