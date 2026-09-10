package com.workforce.workforce_platform.controller;

import com.workforce.workforce_platform.model.Project;
import com.workforce.workforce_platform.model.RecommendationResult;
import com.workforce.workforce_platform.service.ProjectService;
import com.workforce.workforce_platform.service.RecommendationEngine;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendation")
public class RecommendationController {

    private final RecommendationEngine recommendationEngine;
    private final ProjectService projectService;

    public RecommendationController(
            RecommendationEngine recommendationEngine,
            ProjectService projectService) {
        this.recommendationEngine = recommendationEngine;
        this.projectService = projectService;
    }

    @GetMapping("/{projectId}")
    public RecommendationResult recommend(@PathVariable int projectId) {

        Project project = projectService.getProjectById(projectId);

        if (project == null) {
            return null;
        }

        return recommendationEngine.recommendBestEmployee(project);
    }


}