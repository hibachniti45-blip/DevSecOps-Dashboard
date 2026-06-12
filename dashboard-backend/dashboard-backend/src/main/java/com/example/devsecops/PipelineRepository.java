package com.example.devsecops;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PipelineRepository extends JpaRepository<Pipeline, Long> {

    @Query("SELECT p.status, COUNT(p) FROM Pipeline p WHERE p.projectId = :projectId GROUP BY p.status")
    List<Object[]> countByStatus(@Param("projectId") Long projectId);
}
