package com.example.devsecops;

import java.time.OffsetDateTime;

public class SonarIssueDTO {
    private String key;
    private String type;       
    private String severity;   
    private String status;
    private String message;
    private String component;
    private int line;
    private OffsetDateTime creationDate;
    private OffsetDateTime updateDate;

    // Getters & Setters
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }

    public int getLine() { return line; }
    public void setLine(int line) { this.line = line; }

    public OffsetDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(OffsetDateTime creationDate) { this.creationDate = creationDate; }

    public OffsetDateTime getUpdateDate() { return updateDate; }
    public void setUpdateDate(OffsetDateTime updateDate) { this.updateDate = updateDate; }
}