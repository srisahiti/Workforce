package com.workforce.workforce_platform.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.List;

@Entity
public class RecommendationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recommendationId;

    private int employeeId;
    private String projectName;
    private String recommendedEmployee;
    private double skillMatch;
    private String reason;

    private String matchingSkills;
    private String missingSkills;

    public RecommendationResult() {
    }

    public RecommendationResult(int employeeId,
                                String projectName,
                                String recommendedEmployee,
                                double skillMatch,
                                List<Skill> matchingSkills,
                                List<Skill> missingSkills,
                                String reason) {

        this.employeeId = employeeId;
        this.projectName = projectName;
        this.recommendedEmployee = recommendedEmployee;
        this.skillMatch = skillMatch;
        this.reason = reason;

        this.matchingSkills = convertSkills(matchingSkills);
        this.missingSkills = convertSkills(missingSkills);
    }

    private String convertSkills(List<Skill> skills) {
        if (skills == null || skills.isEmpty()) {
            return "";
        }

        return skills.stream()
                .map(Skill::getSkillName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }

    public Long getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(Long recommendationId) {
        this.recommendationId = recommendationId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getRecommendedEmployee() {
        return recommendedEmployee;
    }

    public void setRecommendedEmployee(String recommendedEmployee) {
        this.recommendedEmployee = recommendedEmployee;
    }

    public double getSkillMatch() {
        return skillMatch;
    }

    public void setSkillMatch(double skillMatch) {
        this.skillMatch = skillMatch;
    }

    public String getMatchingSkills() {
        return matchingSkills;
    }

    public void setMatchingSkills(String matchingSkills) {
        this.matchingSkills = matchingSkills;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}