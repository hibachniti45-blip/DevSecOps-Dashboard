package com.example.devsecops;


public class ProjectAnalysisDTO {

    private Long id;
    private String name;
    private String description;
    
    // ✅ outils
    private boolean sonar;
    private boolean argo;

    // analyse globale
    private boolean analyzed;

    public ProjectAnalysisDTO() {}

    public ProjectAnalysisDTO(Project p, boolean sonar, boolean argo) {
        this.id = p.getId();
        this.name = p.getName();
        this.description = p.getDescription();
        this.sonar = sonar;
        this.argo = argo;
        this.analyzed = sonar || argo;  // ✅ analysé si Sonar OU Argo actif
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    
    public boolean isSonar() { return sonar; }
    public boolean isArgo() { return argo; }
    
    // IMPORTANT : nom standard JSON
    public boolean getAnalyzed() { return analyzed; }

    public void setAnalyzed(boolean analyzed) { this.analyzed = analyzed; }
}