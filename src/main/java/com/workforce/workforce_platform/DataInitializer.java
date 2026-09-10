package com.workforce.workforce_platform;

import com.workforce.workforce_platform.model.Employee;
import com.workforce.workforce_platform.model.Skill;
import com.workforce.workforce_platform.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.workforce.workforce_platform.repository.ProjectRepository;
import com.workforce.workforce_platform.model.Project;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    public DataInitializer(EmployeeRepository employeeRepository,
                           ProjectRepository projectRepository) {
        this.employeeRepository = employeeRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    public void run(String... args) {

        if (employeeRepository.count() == 0) {

            Skill java = new Skill("Java", "Advanced");
            Skill sql = new Skill("SQL", "Intermediate");

            List<Skill> rahulSkills = new ArrayList<>();
            rahulSkills.add(java);
            rahulSkills.add(sql);

            Employee rahul = new Employee(
                    101,
                    "Rahul",
                    "Development",
                    5,
                    90,
                    rahulSkills
            );

            Skill python = new Skill("Python", "Advanced");
            Skill aws = new Skill("AWS", "Beginner");

            List<Skill> priyaSkills = new ArrayList<>();
            priyaSkills.add(python);
            priyaSkills.add(aws);

            Employee priya = new Employee(
                    102,
                    "Priya",
                    "AI",
                    3,
                    88,
                    priyaSkills
            );

            Skill react = new Skill("React", "Intermediate");
            Skill johnJava = new Skill("Java", "Advanced");

            List<Skill> johnSkills = new ArrayList<>();
            johnSkills.add(react);
            johnSkills.add(johnJava);

            Employee john = new Employee(
                    103,
                    "John",
                    "Frontend",
                    4,
                    85,
                    johnSkills
            );

            employeeRepository.save(rahul);
            employeeRepository.save(priya);
            employeeRepository.save(john);

            System.out.println("Initial employees added successfully!");

        }

        if (projectRepository.count() == 0) {

            Skill python = new Skill("Python", "Required");
            Skill sql = new Skill("SQL", "Required");

            List<Skill> aiSkills = new ArrayList<>();
            aiSkills.add(python);
            aiSkills.add(sql);

            Project project1 = new Project(
                    501,
                    "AI Resume Analyzer",
                    "AI",
                    aiSkills,
                    6
            );

            Skill java = new Skill("Java", "Required");
            Skill react = new Skill("React", "Required");
            Skill devSql = new Skill("SQL", "Required");

            List<Skill> developmentSkills = new ArrayList<>();
            developmentSkills.add(java);
            developmentSkills.add(react);
            developmentSkills.add(devSql);

            Project project2 = new Project(
                    502,
                    "E-Commerce Website",
                    "Development",
                    developmentSkills,
                    8
            );

            Skill aws = new Skill("AWS", "Required");
            Skill cloudJava = new Skill("Java", "Required");

            List<Skill> cloudSkills = new ArrayList<>();
            cloudSkills.add(aws);
            cloudSkills.add(cloudJava);

            Project project3 = new Project(
                    503,
                    "Cloud Migration",
                    "Cloud",
                    cloudSkills,
                    12
            );

            projectRepository.save(project1);
            projectRepository.save(project2);
            projectRepository.save(project3);

            System.out.println("Initial projects added successfully!");
        }
    }
}
