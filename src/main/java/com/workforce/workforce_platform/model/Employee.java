package com.workforce.workforce_platform.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;

import java.util.List;

@Entity
public class Employee {
    @Id
    private int employeeId;

    @jakarta.validation.constraints.Pattern(regexp = "[^<>]*")
    private String name;

    @jakarta.validation.constraints.Pattern(regexp = "[^<>]*")
    private String department;


    private int experience;
    private double performanceScore;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Skill> skills;

    public Employee() {
    }

    public Employee(int employeeId, String name, String department, int experience, double performanceScore) {
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.experience = experience;
        this.performanceScore = performanceScore;
    }

    public Employee(int employeeId, String name, String department,
                    int experience, double performanceScore,
                    List<Skill> skills) {

        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.experience = experience;
        this.performanceScore = performanceScore;
        this.skills = skills;
    }


    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getExperience() {
        return experience;
    }

    public double getPerformanceScore() {
        return performanceScore;
    }

    public List<Skill> getSkills() {
        return skills;
    }


    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public void setPerformanceScore(double performanceScore) {
        this.performanceScore = performanceScore;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeId=" + employeeId +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                ", experience=" + experience +
                ", performanceScore=" + performanceScore +
                '}';
    }

    // import com.fasterxml.jackson.annotation.JsonProperty;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}