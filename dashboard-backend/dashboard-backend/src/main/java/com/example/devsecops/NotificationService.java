package com.example.devsecops;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationRepository repository;

    private final Set<String> sentCache = ConcurrentHashMap.newKeySet();

    public NotificationService(SimpMessagingTemplate messagingTemplate,
                               NotificationRepository repository) {
        this.messagingTemplate = messagingTemplate;
        this.repository = repository;
    }

    // ================= CORE ENGINE =================
    private void send(NotificationDTO dto) {
        // Clé plus unique et stable
        String cacheKey = dto.getTitle() + "|" + 
                         (dto.getMessage() != null ? dto.getMessage().hashCode() : "") + "|" + 
                         dto.getType();

        if (sentCache.contains(cacheKey)) {
            System.out.println("🔄 Notification ignorée (déjà envoyée) : " + dto.getTitle());
            return;
        }

        sentCache.add(cacheKey);

        // Nettoyage du cache après 30 secondes
        CompletableFuture.delayedExecutor(30, TimeUnit.SECONDS)
                .execute(() -> sentCache.remove(cacheKey));

        // Sauvegarde en base
        Notification notif = new Notification(
                dto.getTitle(),
                dto.getMessage(),
                dto.getType(),
                dto.getUsername(),
                dto.getTimestamp()
        );
        repository.save(notif);

        // Envoi WebSocket
        if (dto.getUsername() == null) {
            messagingTemplate.convertAndSend("/topic/notifications/global", dto);
            System.out.println("📢 Notification globale envoyée : " + dto.getTitle());
        } else {
            messagingTemplate.convertAndSend("/topic/notifications/developer/" + dto.getUsername(), dto);
        }
    }

    // ================= PUBLIC API =================

    public void sendGlobalNotification(String title, String message, String type) {
        send(new NotificationDTO(title, message, type, null));
    }

    public void sendDeveloperNotification(String username, String title, String message, String type) {
        if (username == null || username.isBlank()) return;
        send(new NotificationDTO(title, message, type, username));
    }

    // ================= ARGOCD =================

    public void notifyArgoCDChange(ArgoCDStatsDTO stat) {

        String title = "ArgoCD Alert - " + stat.getApplicationName();

        String msg =
                "Application: " + stat.getApplicationName() + "\n" +
                "Project: " + stat.getNamespace() + "\n" +
                "Sync: " + stat.getSyncStatus() + "\n" +
                "Health: " + stat.getHealthStatus();

        String type = getArgoCDNotificationType(stat);

        sendGlobalNotification(title, msg, type);
    }

    // ================= SONAR =================

    public void notifySonarAnalysis(SonarStatsDTO stat) {

        String title = "Code Quality Alert - " +
                (stat.getProjectName() != null ? stat.getProjectName() : stat.getProjectKey());

        String msg =
                "Project: " + stat.getProjectKey() + "\n" +
                "Bugs: " + stat.getBugs() + "\n" +
                "Vulnerabilities: " + stat.getVulnerabilities() + "\n" +
                "Code Smells: " + stat.getCodeSmells() + "\n" +
                "Coverage: " + stat.getCoverage();

        String type = (stat.getBugs() > 0 || stat.getVulnerabilities() > 0)
                ? "warning"
                : "success";

        sendGlobalNotification(title, msg, type);
    }

    // ================= TYPE MAPPING =================

    private String getArgoCDNotificationType(ArgoCDStatsDTO stat) {

        if ("Healthy".equalsIgnoreCase(stat.getHealthStatus())
                && "Synced".equalsIgnoreCase(stat.getSyncStatus())) {
            return "success";
        }

        if ("Degraded".equalsIgnoreCase(stat.getHealthStatus())
                || "OutOfSync".equalsIgnoreCase(stat.getSyncStatus())) {
            return "error";
        }

        return "info";
    }
    
    
    
    
}
