package com.workforce.workforce_platform.service;

import com.workforce.workforce_platform.model.*;
import com.workforce.workforce_platform.repository.EmployeeRepository;
import com.workforce.workforce_platform.repository.RecommendationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class RecommendationEngine {

    private final EmployeeRepository employeeRepository;
    private final MLPredictionService mlPredictionService;
    private final RecommendationRepository recommendationRepository;

    public RecommendationEngine(EmployeeRepository employeeRepository,
                                MLPredictionService mlPredictionService,
                                RecommendationRepository recommendationRepository) {
        this.employeeRepository = employeeRepository;
        this.mlPredictionService = mlPredictionService;
        this.recommendationRepository = recommendationRepository;
    }

    private record Candidate(Employee employee, double skillScore, List<Skill> matching,
                             List<Skill> missing, Map<?, ?> ml) {}

    public List<RecommendationResult> rank(Project project) {
        List<Candidate> candidates = new ArrayList<>();
        boolean mlWorking = true;

        for (Employee employee : employeeRepository.findAll()) {
            Set<String> has = new HashSet<>();
            employee.getSkills().forEach(s -> has.add(s.getSkillName().trim().toLowerCase()));

            List<Skill> matching = new ArrayList<>();
            List<Skill> missing = new ArrayList<>();
            for (Skill required : project.getRequiredSkills()) {
                (has.contains(required.getSkillName().trim().toLowerCase()) ? matching : missing)
                        .add(required);
            }
            int total = project.getRequiredSkills().size();
            double skillScore = total == 0 ? 0 : 100.0 * matching.size() / total;

            Map<?, ?> ml = null;
            if (mlWorking) {
                ml = mlPredictionService.predict(
                        employee.getExperience(), employee.getPerformanceScore(),
                        flag(has, "java"), flag(has, "python"), flag(has, "sql"),
                        flag(has, "react"), flag(has, "aws"),
                        project.getDepartment(), skillScore);
                mlWorking = ml != null;
            }
            candidates.add(new Candidate(employee, skillScore, matching, missing, ml));
        }

        List<RecommendationResult> ranked = new ArrayList<>();
        for (Candidate c : candidates) {
            double score = c.skillScore();
            // If ML failed for anyone, everyone is compared on skills only
            if (mlWorking) {
                if (!Boolean.TRUE.equals(c.ml().get("suitable"))) continue;
                double probability = ((Number) c.ml().get("probability")).doubleValue();
                if (probability <= 1) probability *= 100;
                score = c.skillScore() * 0.7 + probability * 0.3;
            }
            ranked.add(new RecommendationResult(
                    c.employee().getEmployeeId(), project.getProjectName(),
                    c.employee().getName(), score, c.matching(), c.missing(),
                    mlWorking ? "Selected using skill match and ML suitability prediction."
                            : "Selected using skill match only, because the ML service was unavailable."));
        }
        ranked.sort(Comparator.comparingDouble(RecommendationResult::getSkillMatch).reversed());
        return ranked;
    }

    // Saves the manager's choice, replacing any earlier one for this project
    public RecommendationResult assign(Project project, int employeeId) {
        RecommendationResult choice = rank(project).stream()
                .filter(r -> r.getEmployeeId() == employeeId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        recommendationRepository.deleteAll(
                recommendationRepository.findByProjectName(project.getProjectName()));
        return recommendationRepository.save(choice);
    }

    private int flag(Set<String> skills, String name) {
        return skills.contains(name) ? 1 : 0;
    }
}