// ArgoCDRepository.java
package com.example.devsecops;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ArgoCDRepository extends JpaRepository<ArgoCDResult, Long> {
    
    // Rechercher par nom d'application
    Optional<ArgoCDResult> findByApplicationName(String applicationName);
    
    // Rechercher par source project name
    List<ArgoCDResult> findBySourceProjectName(String sourceProjectName);
    
    // Rechercher par date de mise à jour
    List<ArgoCDResult> findByUpdatedAtAfter(java.time.LocalDateTime date);
    
    // Rechercher les applications avec un certain statut
    List<ArgoCDResult> findBySyncStatus(String syncStatus);
    List<ArgoCDResult> findByHealthStatus(String healthStatus);
}