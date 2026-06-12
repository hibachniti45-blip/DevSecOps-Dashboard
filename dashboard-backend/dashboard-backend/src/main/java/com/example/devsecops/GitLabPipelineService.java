package com.example.devsecops;

import com.example.devsecops.Pipeline;
import com.example.devsecops.PipelineRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GitLabPipelineService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final PipelineRepository pipelineRepository;

    
    
    public GitLabPipelineService(PipelineRepository pipelineRepository) {
        this.pipelineRepository = pipelineRepository;
    }
    
    
    @Value("${gitlab.token}")
    private String token;

    // ================= GET ALL =================
    public List<Map<String, Object>> getAllPipelines() {

        List<Map<String, Object>> allPipelines = new ArrayList<>();

        String projectsUrl =
                "https://gitlab.com/api/v4/projects?membership=true&per_page=100";

        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<List> response = restTemplate.exchange(
                projectsUrl,
                HttpMethod.GET,
                entity,
                List.class
        );

        List<Map<String, Object>> projects = response.getBody();

        for (Map<String, Object> project : projects) {

            Long projectId = ((Number) project.get("id")).longValue();

            String pipelinesUrl =
                    "https://gitlab.com/api/v4/projects/" + projectId + "/pipelines";

            ResponseEntity<List> pipelineResponse = restTemplate.exchange(
                    pipelinesUrl,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            List<Map<String, Object>> pipelines = pipelineResponse.getBody();

            if (pipelines != null) {
                for (Map<String, Object> p : pipelines) {

                    // ✅ AJOUT IMPORTANT
                    p.put("project_id", projectId);
                    p.put("project_path", project.get("path_with_namespace"));

                    allPipelines.add(p);
                }
            }
            
            
            
            //sauvegarder les pipelines dans base
            if (pipelines != null) {
                for (Map<String, Object> p : pipelines) {

                    Long id = ((Number) p.get("id")).longValue();
                    String ref = (String) p.get("ref");
                    String status = (String) p.get("status");
                    String createdAtStr = (String) p.get("created_at");

                    LocalDateTime createdAt = LocalDateTime.parse(createdAtStr.replace("Z", ""));

                    Pipeline pipeline = new Pipeline(
                            id,
                            ref,
                            status,
                            createdAt,
                            projectId
                    );

                    //  ENREGISTREMENT EN BASE
                    pipelineRepository.save(pipeline);

                    // pour affichage frontend
                    p.put("project_id", projectId);
                    p.put("project_path", project.get("path_with_namespace"));

                    allPipelines.add(p);
                }
            }

        }

        return allPipelines;
    }


    // ================= RETRY =================
    public String retryPipeline(Long projectId, Long pipelineId) {

        String url = "https://gitlab.com/api/v4/projects/"
                + projectId + "/pipelines/" + pipelineId + "/retry";

        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
        );

        return response.getBody();
    }

    // ================= DELETE =================
    public String deletePipeline(Long projectId, Long pipelineId) {

        String url = "https://gitlab.com/api/v4/projects/"
                + projectId + "/pipelines/" + pipelineId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                entity,
                String.class
        );

        return response.getBody();
    }

    // ================= STATS =================
    public Map<String, Long> getPipelineStats(Long projectId) {

        List<Object[]> results = pipelineRepository.countByStatus(projectId);

        Map<String, Long> stats = new HashMap<>();

        for (Object[] row : results) {
            String status = (String) row[0];
            Long count = (Long) row[1];
            stats.put(status, count);
        }

        return stats;
    }

}
