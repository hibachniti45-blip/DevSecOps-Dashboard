package com.example.devsecops;

public class ProjectReportDTO {

    private Project project;
    private SonarStatsDTO sonarStats1;
    private SonarStatsDTO sonarStats2;
    private ArgoCDStatsDTO argocd;

    public ProjectReportDTO() {}

    // ✅ constructeur complet
    public ProjectReportDTO(Project project,
                            SonarStatsDTO sonarStats1,
                            SonarStatsDTO sonarStats2,
                            ArgoCDStatsDTO argocd) {
        this.project = project;
        this.sonarStats1 = sonarStats1;
        this.sonarStats2 = sonarStats2;
        this.argocd = argocd;
    }

    // ✅ constructeur compatible avec ton erreur (3 paramètres)
    public ProjectReportDTO(Project project,
                            SonarStatsDTO sonarStats1,
                            SonarStatsDTO sonarStats2) {
        this.project = project;
        this.sonarStats1 = sonarStats1;
        this.sonarStats2 = sonarStats2;
        this.argocd = null; // pas fourni
    }

    public Project getProject() {
        return project;
    }

    public SonarStatsDTO getSonarFrontend() {
        return sonarStats1;
    }

    public SonarStatsDTO getSonarBackend() {
        return sonarStats2;
    }

    public ArgoCDStatsDTO getArgocd() {
        return argocd;
    }

    public void setArgocd(ArgoCDStatsDTO argocd) {
        this.argocd = argocd;
    }
}