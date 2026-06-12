package com.example.devsecops;

import com.example.devsecops.FortifyResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FortifyRepository extends JpaRepository<FortifyResult, Long> {
}