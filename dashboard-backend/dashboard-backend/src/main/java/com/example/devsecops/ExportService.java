package com.example.devsecops;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ExportService {

    private final ProjectRepository projectRepository;
    private final SonarService sonarService;
    private final ArgoCDService argocdService;
    private final ServicePDF servicePDF;
    private final ServiceExcel serviceExcel;

    public ExportService(ProjectRepository projectRepository,
                         SonarService sonarService,
                         ArgoCDService argocdService,
                         ServicePDF servicePDF,
                         ServiceExcel serviceExcel) {

        this.projectRepository = projectRepository;
        this.sonarService = sonarService;
        this.argocdService = argocdService;
        this.servicePDF = servicePDF;
        this.serviceExcel = serviceExcel;
    }

    // ================= GET PROJECT =================
    public Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
    }

    // ================= FULL REPORT =================
    public ProjectReportDTO getFullReport(Long projectId) {

        Project project = getProject(projectId);

        // 1. Récupérer les stats SonarCloud
        List<SonarStatsDTO> sonarList = sonarService.getStatsForGitLabProject(project.getName());

        SonarStatsDTO sonarFrontend = sonarList.stream()
                .filter(s -> "frontend".equalsIgnoreCase(s.getSubProjectType()))
                .findFirst()
                .orElse(null);

        SonarStatsDTO sonarBackend = sonarList.stream()
                .filter(s -> "backend".equalsIgnoreCase(s.getSubProjectType()))
                .findFirst()
                .orElse(null);

        // 2. ✅ Récupérer les stats ArgoCD avec la même logique de matching que dans ProjectController
        ArgoCDStatsDTO argocdStats = getArgoCDStatsForProject(project);

        return new ProjectReportDTO(project, sonarFrontend, sonarBackend, argocdStats);
    }

    // ✅ Méthode avec la même logique de matching que dans ProjectController
    private ArgoCDStatsDTO getArgoCDStatsForProject(Project project) {
        try {
            List<ArgoCDResult> allResults = argocdService.getAllArgoCDResultsFromDB();
            
            if (allResults == null || allResults.isEmpty()) {
                System.out.println("⚠️ Aucun résultat ArgoCD dans la base");
                return null;
            }
            
            // Utiliser la même logique de matching que dans ProjectController
            ArgoCDResult argoResult = allResults.stream()
                    .filter(result -> matchesProjectWithArgoApp(project, result.getApplicationName()))
                    .findFirst()
                    .orElse(null);
            
            if (argoResult != null) {
                ArgoCDStatsDTO dto = new ArgoCDStatsDTO();
                dto.setApplicationName(argoResult.getApplicationName());
                dto.setSyncStatus(argoResult.getSyncStatus());
                dto.setHealthStatus(argoResult.getHealthStatus());
                dto.setProjectName(argoResult.getProjectName());
                dto.setNamespace(argoResult.getNamespace());
                dto.setRevision(argoResult.getRevision());
                dto.setServer(argoResult.getServer());
                
                if (argoResult.getUpdatedAt() != null) {
                    dto.setLastSyncDate(argoResult.getUpdatedAt().toString());
                }
                
                System.out.println("✅ ArgoCD trouvé pour " + project.getName() + 
                                 " → App: " + argoResult.getApplicationName());
                return dto;
            } else {
                System.out.println("⚠️ Aucun ArgoCD trouvé pour le projet: " + project.getName());
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erreur récupération ArgoCD: " + e.getMessage());
        }
        
        return null;
    }

    // ✅ Copier la même méthode de matching que dans ProjectController
    private boolean matchesProjectWithArgoApp(Project project, String argoAppName) {
        String projectName = project.getName().toLowerCase().trim();
        String argoName = argoAppName.toLowerCase().trim();
        
        // 1. Correspondance exacte
        if (argoName.equals(projectName)) return true;
        
        // 2. Projet-ANME → anme-app
        if (projectName.contains("projet-")) {
            String projectCore = projectName.replace("projet-", "");
            if (argoName.contains(projectCore) || projectCore.contains(argoName)) {
                return true;
            }
        }
        
        // 3. Normalisation
        String normalizedProject = projectName.replaceAll("[-_]", "");
        String normalizedArgo = argoName.replaceAll("[-_]", "");
        
        if (normalizedProject.equals(normalizedArgo)) return true;
        if (normalizedArgo.contains(normalizedProject) || normalizedProject.contains(normalizedArgo)) return true;
        
        // 4. Mots-clés
        String[] projectWords = projectName.split("[-_\\s]+");
        String[] argoWords = argoName.split("[-_\\s]+");
        
        for (String pw : projectWords) {
            if (pw.length() < 3) continue;
            for (String aw : argoWords) {
                if (aw.length() < 3) continue;
                if (pw.equals(aw)) return true;
            }
        }
        
        return false;
    }

    // ================= PDF =================
    public byte[] generatePdf(Long id) {
        ProjectReportDTO report = getFullReport(id);
        System.out.println("📄 Génération PDF pour projet ID " + id + 
                         " | ArgoCD présent: " + (report.getArgocd() != null));
        return servicePDF.generate(report);
    }

    // ================= EXCEL =================
    public byte[] generateExcel(Long id) {
        ProjectReportDTO report = getFullReport(id);
        System.out.println("📊 Génération Excel pour projet ID " + id + 
                         " | ArgoCD présent: " + (report.getArgocd() != null));
        return serviceExcel.generate(report);
    }
}