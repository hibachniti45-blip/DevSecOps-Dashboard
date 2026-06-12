package com.example.devsecops;

import com.example.devsecops.NexusResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NexusRepository extends JpaRepository<NexusResult, Long> {
}