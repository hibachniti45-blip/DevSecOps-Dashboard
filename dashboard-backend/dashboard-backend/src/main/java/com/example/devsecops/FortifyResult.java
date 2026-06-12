package com.example.devsecops;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "fortify_result")
public class FortifyResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String projectName;

    private int criticalIssues;
    private int highIssues;
    private int mediumIssues;
    private int lowIssues;

    private String securityScore;

    private LocalDate scanDate;

    public FortifyResult() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public int getCriticalIssues() {
        return criticalIssues;
    }

    public void setCriticalIssues(int criticalIssues) {
        this.criticalIssues = criticalIssues;
    }

    public int getHighIssues() {
        return highIssues;
    }

    public void setHighIssues(int highIssues) {
        this.highIssues = highIssues;
    }

    public int getMediumIssues() {
        return mediumIssues;
    }

    public void setMediumIssues(int mediumIssues) {
        this.mediumIssues = mediumIssues;
    }

    public int getLowIssues() {
        return lowIssues;
    }

    public void setLowIssues(int lowIssues) {
        this.lowIssues = lowIssues;
    }

    public String getSecurityScore() {
        return securityScore;
    }

    public void setSecurityScore(String securityScore) {
        this.securityScore = securityScore;
    }

    public LocalDate getScanDate() {
        return scanDate;
    }

    public void setScanDate(LocalDate scanDate) {
        this.scanDate = scanDate;
    }
}