package com.example.devsecops;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/security")
@CrossOrigin(origins = "http://localhost:4200")
public class SecurityController {

    private final ProjectService projectService;
    private final SonarService sonarService;

    public SecurityController(ProjectService projectService,
                              SonarService sonarService) {
        this.projectService = projectService;
        this.sonarService = sonarService;
    }

    @GetMapping("/vulnerabilities")
    public List<SecurityVulnerabilityDTO> getAllVulnerabilities() {

        List<Project> projects = projectService.getAllProjects();
        List<SecurityVulnerabilityDTO> result = new ArrayList<>();

        for (Project p : projects) {

            // FRONTEND
            if (p.getSonarKeyFrontend() != null &&
                !p.getSonarKeyFrontend().isBlank()) {

                List<SonarIssueDTO> frontendIssues =
                        sonarService.getProjectVulnerabilities(
                                p.getSonarKeyFrontend());

                for (SonarIssueDTO issue : frontendIssues) {

                    SecurityVulnerabilityDTO dto =
                            buildDTO(p, issue, "FRONTEND");

                    result.add(dto);
                }
            }

            // BACKEND
            if (p.getSonarKeyBackend() != null &&
                !p.getSonarKeyBackend().isBlank()) {

                List<SonarIssueDTO> backendIssues =
                        sonarService.getProjectVulnerabilities(
                                p.getSonarKeyBackend());

                for (SonarIssueDTO issue : backendIssues) {

                    SecurityVulnerabilityDTO dto =
                            buildDTO(p, issue, "BACKEND");

                    result.add(dto);
                }
            }
        }

        return result;
    }

    private SecurityVulnerabilityDTO buildDTO(Project p,
                                              SonarIssueDTO issue,
                                              String module) {

        SecurityVulnerabilityDTO dto =
                new SecurityVulnerabilityDTO();

        dto.setProjectId(p.getId());
        dto.setProjectName(p.getName());
        dto.setProjectDescription(p.getDescription());

        dto.setTool("SONARCLOUD");

        dto.setIssueKey(issue.getKey());
        dto.setMessage(issue.getMessage());
        dto.setSeverity(issue.getSeverity());
        dto.setStatus(issue.getStatus());

        dto.setFile(issue.getComponent());
        dto.setLine(issue.getLine());
        dto.setDetectedAt(issue.getCreationDate());

        return dto;
    }
}