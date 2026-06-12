package com.example.devsecops;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import com.example.devsecops.ProjectAnalysisDTO;
import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final GitLabService gitLabService;
    private final ProjectSyncService projectSyncService;
    private final SonarService sonarService;
    private final ArgoCDService argocdService;



    public ProjectController(ProjectService projectService, 
                             GitLabService gitLabService,
                             ProjectSyncService projectSyncService,
                             SonarService sonarService, ArgoCDService argocdService) {
        this.projectService = projectService;
        this.gitLabService = gitLabService;
        this.projectSyncService = projectSyncService;
    
        this.sonarService = sonarService;
        this.argocdService = argocdService;
    }

    @PostMapping
    public Project createProject(@RequestBody ProjectCreateDTO dto) {
        Project project = new Project();
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        project.setVisibility(dto.getVisibility());
        project.setPriority(dto.getPriority());
        project.setStatus(dto.getStatus());
        project.setDevelopers(dto.getDevelopers());
        project.setManagers(dto.getManagers());

        return projectService.addProject(project);
    }

    @PutMapping("/{id}")
    public Project updateProjectList(@PathVariable Long id, @RequestBody Project projectDetails) {
        return projectService.updateProject(id, projectDetails);
    }

    @DeleteMapping("/{id}")
    public void deleteProject(@PathVariable Long id) {
        projectService.deleteProjectByGitlabId(id);
    }

    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }

    @DeleteMapping("/gitlab/{gitlabId}")
    public void deleteGitlabAndDbProject(@PathVariable Long gitlabId) {
        projectService.deleteProjectByGitlabId(gitlabId);
    }

    @PutMapping("/gitlab/{gitlabId}")
    public void updateGitlabProject(@PathVariable Long gitlabId, @RequestBody Project project) {
        gitLabService.updateProject(gitlabId, project.getName(), project.getDescription());
    }

    @GetMapping("/gitlab")
    public List<Map<String, Object>> getGitLabProjects() {
        List<Map<String, Object>> gitlabProjects = gitLabService.getUserProjects();

        return gitlabProjects.stream().map(gitlabProject -> {
            Map<String, Object> transformed = new HashMap<>();
            transformed.put("id", gitlabProject.get("id"));
            transformed.put("nom", gitlabProject.get("name"));
            transformed.put("description", gitlabProject.get("description"));
            transformed.put("visibilite", gitlabProject.get("visibility"));

            transformed.put("web_url", gitlabProject.get("web_url"));

            
            Object lastActivity = gitlabProject.get("last_activity_at");
            transformed.put("date", lastActivity != null ? lastActivity.toString() : "N/A");

            return transformed;
        }).collect(Collectors.toList());
    }

    @PostMapping("/assign-role")
    public Project assignRole(@RequestBody Project project) {
        return projectService.saveProjectRoles(project);
    }

    @GetMapping("/merged")
    public List<Map<String, Object>> getMergedProjects() {
        List<Project> dbProjects = projectService.getAllProjects();
        List<Map<String, Object>> gitlabProjects = gitLabService.getUserProjects();

        return gitlabProjects.stream().map(gl -> {
            Map<String, Object> result = new HashMap<>();
            Long gitlabId = Long.valueOf(gl.get("id").toString());

            Project dbProject = dbProjects.stream()
                    .filter(p -> gitlabId.equals(p.getGitlabProjectId()))
                    .findFirst()
                    .orElse(null);

            result.put("id", gitlabId);
            result.put("name", gl.get("name"));
            result.put("description", gl.get("description"));

            if (dbProject != null) {
                result.put("developers", dbProject.getDevelopers());
                result.put("managers", dbProject.getManagers());
                result.put("priority", dbProject.getPriority());
                result.put("status", dbProject.getStatus());
                result.put("tools", dbProject.getTools() != null ? dbProject.getTools() : "");
            } else {
                result.put("developers", "");
                result.put("managers", "");
                result.put("priority", "Medium");
                result.put("status", "Open");
                result.put("tools", "");
            }

            return result;
        }).collect(Collectors.toList());
    }

    @DeleteMapping("/remove-role/{gitlabId}")
    public Project removeRole(@PathVariable Long gitlabId) {
        return projectService.removeProjectRoles(gitlabId);
    }

    @PutMapping("/update/{gitlabId}")
    public Project updateProject(@PathVariable Long gitlabId, @RequestBody Project projectData) {
        return projectService.updateProjectList(gitlabId, projectData);
    }

    @GetMapping("/my-projects")
    public List<Project> getMyProjects(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        
        String username = jwt.getClaim("preferred_username");
        if (username == null) {
            username = jwt.getSubject();
        }
        
        final String finalUsername = username;
        
        System.out.println("🔍 Recherche projets pour développeur: " + finalUsername);
        
        List<Project> allProjects = projectService.getAllProjects();

        return allProjects.stream()
                .filter(p -> {
                    if (p.getDevelopers() == null || p.getDevelopers().isEmpty()) return false;
                    return Arrays.stream(p.getDevelopers().split(","))
                            .map(String::trim)
                            .anyMatch(devUsername -> devUsername.equals(finalUsername));
                })
                .toList();
    }

    @GetMapping("/my-manager-projects")
    public List<Project> getMyManagerProjects(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        
        String username = jwt.getClaim("preferred_username");
        if (username == null) {
            username = jwt.getSubject();
        }
        
        final String finalUsername = username;
        
        System.out.println("🔍 Recherche projets pour manager: " + finalUsername);
        
        List<Project> allProjects = projectService.getAllProjects();

        return allProjects.stream()
                .filter(p -> {
                    if (p.getManagers() == null || p.getManagers().isEmpty()) return false;
                    return Arrays.stream(p.getManagers().split(","))
                            .map(String::trim)
                            .anyMatch(managerUsername -> managerUsername.equals(finalUsername));
                })
                .toList();
    }
    
    @GetMapping("/my-manager-projects/sonar")
    public List<Map<String, Object>> getMyManagerProjectsWithSonar(Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();

        String username = jwt.getClaim("preferred_username");
        if (username == null) username = jwt.getSubject();

        final String finalUsername = username;

        System.out.println("🔍 Recherche projets pour manager avec Sonar: " + finalUsername);

        List<Project> managerProjects = projectService.getAllProjects()
                .stream()
                .filter(p -> p.getManagers() != null &&
                        Arrays.stream(p.getManagers().split(","))
                                .map(String::trim)
                                .anyMatch(manager -> manager.equals(finalUsername)))
                .toList();

        System.out.println("📋 Projets trouvés pour le manager: " + managerProjects.size());

        List<Map<String, Object>> result = new ArrayList<>();

        for (Project p : managerProjects) {
            try {
                List<SonarStatsDTO> statsList = sonarService.getStatsForGitLabProject(p.getName());

                Map<String, Object> projectMap = new HashMap<>();
                projectMap.put("id", p.getId());
                projectMap.put("gitlabProjectId", p.getGitlabProjectId());
                projectMap.put("name", p.getName());
                projectMap.put("description", p.getDescription());
                projectMap.put("priority", p.getPriority());
                projectMap.put("status", p.getStatus());
                projectMap.put("developers", p.getDevelopers());
                projectMap.put("managers", p.getManagers());
                projectMap.put("tools", p.getTools() != null ? p.getTools() : "");
                
                // 🔥 IMPORTANT → liste des subProjects
                projectMap.put("subProjects", statsList);

                result.add(projectMap);
                
                System.out.println("✅ Projet ajouté: " + p.getName() + " avec " + statsList.size() + " sous-projets Sonar");

            } catch (Exception e) {
                System.out.println("⚠️ Sonar non trouvé pour " + p.getName() + ": " + e.getMessage());
            }
        }

        return result;
    }
    
    
    
    @GetMapping("/my-projects/sonar")
    public List<Map<String, Object>> getMyProjectsWithSonar(Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();

        String username = jwt.getClaim("preferred_username");
        if (username == null) username = jwt.getSubject();

        final String finalUsername = username;

        List<Project> userProjects = projectService.getAllProjects()
                .stream()
                .filter(p -> p.getDevelopers() != null &&
                        Arrays.stream(p.getDevelopers().split(","))
                                .map(String::trim)
                                .anyMatch(dev -> dev.equals(finalUsername)))
                .toList();

        List<Map<String, Object>> result = new ArrayList<>();

        for (Project p : userProjects) {

            try {
                List<SonarStatsDTO> statsList =
                        sonarService.getStatsForGitLabProject(p.getName());

                Map<String, Object> projectMap = new HashMap<>();

                projectMap.put("gitlabProjectId", p.getGitlabProjectId());
                projectMap.put("name", p.getName());
                projectMap.put("description", p.getDescription());
                projectMap.put("priority", p.getPriority());

                // 🔥 IMPORTANT → liste des subProjects
                projectMap.put("subProjects", statsList);

                result.add(projectMap);

            } catch (Exception e) {
                System.out.println("⚠️ Sonar non trouvé pour " + p.getName());
            }
        }

        return result;
    }


    
    @GetMapping("/analyzed")
    public List<ProjectAnalysisDTO> getAnalyzedProjects() {
        List<Project> allProjects = projectService.getAllProjects();
        List<ArgoCDResult> allArgoResults = argocdService.getAllArgoCDResultsFromDB();
        
        return allProjects.stream()
                .map(p -> {
                    // ✅ Vérification SonarCloud
                    boolean sonar = p.getSonarKeyFrontend() != null || p.getSonarKeyBackend() != null;
                    
                    // ✅ Vérification ArgoCD avec matching intelligent
                    boolean argo = allArgoResults.stream()
                            .anyMatch(result -> {
                                if (result.getApplicationName() == null) return false;
                                return matchesProjectWithArgoApp(p, result.getApplicationName());
                            });
                    
                    System.out.println("🔍 Projet: " + p.getName() + 
                                     " | Sonar: " + sonar + 
                                     " | Argo: " + argo);
                    
                    return new ProjectAnalysisDTO(p, sonar, argo);
                })
                .toList();
    }

    // Nouvelle méthode pour le matching intelligent
    private boolean matchesProjectWithArgoApp(Project project, String argoAppName) {
        String projectName = project.getName().toLowerCase();
        String argoName = argoAppName.toLowerCase();
        
        // 1. Correspondance exacte
        if (argoName.equals(projectName)) return true;
        
        // 2. Projet-ANME → anme-app, anme, projet-anme
        if (projectName.contains("projet-")) {
            String projectCore = projectName.replace("projet-", "");
            if (argoName.contains(projectCore) || projectCore.contains(argoName)) {
                System.out.println("✅ Match: " + projectName + " ↔ " + argoName);
                return true;
            }
        }
        
        // 3. Vote_App → vote-app, voteapp, vote_app
        String normalizedProject = projectName
                .replace("_", "")
                .replace("-", "");
        String normalizedArgo = argoName
                .replace("_", "")
                .replace("-", "");
        if (normalizedProject.equals(normalizedArgo)) return true;
        
        // 4. Contient le nom du projet (ou l'inverse)
        if (argoName.contains(projectName) || projectName.contains(argoName)) return true;
        
        // 5. Règle spécifique pour ANME
        if (projectName.contains("anme") && argoName.contains("anme")) return true;
        if (projectName.contains("vote") && argoName.contains("vote")) return true;
        
        return false;
    }
    
    
 // Dans ProjectController.java
    @GetMapping("/analyzed/debug")
    public Map<String, Object> debugAnalyzedProjects() {
        List<Project> allProjects = projectService.getAllProjects();
        List<ArgoCDResult> allArgoResults = argocdService.getAllArgoCDResultsFromDB();
        
        Map<String, Object> debug = new HashMap<>();
        List<Map<String, Object>> details = new ArrayList<>();
        
        debug.put("totalProjects", allProjects.size());
        debug.put("totalArgoAppsInDB", allArgoResults.size());
        debug.put("argoAppsList", allArgoResults.stream()
                .map(r -> Map.of(
                    "name", r.getApplicationName(),
                    "syncStatus", r.getSyncStatus(),
                    "healthStatus", r.getHealthStatus(),
                    "updatedAt", r.getUpdatedAt()
                ))
                .toList());
        
        for (Project p : allProjects) {
            boolean sonar = p.getSonarKeyFrontend() != null || p.getSonarKeyBackend() != null;
            
            boolean argo = allArgoResults.stream()
                    .anyMatch(result -> {
                        if (result.getApplicationName() == null) return false;
                        String appName = result.getApplicationName().toLowerCase();
                        String projectName = p.getName().toLowerCase();
                        return appName.equals(projectName) ||
                               appName.equals(projectName.replace(" ", "-")) ||
                               appName.contains(projectName) ||
                               projectName.contains(appName);
                    });
            
            Map<String, Object> projectDetail = new HashMap<>();
            projectDetail.put("name", p.getName());
            projectDetail.put("sonar", sonar);
            projectDetail.put("sonarKeyFrontend", p.getSonarKeyFrontend());
            projectDetail.put("sonarKeyBackend", p.getSonarKeyBackend());
            projectDetail.put("argo", argo);
            projectDetail.put("analyzed", sonar || argo);
            
            details.add(projectDetail);
        }
        
        debug.put("projects", details);
        
        return debug;
    }
    
    
    @GetMapping("/test-sonar-format")
    public String testSonarFormat(@RequestParam String projectName) {
        String generatedKey = "ranimmanai88-al_" + projectName
                .toLowerCase()
                .replaceAll("[^a-z0-9]", "_")
                .replaceAll("_+", "_");
        
        try {
            SonarStatsDTO stats = sonarService.getStats(generatedKey);
            return "✅ Clé valide: " + generatedKey + "\n" +
                   "Bugs: " + stats.getBugs() + "\n" +
                   "Vulnerabilités: " + stats.getVulnerabilities() + "\n" +
                   "Code Smells: " + stats.getCodeSmells() + "\n" +
                   "Coverage: " + stats.getCoverage() + "%\n" +
                   "Quality Gate: " + stats.getQualityGate();
        } catch (Exception e) {
            return "❌ Clé invalide: " + generatedKey + "\nErreur: " + e.getMessage();
        }
    }
    
    @PutMapping("/manager/reassign-developer/{gitlabId}")
    public Project reassignDeveloper(
            @PathVariable Long gitlabId,
            @RequestBody ProjectReassignDTO dto) {

        if (dto.getDevelopers() == null || dto.getDevelopers().trim().isEmpty()) {
            throw new RuntimeException("Le nom du développeur est obligatoire");
        }

        return projectService.reassignDeveloper(gitlabId, dto.getDevelopers().trim());
    }
    
    
    
    @PutMapping("/update-tools/{gitlabId}")
    public Project updateTools(
            @PathVariable Long gitlabId,
            @RequestBody Map<String, Object> payload) {

        System.out.println("🔧 UPDATE TOOLS gitlabId = " + gitlabId);
        System.out.println("PAYLOAD = " + payload);

        Object toolsObj = payload.get("tools");

        if (toolsObj == null) {
            throw new RuntimeException("Tools est null");
        }

        List<String> tools = ((List<?>) toolsObj)
                .stream()
                .map(Object::toString)
                .toList();

        return projectService.updateTools(gitlabId, tools);
    }
    
    
 // Dans ProjectController.java - ajoutez un endpoint pour vérifier
    @GetMapping("/check-sonar-keys/{projectId}")
    public Map<String, Object> checkSonarKeys(@PathVariable Long projectId) {
        Project project = projectService.getProjectById(projectId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("projectName", project.getName());
        result.put("sonarKeyFrontend", project.getSonarKeyFrontend());
        result.put("sonarKeyBackend", project.getSonarKeyBackend());
        
        return result;
    }





    
    
}