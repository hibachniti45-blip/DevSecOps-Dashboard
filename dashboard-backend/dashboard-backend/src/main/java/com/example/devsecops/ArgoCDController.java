package com.example.devsecops;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.*;
import java.util.stream.Collectors;



//cette classe expose des API REST pour communiquer avec Argocd


@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/argocd")
public class ArgoCDController {

	
	//injection des services (ArgoCDService pour recuperer les donnees depuis argocd et ProjectService pour recuperer les projets)
    private final ArgoCDService argocdService;
    private final ProjectService projectService;

    public ArgoCDController(ArgoCDService argocdService, ProjectService projectService) {
        this.argocdService = argocdService;
        this.projectService = projectService;
    }

    
    
    
    //cette fonction permet de tester cnxn a argocd c'est a dire tester si argocd fonctionne ou nn
    @GetMapping("/test-connection")
    public Map<String, Object> testConnection() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ArgoCDStatsDTO> stats = argocdService.getAllApplicationStats();
            result.put("success", true);
            result.put("applications", stats);
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return result;
    }

    
    
    //cette fonction retourne tous les app argocd
    @GetMapping("/applications")
    public List<Map<String, Object>> getAllApplications() {
        return argocdService.getAllApplications();
    }

    
    //cette fonction retourne les statistiques des app analyser avec argocd
    @GetMapping("/stats")
    public List<ArgoCDStatsDTO> getAllStats() {
        return argocdService.getAllApplicationStats();
    }

    
    
    //cette fonction permet de retourner les resultats d'analyses des projets assigner a l'utilisateur connecter
    @GetMapping("/stats/developer")
    public List<ArgoCDStatsDTO> getStatsForDeveloper(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        
        String username = jwt.getClaim("preferred_username");
        if (username == null || username.trim().isEmpty()) {
            username = jwt.getSubject();
        }
        final String finalUsername = username != null ? username.trim() : "";

        System.out.println("🔍 Récupération stats ArgoCD pour développeur: " + finalUsername);

        List<Project> developerProjects = projectService.getAllProjects().stream()
            .filter(p -> {
                if (p.getDevelopers() == null || p.getDevelopers().trim().isEmpty()) return false;
                return Arrays.stream(p.getDevelopers().split(","))
                        .map(String::trim)
                        .anyMatch(dev -> dev.equalsIgnoreCase(finalUsername));
            })
            .collect(Collectors.toList());

        System.out.println("📁 Projets du développeur (" + developerProjects.size() + "): " 
                + developerProjects.stream().map(Project::getName).collect(Collectors.toList()));

        if (developerProjects.isEmpty()) {
            System.out.println("⚠️ Aucun projet assigné à l'utilisateur " + finalUsername);
            return Collections.emptyList();
        }

        List<ArgoCDStatsDTO> allStats = argocdService.getAllApplicationStats();

        List<ArgoCDStatsDTO> filteredStats = allStats.stream()
            .filter(stat -> matchesAnyProject(stat.getApplicationName(), developerProjects))
            .collect(Collectors.toList());

        System.out.println("✅ Applications ArgoCD filtrées pour " + finalUsername + " : " + filteredStats.size());

        if (filteredStats.isEmpty() && !allStats.isEmpty()) {
            System.out.println("⚠️ Aucun match trouvé.");
            System.out.println("   → Projets utilisateur : " + 
                developerProjects.stream().map(Project::getName).collect(Collectors.toList()));
            System.out.println("   → Applications ArgoCD : " + 
                allStats.stream().map(ArgoCDStatsDTO::getApplicationName).collect(Collectors.toList()));
        }

        return filteredStats;
    }
    
 // Ajoutez cette méthode dans ArgoCDController.java

    @GetMapping("/stats/manager")
    public List<ArgoCDStatsDTO> getStatsForManager(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        
        String username = jwt.getClaim("preferred_username");
        if (username == null || username.trim().isEmpty()) {
            username = jwt.getSubject();
        }
        final String finalUsername = username != null ? username.trim() : "";

        System.out.println("🔍 Récupération stats ArgoCD pour manager: " + finalUsername);

        // Récupérer les projets dont l'utilisateur est MANAGER
        List<Project> managerProjects = projectService.getAllProjects().stream()
            .filter(p -> {
                if (p.getManagers() == null || p.getManagers().trim().isEmpty()) return false;
                return Arrays.stream(p.getManagers().split(","))
                        .map(String::trim)
                        .anyMatch(manager -> manager.equalsIgnoreCase(finalUsername));
            })
            .collect(Collectors.toList());

        System.out.println("📁 Projets du manager (" + managerProjects.size() + "): " 
                + managerProjects.stream().map(Project::getName).collect(Collectors.toList()));

        if (managerProjects.isEmpty()) {
            System.out.println("⚠️ Aucun projet assigné au manager " + finalUsername);
            return Collections.emptyList();
        }

        List<ArgoCDStatsDTO> allStats = argocdService.getAllApplicationStats();

        List<ArgoCDStatsDTO> filteredStats = allStats.stream()
            .filter(stat -> matchesAnyProject(stat.getApplicationName(), managerProjects))
            .collect(Collectors.toList());

        System.out.println("✅ Applications ArgoCD filtrées pour manager " + finalUsername + " : " + filteredStats.size());

        if (filteredStats.isEmpty() && !allStats.isEmpty()) {
            System.out.println("⚠️ Aucun match trouvé pour le manager.");
            System.out.println("   → Projets manager : " + 
                managerProjects.stream().map(Project::getName).collect(Collectors.toList()));
            System.out.println("   → Applications ArgoCD : " + 
                allStats.stream().map(ArgoCDStatsDTO::getApplicationName).collect(Collectors.toList()));
        }

        return filteredStats;
    }
    

    /**
     * Matching normalisé (recommandé)
     */
    private boolean matchesAnyProject(String appName, List<Project> projects) {
        if (appName == null || appName.trim().isEmpty()) return false;

        // Nettoyage avancé de l'application
        String appNormalized = normalizeName(appName);

        for (Project project : projects) {
            if (project.getName() == null) continue;

            String projNormalized = normalizeName(project.getName());

            if (appNormalized.equals(projNormalized) || 
                appNormalized.contains(projNormalized) || 
                projNormalized.contains(appNormalized)) {
                
                System.out.println("✅ Match trouvé → Application: '" + appName 
                                 + "'  ↔  Projet: '" + project.getName() 
                                 + "' (normalized: " + appNormalized + " ~ " + projNormalized + ")");
                return true;
            }
        }
        return false;
    }
    
    private String normalizeName(String name) {
        if (name == null) return "";

        return name.toLowerCase()
                .replace("projet", "")
                .replace("project", "")
                .replace("app", "")
                .replace("-", "")
                .replace("_", "")
                .replaceAll("[^a-z0-9]", "")
                .trim();
    }
    
    
    //cette fonction permet de retourner les stats globaux de tous les projets
    @GetMapping("/stats/global")
    public Map<String, Object> getGlobalArgoCDStats() {
        List<ArgoCDStatsDTO> allStats = argocdService.getAllApplicationStats();
        
        Map<String, Long> syncCount = allStats.stream()
            .collect(Collectors.groupingBy(ArgoCDStatsDTO::getSyncStatus, Collectors.counting()));
        
        Map<String, Long> healthCount = allStats.stream()
            .collect(Collectors.groupingBy(ArgoCDStatsDTO::getHealthStatus, Collectors.counting()));
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalApplications", allStats.size());
        result.put("syncStatus", syncCount);
        result.put("healthStatus", healthCount);
        result.put("applications", allStats); 
        
        return result;
    }
    
    
    
 // Dans ArgoCDController.java
    @GetMapping("/db-results")
    public List<ArgoCDResult> getArgoCDResultsFromDB() {
        List<ArgoCDResult> results = argocdService.getAllArgoCDResultsFromDB();
        System.out.println("📋 Récupération DB results: " + results.size() + " résultats");
        return results;
    }

    @GetMapping("/db-results/stats")
    public Map<String, Object> getArgoCDStatsFromDB() {
        List<ArgoCDResult> results = argocdService.getAllArgoCDResultsFromDB();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", results.size());
        
        if (!results.isEmpty()) {
            stats.put("bySyncStatus", results.stream()
                    .collect(Collectors.groupingBy(ArgoCDResult::getSyncStatus, Collectors.counting())));
            stats.put("byHealthStatus", results.stream()
                    .collect(Collectors.groupingBy(ArgoCDResult::getHealthStatus, Collectors.counting())));
            stats.put("applications", results.stream()
                    .map(r -> Map.of(
                        "name", r.getApplicationName(),
                        "sync", r.getSyncStatus() != null ? r.getSyncStatus() : "N/A",
                        "health", r.getHealthStatus() != null ? r.getHealthStatus() : "N/A",
                        "projectId", r.getProject() != null ? r.getProject().getId() : null,
                        "sourceProject", r.getSourceProjectName() != null ? r.getSourceProjectName() : "N/A"
                    ))
                    .collect(Collectors.toList()));
        }
        
        return stats;
    }
}