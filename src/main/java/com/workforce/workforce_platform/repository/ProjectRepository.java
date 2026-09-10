package com.workforce.workforce_platform.repository;

import com.workforce.workforce_platform.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Integer> {
}