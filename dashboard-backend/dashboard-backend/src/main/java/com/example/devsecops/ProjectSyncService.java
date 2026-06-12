package com.example.devsecops;

import java.util.List;
import java.util.Map;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectSyncService {

    private final ProjectRepository projectRepository;
    private final GitLabService gitLabService;
    private final SonarService sonarService;

    public ProjectSyncService(ProjectRepository projectRepository,
                              GitLabService gitLabService,
                              SonarService sonarService) {

        this.projectRepository = projectRepository;
        this.gitLabService = gitLabService;
        this.sonarService = sonarService;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void syncGitLabProjects() {

        System.out.println("🔄 Synchronisation GitLab → DB");

        List<Map<String, Object>> gitlabProjects =
                gitLabService.getUserProjects();

        for (Map<String, Object> gl : gitlabProjects) {

            try {

                Long gitlabId =
                        Long.valueOf(gl.get("id").toString());

                String name =
                        gl.get("name").toString();

                // IGNORER projets supprimés
                if (name.contains("deletion_scheduled")) {

                    System.out.println(
                            "⛔ Projet ignoré : " + name);

                    continue;
                }

                Project project = projectRepository
                        .findByGitlabProjectId(gitlabId)
                        .orElse(new Project());

                project.setGitlabProjectId(gitlabId);

                project.setName(name);

                project.setDescription(
                        gl.get("description") != null
                                ? gl.get("description").toString()
                                : ""
                );

                project.setVisibility(
                        gl.get("visibility") != null
                                ? gl.get("visibility").toString()
                                : "private"
                );

                // ==========================
                // GENERATION SONAR KEYS
                // ==========================

                String cleanedOriginal = name
                        .replaceAll("[^a-zA-Z0-9._-]", "_")
                        .replaceAll("[-._]+", "_")
                        .replaceAll("^_+|_+$", "");

                String cleanedLower = name.toLowerCase()
                        .replaceAll("[^a-z0-9._-]", "_")
                        .replaceAll("[-._]+", "_")
                        .replaceAll("^_+|_+$", "");

                // =======================
                // FRONTEND CANDIDATES
                // =======================

                List<String> frontendCandidates = List.of(

                        "ranimmanai88-al_" + cleanedOriginal + "-frontend",

                        "ranimmanai88-al_" + cleanedLower + "-frontend",

                        cleanedOriginal + "-frontend",

                        cleanedLower + "-frontend"
                );

                // =======================
                // BACKEND CANDIDATES
                // =======================

                List<String> backendCandidates = List.of(

                        "ranimmanai88-al_" + cleanedOriginal + "-backend",

                        "ranimmanai88-al_" + cleanedLower + "-backend",

                        cleanedOriginal + "-backend",

                        cleanedLower + "-backend"
                );

                // =======================
                // CHECK FRONTEND
                // =======================

                for (String key : frontendCandidates) {

                    if (sonarService.projectExists(key)) {

                        project.setSonarKeyFrontend(key);

                        System.out.println(
                                "✅ Frontend trouvé : " + key);

                        break;
                    }
                }

                // =======================
                // CHECK BACKEND
                // =======================

                for (String key : backendCandidates) {

                    if (sonarService.projectExists(key)) {

                        project.setSonarKeyBackend(key);

                        System.out.println(
                                "✅ Backend trouvé : " + key);

                        break;
                    }
                }

                projectRepository.save(project);

                System.out.println(
                        "✅ Projet synchronisé : "
                                + project.getName());

            } catch (Exception e) {

                System.out.println(
                        "❌ Erreur sync projet : "
                                + e.getMessage());
            }
        }

        System.out.println("✅ Synchronisation terminée");
    }
}