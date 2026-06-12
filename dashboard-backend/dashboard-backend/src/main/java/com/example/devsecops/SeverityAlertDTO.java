package com.example.devsecops;

import java.util.Map;

public class SeverityAlertDTO {

    private String projectKey;
    private Map<String, Integer> severityCounts;
    private String type = "SEVERITY_ALERT";

    public SeverityAlertDTO(String projectKey, Map<String, Integer> severityCounts) {
        this.projectKey = projectKey;
        this.severityCounts = severityCounts;
    }

    public String getProjectKey() { return projectKey; }
    public Map<String, Integer> getSeverityCounts() { return severityCounts; }
    public String getType() { return type; }
}
