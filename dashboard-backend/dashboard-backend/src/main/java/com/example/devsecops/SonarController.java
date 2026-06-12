package com.example.devsecops;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/sonar")
public class SonarController {

    private final SonarService sonarService;

    public SonarController(SonarService sonarService) {
        this.sonarService = sonarService;
    }

    
    @GetMapping("/stats")
    public List<SonarStatsDTO> getAllStats() {
        return sonarService.getAllSonarCloudProjects();
    }
    
    
    @GetMapping("/stats/project/{projectName}")
    public List<SonarStatsDTO> getStatsForProject(@PathVariable String projectName) {
        return sonarService.getStatsForGitLabProject(projectName);
    }    
    
    

    @GetMapping("/stats/{projectKey}")
    public SonarStatsDTO getStats(@PathVariable String projectKey) {
        return sonarService.getStats(projectKey);
    }


    @GetMapping("/stats/all")
    public List<SonarStatsDTO> getAllSonarProjects() {
        return sonarService.getAllSonarCloudProjects();
    }

    @GetMapping("/test-quality-gate")
    public String testQualityGate(@RequestParam String projectKey) {
        return sonarService.getQualityGate(projectKey);
    }

    
    
    @GetMapping("/stats/developer")
    public List<SonarStatsDTO> getStatsForDeveloper(Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();

        String username = jwt.getClaim("preferred_username");
        if (username == null) {
            username = jwt.getSubject();
        }

        System.out.println("🔍 Sonar user: " + username);

        return sonarService.getStatsForDeveloper(username);
    }
    
    

    @GetMapping("/issues/{projectKey}")
    public ResponseEntity<List<SonarIssueDTO>> getIssues(@PathVariable String projectKey) {
        try {
            List<SonarIssueDTO> issues = sonarService.getProjectIssues(projectKey);
            return ResponseEntity.ok(issues);
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des issues pour " + projectKey + " : " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    

}
