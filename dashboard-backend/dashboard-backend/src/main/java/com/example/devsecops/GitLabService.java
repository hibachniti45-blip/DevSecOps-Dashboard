package com.example.devsecops;

import jakarta.annotation.PostConstruct;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Map;


@Service
public class GitLabService {

    @Value("${gitlab.token}")
    private String gitlabToken;

    private WebClient webClient;

    @PostConstruct
    public void init() {
        webClient = WebClient.builder()
                .baseUrl("https://gitlab.com/api/v4")
                .defaultHeader("PRIVATE-TOKEN", gitlabToken)
                .build();
    }
    
    
    @Value("${gitlab.userId}")
    private String gitlabUserId;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<Map<String, Object>> getUserProjects() {

        List<Map<String, Object>> allProjects = new java.util.ArrayList<>();

        int page = 1;
        int perPage = 100;
        boolean morePages = true;

        while (morePages) {

            String url = "https://gitlab.com/api/v4/projects"
                    + "?membership=true"
                    + "&page=" + page
                    + "&per_page=" + perPage;

            HttpHeaders headers = new HttpHeaders();
            headers.set("PRIVATE-TOKEN", gitlabToken);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<List> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            List<Map<String, Object>> projects = response.getBody();

            if (projects != null && !projects.isEmpty()) {
                allProjects.addAll(projects);
                page++;
            } else {
                morePages = false;
            }
        }

        return allProjects;
    }


    

    public Long createProject(String name, String description, String visibility) {
        try {
            Map<String, Object> body = new java.util.HashMap<>();
            body.put("name", name);
            body.put("description", description);
            body.put("visibility", visibility);

            GitLabProjectResponse response = webClient.post()
                    .uri("/projects")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(GitLabProjectResponse.class)
                    .block();

            return response != null ? response.getId() : null;

        } catch (Exception e) {
            System.out.println("❌ GitLab error: " + e.getMessage());

            return null;
        }
    }



    public void updateProject(Long gitlabId, String name, String description) {
        String body = "{ \"name\": \"" + name + "\", " +
                "\"description\": \"" + description + "\" }";

        webClient.put()
                .uri("/projects/" + gitlabId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void deleteProject(Long gitlabId) {
        webClient.delete()
                .uri("/projects/" + gitlabId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    private static class GitLabProjectResponse {
        private Long id;
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    
}
