package com.taskmanager.repository;

import com.taskmanager.model.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EmployeeRepository extends MongoRepository<Employee, String> {
    Optional<Employee> findByEmployeeId(String employeeId);
    long countByDepartmentIgnoreCase(String department);
}
