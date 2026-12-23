package com.workforce.workforce_platform.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
public class Skill {

    public Skill() {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long skillId;

    @jakarta.validation.constraints.Pattern(regexp = "[^<>]*")
    private String skillName;

    @jakarta.validation.constraints.Pattern(regexp = "[^<>]*")
    private String proficiency;

    public Skill(Long skillId, String skillName, String proficiency) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.proficiency = proficiency;
    }

    public Skill(String skillName, String proficiency) {
        this.skillName = skillName;
        this.proficiency = proficiency;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getProficiency() {
        return proficiency;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public void setProficiency(String proficiency) {
        this.proficiency = proficiency;
    }

    @Override
    public String toString() {
        return "Skill{" +
                "skillId=" + skillId +
                ", skillName='" + skillName + '\'' +
                ", proficiency='" + proficiency + '\'' +
                '}';
    }
}