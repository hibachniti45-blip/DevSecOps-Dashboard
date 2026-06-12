package com.example.devsecops;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
public class SonarResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    private int bugs;
    private int vulnerabilities;
    private int codeSmells;
    private double coverage;
    private double duplications;

    private String qualityGate;
    private OffsetDateTime analysisDate;

    // Getters & Setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Project getProject() { return project; }

    public void setProject(Project project) { this.project = project; }

    public int getBugs() { return bugs; }

    public void setBugs(int bugs) { this.bugs = bugs; }

    public int getVulnerabilities() { return vulnerabilities; }

    public void setVulnerabilities(int vulnerabilities) { this.vulnerabilities = vulnerabilities; }

    public int getCodeSmells() { return codeSmells; }

    public void setCodeSmells(int codeSmells) { this.codeSmells = codeSmells; }

    public double getCoverage() { return coverage; }

    public void setCoverage(double coverage) { this.coverage = coverage; }

    public double getDuplications() { return duplications; }

    public void setDuplications(double duplications) { this.duplications = duplications; }

    public String getQualityGate() { return qualityGate; }

    public void setQualityGate(String qualityGate) { this.qualityGate = qualityGate; }

    public OffsetDateTime getAnalysisDate() { return analysisDate; }

    public void setAnalysisDate(OffsetDateTime analysisDate) { this.analysisDate = analysisDate; }
}
