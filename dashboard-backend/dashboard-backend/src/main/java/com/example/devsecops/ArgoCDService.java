package com.example.devsecops;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.*;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;



//cette classe permet de communiquer avec l'api de argocd


@Service
public class ArgoCDService {

	//configuration
    @Value("${argocd.url:https://localhost:8443}")
    private String argocdUrl;

    @Value("${argocd.username:admin}")
    private String argocdUsername;

    @Value("${argocd.password:}")
    private String argocdPassword;

    private RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();
    private String sessionToken;

    private final ArgoCDRepository argoCDRepository;

    
    private final NotificationService notificationService;
    
    public ArgoCDService(ArgoCDRepository argoCDRepository, NotificationService notificationService) {
        this.argoCDRepository = argoCDRepository;
        this.notificationService = notificationService;
    }

    @jakarta.annotation.PostConstruct
    public void init() {
        System.out.println("=== INITIALISATION ARGOCD SERVICE ===");
        System.out.println("ArgoCD URL: " + argocdUrl);
        System.out.println("ArgoCD Username: " + argocdUsername);
        System.out.println("=====================================");

        restTemplate = createRestTemplateWithDisabledSSL();

        // Test connection + sauvegarde les donnees dans base 
        testArgoCDConnection();
    }

    private RestTemplate createRestTemplateWithDisabledSSL() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[] {
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return null; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }
            };

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);

            System.out.println(" SSL verification disabled");
            return new RestTemplate();
        } catch (Exception e) {
            System.err.println(" SSL configuration error: " + e.getMessage());
            return new RestTemplate();
        }
    }

    //tester cnxn de argocd
    private void testArgoCDConnection() {
        try {
            String token = getAuthToken();
            if (token != null) {
                System.out.println("ArgoCD connection successful!");

                List<Map<String, Object>> apps = getAllApplications();
                System.out.println(" Found " + apps.size() + " applications in ArgoCD");

                getAllApplicationStats();   

                System.out.println(" Données ArgoCD sauvegardées dans la table argocd_result");
            } else {
                System.out.println(" ArgoCD connection failed - No token");
            }
        } catch (Exception e) {
            System.err.println(" Test connection error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String getAuthToken() {
        if (sessionToken != null) {
            return sessionToken;
        }
        try {
            String loginUrl = argocdUrl + "/api/v1/session";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> loginRequest = new HashMap<>();
            loginRequest.put("username", argocdUsername);
            loginRequest.put("password", argocdPassword);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(loginRequest, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(loginUrl, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode json = mapper.readTree(response.getBody());
                sessionToken = json.path("token").asText();
                System.out.println("Authentication successful!");
                return sessionToken;
            }
            return null;
        } catch (Exception e) {
            System.err.println(" Authentication error: " + e.getMessage());
            return null;
        }
    }

    
    
    //cette fonction permet de recuperer les projets
    public List<Map<String, Object>> getAllApplications() {
        try {
            String token = getAuthToken();
            if (token == null) {
                return Collections.emptyList();
            }

            String url = argocdUrl + "/api/v1/applications";
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = mapper.readTree(response.getBody());
                JsonNode items = root.path("items");

                List<Map<String, Object>> applications = new ArrayList<>();

                for (JsonNode app : items) {
                    Map<String, Object> appMap = new HashMap<>();

                    JsonNode metadata = app.path("metadata");
                    JsonNode spec = app.path("spec");
                    JsonNode status = app.path("status");

                    appMap.put("name", metadata.path("name").asText());
                    appMap.put("namespace", metadata.path("namespace").asText());
                    appMap.put("project", spec.path("project").asText());
                    appMap.put("syncStatus", status.path("sync").path("status").asText("Unknown"));
                    appMap.put("syncMessage", status.path("sync").path("message").asText(""));
                    appMap.put("revision", status.path("sync").path("revision").asText(""));
                    appMap.put("healthStatus", status.path("health").path("status").asText("Unknown"));
                    appMap.put("healthMessage", status.path("health").path("message").asText(""));
                    appMap.put("lastSyncDate", status.path("operationState").path("finishedAt").asText(""));
                    appMap.put("destination", spec.path("destination").path("server").asText());

                    applications.add(appMap);
                }
                return applications;
            }
        } catch (Exception e) {
            System.err.println(" Error fetching ArgoCD applications: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    
    //transformer les resultats en dto pourles sauvegarder dans base 
    public List<ArgoCDStatsDTO> getAllApplicationStats() {
        List<Map<String, Object>> applications = getAllApplications();
        List<ArgoCDStatsDTO> stats = new ArrayList<>();

        for (Map<String, Object> app : applications) {
            ArgoCDStatsDTO dto = new ArgoCDStatsDTO();
            dto.setApplicationName((String) app.get("name"));
            dto.setProjectName((String) app.get("project"));
            dto.setNamespace((String) app.get("namespace"));
            dto.setSyncStatus((String) app.get("syncStatus"));
            dto.setSyncMessage((String) app.get("syncMessage"));
            dto.setHealthStatus((String) app.get("healthStatus"));
            dto.setHealthMessage((String) app.get("healthMessage"));
            dto.setRevision((String) app.get("revision"));
            dto.setServer((String) app.get("destination"));
            dto.setLastSyncDate((String) app.get("lastSyncDate"));

            // Sauvegarde dans argocd_result
            saveToArgoCDResult(app);
            
            sendArgoNotification(dto);


            stats.add(dto);
        }
        return stats;
    }

    
    //stockage dans base 
    private void saveToArgoCDResult(Map<String, Object> appData) {

        String appName = (String) appData.get("name");

        String newSync = (String) appData.get("syncStatus");
        String newHealth = (String) appData.get("healthStatus");

        ArgoCDResult oldResult = argoCDRepository.findByApplicationName(appName).orElse(null);

        boolean changed = oldResult == null ||
                !Objects.equals(oldResult.getSyncStatus(), newSync) ||
                !Objects.equals(oldResult.getHealthStatus(), newHealth);

        ArgoCDResult result = (oldResult != null) ? oldResult : new ArgoCDResult();

        result.setApplicationName(appName);
        result.setProjectName((String) appData.get("project"));
        result.setSyncStatus(newSync);
        result.setHealthStatus(newHealth);
        result.setRevision((String) appData.get("revision"));
        result.setNamespace((String) appData.get("namespace"));
        result.setServer((String) appData.get("destination"));

        argoCDRepository.save(result);

        System.out.println(" ArgoCD saved → " + appName
                + " | Sync=" + newSync
                + " | Health=" + newHealth);


    }

 
    private void sendArgoNotification(ArgoCDStatsDTO dto) {

    	String message =
    	        "DEPLOYMENT STATUS\n\n" +

    	        "Application : " + dto.getApplicationName() + "\n" +
    	        " Project     : " + dto.getProjectName() + "\n" +

    	        " Sync   : " + formatSync(dto.getSyncStatus()) + "\n" +
    	        " Health : " + formatHealth(dto.getHealthStatus());

    	String type;

    	if ("Degraded".equalsIgnoreCase(dto.getHealthStatus()) ||
    	    "OutOfSync".equalsIgnoreCase(dto.getSyncStatus())) {

    	    type = "error";

    	} else if ("Progressing".equalsIgnoreCase(dto.getHealthStatus())) {

    	    type = "warning";

    	} else {

    	    type = "success";
    	}

    	notificationService.notifyArgoCDChange(dto);
    	}


    private String formatSync(String status) {
        if (status == null) return " Unknown";

        switch (status.toLowerCase()) {
            case "synced": return " Synced";
            case "outofsync": return " Out Of Sync";
            default: return " " + status;
        }
    }

    private String formatHealth(String health) {
        if (health == null) return " Unknown";

        switch (health.toLowerCase()) {
            case "healthy": return " Healthy";
            case "degraded": return " Degraded";
            case "progressing": return " Progressing";
            default: return " " + health;
        }
    }

    
    
    
    
    
    //verifier si le projet est deployer ou nn
    public boolean isProjectDeployed(Long gitlabProjectId) {
        try {
            List<ArgoCDStatsDTO> apps = getAllApplicationStats();

            return apps.stream().anyMatch(app ->
                    app.getApplicationName() != null &&
                    app.getApplicationName().toLowerCase()
                            .contains(String.valueOf(gitlabProjectId))
            );

        } catch (Exception e) {
            return false;
        }
    }
    
 // Dans ArgoCDService.java - Ajoutez cette méthode
    public List<ArgoCDResult> getAllArgoCDResultsFromDB() {
        try {
            return argoCDRepository.findAll();
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la récupération des résultats ArgoCD: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // Optionnel : méthode pour obtenir les résultats par projet
    public List<ArgoCDResult> getArgoCDResultsByProjectId(Long projectId) {
        try {
            return argoCDRepository.findAll().stream()
                    .filter(r -> r.getProject() != null && r.getProject().getId().equals(projectId))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // Optionnel : méthode pour obtenir un résultat par nom d'application
    public ArgoCDResult getArgoCDResultByApplicationName(String applicationName) {
        try {
            return argoCDRepository.findByApplicationName(applicationName).orElse(null);
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            return null;
        }
    }

}