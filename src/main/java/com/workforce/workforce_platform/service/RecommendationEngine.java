package com.workforce.workforce_platform.service;

import com.workforce.workforce_platform.model.Employee;
import com.workforce.workforce_platform.model.Project;
import com.workforce.workforce_platform.model.RecommendationResult;
import com.workforce.workforce_platform.model.Skill;
import com.workforce.workforce_platform.repository.EmployeeRepository;
import com.workforce.workforce_platform.repository.RecommendationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationEngine {

    private final EmployeeRepository employeeRepository;
    private final MLPredictionService mlPredictionService;
    private final RecommendationRepository recommendationRepository;

    public RecommendationEngine(
            EmployeeRepository employeeRepository,
            MLPredictionService mlPredictionService,
            RecommendationRepository recommendationRepository) {

        this.employeeRepository = employeeRepository;
        this.mlPredictionService = mlPredictionService;
        this.recommendationRepository = recommendationRepository;
    }

    public RecommendationResult recommendBestEmployee(Project project) {

        List<Employee> employees = employeeRepository.findAll();

        Employee bestEmployee = null;
        double bestMatchPercentage = -1;

        List<Skill> bestMatchingSkills = new ArrayList<>();
        List<Skill> bestMissingSkills = new ArrayList<>();

        for (Employee employee : employees) {

            List<Skill> matchingSkills = new ArrayList<>();
            List<Skill> missingSkills = new ArrayList<>();

            for (Skill requiredSkill : project.getRequiredSkills()) {

                boolean found = false;

                for (Skill employeeSkill : employee.getSkills()) {

                    if (employeeSkill.getSkillName()
                            .equalsIgnoreCase(requiredSkill.getSkillName())) {

                        found = true;
                        matchingSkills.add(requiredSkill);
                        break;
                    }
                }

                if (!found) {
                    missingSkills.add(requiredSkill);
                }
            }

            int totalRequiredSkills =
                    project.getRequiredSkills().size();

            int currentMatch =
                    matchingSkills.size();

            double matchPercentage = 0;

            if (totalRequiredSkills > 0) {
                matchPercentage =
                        ((double) currentMatch / totalRequiredSkills) * 100;
            }

            String projectType = project.getDepartment();

            int java = 0;
            int python = 0;
            int sql = 0;
            int react = 0;
            int aws = 0;

            for (Skill skill : employee.getSkills()) {

                String skillName =
                        skill.getSkillName().toLowerCase();

                if (skillName.equals("java")) {
                    java = 1;
                }

                if (skillName.equals("python")) {
                    python = 1;
                }

                if (skillName.equals("sql")) {
                    sql = 1;
                }

                if (skillName.equals("react")) {
                    react = 1;
                }

                if (skillName.equals("aws")) {
                    aws = 1;
                }
            }

            Map<String, Object> mlResult =
                    mlPredictionService.predict(
                            employee.getExperience(),
                            employee.getPerformanceScore(),
                            java,
                            python,
                            sql,
                            react,
                            aws,
                            projectType,
                            matchPercentage
                    );

            boolean mlSuitable =
                    Boolean.TRUE.equals(
                            mlResult.get("suitable")
                    );

            double mlProbability =
                    ((Number) mlResult.get("probability"))
                            .doubleValue();

            double finalScore =
                    (matchPercentage * 0.7)
                            +
                            (mlProbability * 0.3);

            if (mlSuitable &&
                    finalScore > bestMatchPercentage) {

                bestMatchPercentage = finalScore;
                bestEmployee = employee;
                bestMatchingSkills = matchingSkills;
                bestMissingSkills = missingSkills;
            }
        }

        if (bestEmployee == null) {
            return null;
        }

        RecommendationResult result =
                new RecommendationResult(
                        bestEmployee.getEmployeeId(),
                        project.getProjectName(),
                        bestEmployee.getName(),
                        bestMatchPercentage,
                        bestMatchingSkills,
                        bestMissingSkills,
                        "Employee was selected based on skill match and ML suitability prediction."
                );

        return recommendationRepository.save(result);
    }
}