package com.example.devsecops;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "nexus_results")
public class NexusResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String projectName;

    private int criticalVulnerabilities;
    private int highVulnerabilities;
    private int mediumVulnerabilities;

    private String scanStatus;

    private LocalDate scanDate;

    public NexusResult() {
    }

    public Long getId() {
        return id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public int getCriticalVulnerabilities() {
        return criticalVulnerabilities;
    }

    public void setCriticalVulnerabilities(int criticalVulnerabilities) {
        this.criticalVulnerabilities = criticalVulnerabilities;
    }

    public int getHighVulnerabilities() {
        return highVulnerabilities;
    }

    public void setHighVulnerabilities(int highVulnerabilities) {
        this.highVulnerabilities = highVulnerabilities;
    }

    public int getMediumVulnerabilities() {
        return mediumVulnerabilities;
    }

    public void setMediumVulnerabilities(int mediumVulnerabilities) {
        this.mediumVulnerabilities = mediumVulnerabilities;
    }

    public String getScanStatus() {
        return scanStatus;
    }

    public void setScanStatus(String scanStatus) {
        this.scanStatus = scanStatus;
    }

    public LocalDate getScanDate() {
        return scanDate;
    }

    public void setScanDate(LocalDate scanDate) {
        this.scanDate = scanDate;
    }
}