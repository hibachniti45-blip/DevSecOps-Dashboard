package com.example.devsecops;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.Base64;
import java.util.stream.Collectors;

@Service
public class SonarService {

    private final WebClient webClient;
    private final ObjectMapper mapper = new ObjectMapper();

    private final ProjectRepository projectRepository;
    private final SonarRepository sonarRepository;
    private final NotificationService notificationService;
    private final AlertRuleService alertRuleService;

    private final String token = "eb4dc60878f14a5bf98bcfa666f0c5c89961efb9";

    public SonarService(WebClient.Builder builder,
                        ProjectRepository projectRepository,
                        SonarRepository sonarRepository,
                        NotificationService notificationService,
                        AlertRuleService alertRuleService) {

        this.webClient = builder
                .baseUrl("https://sonarcloud.io/api")
                .build();

        this.projectRepository = projectRepository;
        this.sonarRepository = sonarRepository;
        this.notificationService = notificationService;
        this.alertRuleService = alertRuleService ;
    }
    
    
    public List<SonarStatsDTO> getStatsForGitLabProject(String gitlabProjectName) {

        List<SonarStatsDTO> results = new ArrayList<>();

        try {

            Project project = projectRepository
                    .findByName(gitlabProjectName)
                    .orElse(null);

            if (project == null) {
                return results;
            }

            // ==========================
            // FRONTEND
            // ==========================

            if (project.getSonarKeyFrontend() != null
                    && !project.getSonarKeyFrontend().isEmpty()) {

                SonarStatsDTO front =
                        getStats(project.getSonarKeyFrontend());

                front.setProjectName(
                        project.getName() + " - Frontend");

                front.setProjectKey(
                        project.getSonarKeyFrontend());

                front.setSubProjectType("Frontend");

                results.add(front);
            }

            // ==========================
            // BACKEND
            // ==========================

            if (project.getSonarKeyBackend() != null
                    && !project.getSonarKeyBackend().isEmpty()) {

                SonarStatsDTO back =
                        getStats(project.getSonarKeyBackend());

                back.setProjectName(
                        project.getName() + " - Backend");

                back.setProjectKey(
                        project.getSonarKeyBackend());

                back.setSubProjectType("Backend");

                results.add(back);
            }

        } catch (Exception e) {

            System.out.println(
                    "❌ Sonar Error : "
                            + e.getMessage());
        }

        return results;
    }    

