package com.workforce.workforce_platform.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;

@Entity
public class Project {


    @Id
    private int projectId;

    @jakarta.validation.constraints.Pattern(regexp = "[^<>]*")
    private String projectName;

    @jakarta.validation.constraints.Pattern(regexp = "[^<>]*")
    private String department;
    private int duration;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Skill> requiredSkills;


    public Project() {
    }

    public Project(int projectId, String projectName, String department,
                   List<Skill> requiredSkills, int duration) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.department = department;
        this.requiredSkills = requiredSkills;
        this.duration = duration;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getDepartment() {
        return department;
    }

    public int getDuration() {
        return duration;
    }

    public List<Skill> getRequiredSkills() {
        return requiredSkills;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setRequiredSkills(List<Skill> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    @Override
    public String toString() {
        return "Project{" +
                "projectId=" + projectId +
                ", projectName='" + projectName + '\'' +
                ", department='" + department + '\'' +
                ", duration=" + duration +
                ", requiredSkills=" + requiredSkills +
                '}';
    }
}
