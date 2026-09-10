package com.workforce.workforce_platform.service;

import com.workforce.workforce_platform.model.Project;
import com.workforce.workforce_platform.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Project getProjectById(int projectId) {
        return projectRepository.findById(projectId).orElse(null);
    }

    public Project addProject(Project project) {
        return projectRepository.save(project);
    }

    public void deleteProject(int projectId) {
        projectRepository.deleteById(projectId);
    }
}