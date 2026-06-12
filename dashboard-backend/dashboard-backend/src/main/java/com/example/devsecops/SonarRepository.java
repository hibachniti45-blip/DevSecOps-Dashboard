package com.example.devsecops;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface SonarRepository extends JpaRepository<SonarResult, Long> {}

