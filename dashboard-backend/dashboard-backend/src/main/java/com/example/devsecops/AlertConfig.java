package com.example.devsecops;

import jakarta.persistence.*;

@Entity
@Table(name = "alert_config")
public class AlertConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String severity; // BLOCKER, CRITICAL, MAJOR, MINOR, INFO

    private int threshold;

    private boolean enabled;

    // mode global
    private String mode; 
    // BLOCKER_ONLY | CRITICAL_HIGH | ALL

    public AlertConfig() {}

    public AlertConfig(String severity, int threshold, boolean enabled, String mode) {
        this.severity = severity;
        this.threshold = threshold;
        this.enabled = enabled;
        this.mode = mode;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public int getThreshold() { return threshold; }
    public void setThreshold(int threshold) { this.threshold = threshold; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
}