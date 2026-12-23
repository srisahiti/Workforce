package com.workforce.workforce_platform.controller;

import com.workforce.workforce_platform.model.Employee;
import com.workforce.workforce_platform.model.RecommendationResult;
import com.workforce.workforce_platform.repository.RecommendationRepository;
import com.workforce.workforce_platform.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final PasswordEncoder passwordEncoder;
    private final EmployeeService employeeService;
    private final RecommendationRepository recommendationRepository;

    public EmployeeController(
            EmployeeService employeeService,
            RecommendationRepository recommendationRepository,
            PasswordEncoder passwordEncoder) {

        this.employeeService = employeeService;
        this.recommendationRepository = recommendationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable int id) {
        return employeeService.getEmployeeById(id);
    }



    @PostMapping("/register")
    public Employee registerEmployee(@RequestBody Employee employee) {
        String password = employee.getPassword();
        if (password == null || password.length() < 8 || password.length() > 64 || employee.getEmployeeId() <= 0) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        if (employeeService.getEmployeeById(employee.getEmployeeId()) != null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT);
        }
        employee.setPerformanceScore(0);
        if (employee.getSkills() != null) employee.getSkills().forEach(s -> s.setSkillId(null));
        employee.setPassword(passwordEncoder.encode(password));
        return employeeService.addEmployee(employee);
    }

    @PostMapping
    public Employee addEmployee(
            @RequestBody Employee employee) {

        return employeeService.addEmployee(employee);
    }

    @DeleteMapping("/{id}")
    public void deleteEmployee(@PathVariable int id) {
        employeeService.deleteEmployee(id);
    }

    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable int id,
            @RequestBody Employee employee) {

        Employee existingEmployee =
                employeeService.getEmployeeById(id);

        if (existingEmployee == null) {
            return null;
        }

        existingEmployee.setDepartment(
                employee.getDepartment());

        existingEmployee.setExperience(
                employee.getExperience());

        existingEmployee.setPerformanceScore(
                employee.getPerformanceScore());

        return employeeService.addEmployee(existingEmployee);
    }

    @GetMapping("/stats")
    public Map<String, Object> getStatistics() {

        List<Employee> employees =
                employeeService.getAllEmployees();

        int totalEmployees = employees.size();

        double averagePerformance =
                employees.stream()
                        .mapToDouble(
                                Employee::getPerformanceScore)
                        .average()
                        .orElse(0);

        long totalSkills =
                employees.stream()
                        .flatMap(employee ->
                                employee.getSkills().stream())
                        .map(skill ->
                                skill.getSkillName().toLowerCase())
                        .distinct()
                        .count();

        Map<String, Object> stats = new HashMap<>();

        stats.put("totalEmployees", totalEmployees);

        stats.put(
                "averagePerformance",
                Math.round(
                        averagePerformance * 100.0) / 100.0
        );

        stats.put(
                "totalUniqueSkills",
                totalSkills
        );

        return stats;
    }

    @GetMapping("/{id}/recommendations")
    public List<RecommendationResult> getEmployeeRecommendations(
            @PathVariable int id) {

        return recommendationRepository
                .findByEmployeeId(id);
    }
}