    public Map<String, Integer> getSeverityCounts(String projectKey) {

        String auth = Base64.getEncoder()
                .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));

        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/issues/search")
                        .queryParam("componentKeys", projectKey)
                        .queryParam("facets", "severities")
                        .queryParam("ps", 1)
                        .build())
                .header("Authorization", "Basic " + auth)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        Map<String, Integer> result = new HashMap<>();

        try {
            JsonNode root = mapper.readTree(response);
            JsonNode facets = root.path("facets");

            for (JsonNode facet : facets) {
                if ("severities".equals(facet.path("property").asText())) {

                    for (JsonNode value : facet.path("values")) {
                        String severity = value.path("val").asText();
                        int count = value.path("count").asInt();

                        result.put(severity, count);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(" Sonar severity error: " + e.getMessage());
        }

        return result;
    }




    
    
    

    public JsonNode getProjectMetrics(String projectKey) {

        String auth = Base64.getEncoder()
                .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));

        String response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/measures/component")
                        .queryParam("component", projectKey)
                        .queryParam("metricKeys",
                                "bugs,vulnerabilities,code_smells,coverage,duplicated_lines_density")
                        .build())
                .header("Authorization", "Basic " + auth)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            return mapper.readTree(response);
        } catch (Exception e) {
            throw new RuntimeException("Erreur parsing SonarCloud", e);
        }
    }



 public OffsetDateTime getLastAnalysisDate(String projectKey) {
     String auth = Base64.getEncoder()
             .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));

     String response = webClient.get()
             .uri(uriBuilder -> uriBuilder
                     .path("/project_analyses/search")
                     .queryParam("project", projectKey)
                     .queryParam("ps", 100)
                     .build())
             .header("Authorization", "Basic " + auth)
             .retrieve()
             .bodyToMono(String.class)
             .block();

     try {
         JsonNode root = mapper.readTree(response);
         JsonNode analyses = root.path("analyses");

         OffsetDateTime lastDate = null;

         for (JsonNode a : analyses) {
             String dateStr = a.path("date").asText(null);
             if (dateStr != null && !dateStr.isEmpty()) {
                 try {
                     // Correction du format SonarCloud (+0000 → +00:00)
                     if (dateStr.endsWith("+0000")) {
                         dateStr = dateStr.substring(0, dateStr.length() - 5) + "+00:00";
                     }

                     OffsetDateTime current = OffsetDateTime.parse(dateStr);

                     if (lastDate == null || current.isAfter(lastDate)) {
                         lastDate = current;
                     }
                 } catch (Exception e) {
                     System.out.println(" Date non parsable: " + dateStr);
                 }
             }
         }

         System.out.println(" LAST ANALYSIS FOUND = " + lastDate);
         return lastDate;

     } catch (Exception e) {
         System.out.println(" ERROR parsing analysis date: " + e.getMessage());
     }
     return null;
 }


 public SonarStatsDTO getStats(String projectKey) {
	    JsonNode node = getProjectMetrics(projectKey);
	    JsonNode measures = node.path("component").path("measures");

	    SonarStatsDTO dto = new SonarStatsDTO();
	    dto.setProjectKey(projectKey);
	    dto.setBugs(getInt(measures, "bugs"));
	    dto.setVulnerabilities(getInt(measures, "vulnerabilities"));
	    dto.setCodeSmells(getInt(measures, "code_smells"));
	    dto.setCoverage(getDouble(measures, "coverage"));
	    dto.setAnalysisDate(getLastAnalysisDate(projectKey));
	    
	    List<SonarIssueDTO> issues = getProjectIssues(projectKey);
	    dto.setIssues(issues);
	    
	    String qualityGate = getQualityGate(projectKey);
	    dto.setQualityGate(qualityGate);
	    dto.setSeverityCounts(getSeverityCounts(projectKey));
	    
	    // ✅ AJOUTER CETTE LIGNE - Sauvegarde en base
	    saveSonarResult(projectKey, dto);
	    
	    // Trigger alert engine
	    alertRuleService.checkAndNotifyIssues(projectKey, issues);
	    
	    return dto;
	}


 public List<SonarStatsDTO> getStatsForDeveloper(String username) {

     List<Project> projects = projectRepository.findAll();

     List<Project> userProjects = projects.stream()
             .filter(p -> p.getDevelopers() != null && !p.getDevelopers().isEmpty())
             .filter(p -> Arrays.asList(p.getDevelopers().split(","))
                     .stream()
                     .map(String::trim)
                     .anyMatch(dev -> dev.equals(username)))
             .collect(Collectors.toList());

     List<SonarStatsDTO> allStats = new ArrayList<>();

     for (Project p : userProjects) {
         try {
             List<SonarStatsDTO> projectStats = getStatsForGitLabProject(p.getName());
             
             for (SonarStatsDTO dto : projectStats) {
                 dto.setProjectName(p.getName());   
                 allStats.add(dto);
             }
         } catch (Exception e) {
             System.out.println(" Erreur lors de la récupération des stats pour " + p.getName());
         }
     }

     return allStats;
 }


 public String getQualityGate(String projectKey) {

	    String auth = Base64.getEncoder()
	            .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));

	    String response = webClient.get()
	            .uri(uriBuilder -> uriBuilder
	                    .path("/qualitygates/project_status")
	                    .queryParam("projectKey", projectKey)
	                    .build())
	            .header("Authorization", "Basic " + auth)
	            .retrieve()
	            .bodyToMono(String.class)
	            .block();

	    try {
	        JsonNode root = mapper.readTree(response);
	        JsonNode projectStatus = root.path("projectStatus");

	        String status = projectStatus.path("status").asText();

	        System.out.println(" Quality Gate " + projectKey + " = " + status);

	        return status;

	    } catch (Exception e) {
	        System.out.println(" Error parsing Quality Gate: " + e.getMessage());
	        return "UNKNOWN";
	    }
	}


    private int getInt(JsonNode measures, String metric) {
        for (JsonNode m : measures) {
            if (metric.equals(m.path("metric").asText())) {
                return Integer.parseInt(m.path("value").asText("0"));
            }
        }
        return 0;
    }

    private double getDouble(JsonNode measures, String metric) {
        for (JsonNode m : measures) {
            if (metric.equals(m.path("metric").asText())) {
                return Double.parseDouble(m.path("value").asText("0"));
            }
        }
        return 0.0;
    }


    /**
     * Récupère TOUS les projets analysés sur SonarCloud (pour l'organisation liée au token)
     */
    public List<SonarStatsDTO> getAllSonarCloudProjects() {
        List<SonarStatsDTO> results = new ArrayList<>();
        
        String auth = Base64.getEncoder()
                .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));

        try {
            // Pagination
            final int[] page = {1};  // Use an array as a mutable container
            final int pageSize = 100;
            boolean hasMore = true;

            while (hasMore) {
                String response = webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/projects/search")
                                .queryParam("organization", "ranimmanai88-al")
                                .queryParam("ps", pageSize)
                                .queryParam("p", page[0])  // Access the first element
                                .build())
                        .header("Authorization", "Basic " + auth)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();

                JsonNode root = mapper.readTree(response);
                JsonNode components = root.path("components");

                for (JsonNode comp : components) {
                    String projectKey = comp.path("key").asText();
                    String projectName = comp.path("name").asText();

                    try {
                        SonarStatsDTO dto = getStats(projectKey);
                        dto.setProjectName(projectName);
                        dto.setProjectKey(projectKey);
                        results.add(dto);
                        
                        saveSonarResult(projectKey, dto);


                        System.out.println("✅ Projet SonarCloud chargé et sauvegardé: " + projectName);
                    } catch (Exception e) {
                        System.err.println("⚠️ Impossible de charger les stats pour " + projectKey);
                    }
                }

                JsonNode paging = root.path("paging");
                int total = paging.path("total").asInt(0);
                if (results.size() >= total || components.size() < pageSize) {
                    hasMore = false;
                } else {
                    page[0]++;  // Increment the first element
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la récupération de tous les projets SonarCloud : " + e.getMessage());
            e.printStackTrace();
        }

        return results;
    }
    
    
    
    public List<SonarIssueDTO> getProjectVulnerabilities(String projectKey) {

        List<SonarIssueDTO> list = new ArrayList<>();

        try {
            String auth = Base64.getEncoder()
                    .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));

            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/issues/search")
                            .queryParam("componentKeys", projectKey)
                            .queryParam("types", "VULNERABILITY") 
                            .build())
                    .header("Authorization", "Basic " + auth)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = mapper.readTree(response);
            JsonNode issues = root.path("issues");

            for (JsonNode node : issues) {

                SonarIssueDTO issue = new SonarIssueDTO();

                issue.setKey(node.path("key").asText());
                issue.setMessage(node.path("message").asText());
                issue.setSeverity(node.path("severity").asText());
                issue.setStatus(node.path("status").asText());
                issue.setComponent(node.path("component").asText());

                if (node.has("line")) {
                    issue.setLine(node.get("line").asInt());
                }

                if (node.has("creationDate")) {
                    issue.setCreationDate(parseSonarDate(node.get("creationDate").asText()));
                }

                issue.setType(node.path("type").asText());

                list.add(issue);
            }

        } catch (Exception e) {
            System.out.println(" Error Sonar vulnerabilities: " + e.getMessage());
        }

        return list;
    }



 private OffsetDateTime parseSonarDate(String dateStr) {
     if (dateStr == null || dateStr.isEmpty()) return null;
     try {
         if (dateStr.endsWith("+0000")) {
             dateStr = dateStr.substring(0, dateStr.length() - 5) + "+00:00";
         }
         return OffsetDateTime.parse(dateStr);
     } catch (Exception e) {
         return null;
     }
 }
 

  /* Récupère les issues SonarCloud en filtrant comme sur le site web (OPEN + CONFIRMED)
  */
 public List<SonarIssueDTO> getProjectIssues(String projectKey) {
     List<SonarIssueDTO> allIssues = new ArrayList<>();

     try {
         String auth = Base64.getEncoder()
                 .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));

         int page = 1;
         final int pageSize = 500;
         boolean hasMore = true;

         while (hasMore) {
             final int currentPage = page;

             String response = webClient.get()
                     .uri(uriBuilder -> uriBuilder
                             .path("/issues/search")
                             .queryParam("componentKeys", projectKey)
                             .queryParam("ps", pageSize)
                             .queryParam("p", currentPage)
                             // ================== FILTRES IMPORTANT ==================
                             .queryParam("issueStatuses", "OPEN,CONFIRMED")   // ← Comme sur SonarCloud
                             // .queryParam("severities", "MINOR")             // Décommente si tu veux seulement MINOR
                             .build())
                     .header("Authorization", "Basic " + auth)
                     .retrieve()
                     .bodyToMono(String.class)
                     .block();

             JsonNode root = mapper.readTree(response);
             JsonNode issuesNode = root.path("issues");

             for (JsonNode n : issuesNode) {
                 SonarIssueDTO i = new SonarIssueDTO();
                 i.setKey(n.path("key").asText());
                 i.setSeverity(n.path("severity").asText());
                 i.setType(n.path("type").asText());
                 i.setMessage(n.path("message").asText());
                 i.setComponent(n.path("component").asText());

                 if (n.has("line") && !n.get("line").isNull()) {
                     i.setLine(n.get("line").asInt());
                 }

                 allIssues.add(i);
             }

             JsonNode paging = root.path("paging");
             int total = paging.path("total").asInt(0);
             int returned = issuesNode.size();

             System.out.println(String.format("[Sonar Issues] Page %d → %d issues (Total: %d)", 
                     currentPage, returned, total));

             if (returned < pageSize || allIssues.size() >= total) {
                 hasMore = false;
             } else {
                 page++;
             }
         }

         System.out.println("✅ TOTAL ISSUES RÉCUPÉRÉES (OPEN+CONFIRMED) pour " + projectKey 
                          + " : " + allIssues.size());

     } catch (Exception e) {
         System.err.println("❌ ERROR getting issues for " + projectKey + " : " + e.getMessage());
         e.printStackTrace();
     }

     return allIssues;
 }
 
 
 
 
 
 
 public boolean projectExists(String projectKey) {

	    try {

	        String auth = Base64.getEncoder()
	                .encodeToString(
	                        (token + ":")
	                                .getBytes(StandardCharsets.UTF_8)
	                );

	        String response = webClient.get()
	                .uri(uriBuilder -> uriBuilder
	                        .path("/components/show")
	                        .queryParam("component", projectKey)
	                        .build())
	                .header("Authorization", "Basic " + auth)
	                .retrieve()
	                .bodyToMono(String.class)
	                .block();

	        return response != null;

	    } catch (Exception e) {

	        return false;
	    }
	}
 

