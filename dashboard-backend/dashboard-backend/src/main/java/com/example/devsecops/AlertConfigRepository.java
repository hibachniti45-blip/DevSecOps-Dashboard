package com.example.devsecops;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AlertConfigRepository extends JpaRepository<AlertConfig, Long> {

    Optional<AlertConfig> findBySeverity(String severity);
}
