package com.example.devsecops;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/gitlab")
@CrossOrigin("*")
public class GitLabPipelineController {

    private final GitLabPipelineService service;

    public GitLabPipelineController(GitLabPipelineService service) {
        this.service = service;
    }

    @GetMapping("/pipelines")
    public List<Map<String, Object>> getAllPipelines() {
        return service.getAllPipelines();
    }

    @PostMapping("/pipelines/{projectId}/retry/{pipelineId}")
    public ResponseEntity<String> retryPipeline(
            @PathVariable Long projectId,
            @PathVariable Long pipelineId) {

        return ResponseEntity.ok(service.retryPipeline(projectId, pipelineId));
    }

    @DeleteMapping("/pipelines/{projectId}/{pipelineId}")
    public ResponseEntity<String> deletePipeline(
            @PathVariable Long projectId,
            @PathVariable Long pipelineId) {

        return ResponseEntity.ok(service.deletePipeline(projectId, pipelineId));
    }

    @GetMapping("/pipelines/stats/{projectId}")
    public Map<String, Long> getStats(@PathVariable Long projectId) {
        return service.getPipelineStats(projectId);
    }
}
