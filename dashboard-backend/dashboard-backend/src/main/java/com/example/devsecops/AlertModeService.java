package com.example.devsecops;

import org.springframework.stereotype.Service;

@Service
public class AlertModeService {

    private final AlertConfigRepository repo;

    public AlertModeService(AlertConfigRepository repo) {
        this.repo = repo;
    }

    public String getMode() {
        return repo.findAll()
                .stream()
                .findFirst()
                .map(AlertConfig::getMode)
                .orElse("ALL");
    }

    public boolean isAllowed(String severity) {

        String mode = getMode();

        return switch (mode) {

            case "BLOCKER_ONLY" ->
                    severity.equals("BLOCKER");

            case "CRITICAL_HIGH" ->
                    severity.equals("BLOCKER")
                            || severity.equals("CRITICAL");

            case "ALL" -> true;

            default -> true;
        };
    }
}
