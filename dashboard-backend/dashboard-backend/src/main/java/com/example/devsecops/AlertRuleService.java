package com.example.devsecops;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AlertRuleService {

    private final AlertConfigRepository repo;
    private final NotificationService notificationService;

    public AlertRuleService(AlertConfigRepository repo,
                            NotificationService notificationService) {
        this.repo = repo;
        this.notificationService = notificationService;
    }

    public void checkAndNotifyIssues(String projectKey, List<SonarIssueDTO> issues) {

        List<AlertConfig> rules = repo.findAll();

        Map<String, Integer> counts = new HashMap<>();

        for (SonarIssueDTO i : issues) {
            counts.merge(i.getSeverity(), 1, Integer::sum);
        }

        List<SonarIssueDTO> triggered = new ArrayList<>();

        for (AlertConfig r : rules) {

            if (!r.isEnabled()) continue;

            String severity = r.getSeverity();
            int count = counts.getOrDefault(severity, 0);

            if (count >= r.getThreshold()) {

                triggered.addAll(
                        issues.stream()
                                .filter(i -> i.getSeverity().equalsIgnoreCase(severity))
                                .toList()
                );
            }
        }

        if (triggered.isEmpty()) return;

        // 🔴 POPUP SUMMARY
        notificationService.sendGlobalNotification(
                "Severity Threshold Triggered",
                counts.toString(),
                "error"
        );

        // 🔔 ISSUE DETAILS
        for (SonarIssueDTO i : triggered) {

            String msg =
                    "Severity: " + i.getSeverity() + "\n" +
                    "Type: " + i.getType() + "\n" +
                    "Message: " + i.getMessage() + "\n" +
                    "Component: " + i.getComponent() + "\n" +
                    "Line: " + i.getLine();

            notificationService.sendGlobalNotification(
                    "Sonar Issue",
                    msg,
                    mapSeverity(i.getSeverity())
            );
        }
    }

    private String mapSeverity(String severity) {
        return switch (severity.toUpperCase()) {
            case "BLOCKER", "CRITICAL" -> "error";
            case "MAJOR" -> "warning";
            default -> "info";
        };
    }


    
    
}
