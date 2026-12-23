package com.workforce.workforce_platform.repository;

import com.workforce.workforce_platform.model.RecommendationResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationRepository extends JpaRepository<RecommendationResult, Long> {
    List<RecommendationResult> findByEmployeeId(int employeeId);
    List<RecommendationResult> findByProjectName(String projectName);
}