private void saveSonarResult(String projectKey, SonarStatsDTO stats) {
  try {
      // Chercher le projet correspondant dans la base
      Project project = null;
      
      // Parcourir tous les projets pour trouver celui qui a cette clé Sonar
      List<Project> allProjects = projectRepository.findAll();
      
      for (Project p : allProjects) {
          if (projectKey.equals(p.getSonarKeyFrontend()) || 
              projectKey.equals(p.getSonarKeyBackend())) {
              project = p;
              break;
          }
      }
      
      if (project == null) {
          System.out.println("⚠️ Projet non trouvé pour la clé Sonar: " + projectKey);
          return;
      }
      
      // Vérifier si un résultat existe déjà pour cette analyse
      // (optionnel: éviter les doublons)
      
      // Créer l'entité SonarResult
      SonarResult result = new SonarResult();
      result.setProject(project);
      result.setBugs(stats.getBugs());
      result.setVulnerabilities(stats.getVulnerabilities());
      result.setCodeSmells(stats.getCodeSmells());
      result.setCoverage(stats.getCoverage());
      result.setDuplications(stats.getDuplications());
      result.setQualityGate(stats.getQualityGate());
      result.setAnalysisDate(stats.getAnalysisDate());
      
      // Sauvegarder en base
      sonarRepository.save(result);
      
      System.out.println("✅ Résultat Sonar sauvegardé pour " + projectKey 
                       + " → Projet: " + project.getName()
                       + " | Bugs: " + stats.getBugs()
                       + " | Vuln: " + stats.getVulnerabilities()
                       + " | Qualité: " + stats.getQualityGate());
      
  } catch (Exception e) {
      System.err.println("❌ Erreur lors de la sauvegarde SonarResult: " + e.getMessage());
      e.printStackTrace();
  }
}

}

