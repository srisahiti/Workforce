package com.workforce.workforce_platform.repository;

import com.workforce.workforce_platform.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
}