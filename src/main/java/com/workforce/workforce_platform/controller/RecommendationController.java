package com.workforce.workforce_platform.controller;

import com.workforce.workforce_platform.model.Project;
import com.workforce.workforce_platform.model.RecommendationResult;
import com.workforce.workforce_platform.service.ProjectService;
import com.workforce.workforce_platform.service.RecommendationEngine;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/recommendation")
public class RecommendationController {

    private final RecommendationEngine engine;
    private final ProjectService projectService;

    public RecommendationController(RecommendationEngine engine, ProjectService projectService) {
        this.engine = engine;
        this.projectService = projectService;
    }

    @GetMapping("/{projectId}")
    public List<RecommendationResult> topThree(@PathVariable int projectId) {
        return engine.rank(find(projectId)).stream().limit(3).toList();
    }

    @PostMapping("/{projectId}/assign/{employeeId}")
    public RecommendationResult assign(@PathVariable int projectId, @PathVariable int employeeId) {
        return engine.assign(find(projectId), employeeId);
    }

    private Project find(int projectId) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return project;
    }
}