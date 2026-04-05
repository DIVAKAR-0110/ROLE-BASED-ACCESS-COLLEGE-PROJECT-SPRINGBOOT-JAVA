package com.taskmanager.repository;

import com.taskmanager.model.Department;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface DepartmentRepository extends MongoRepository<Department, String> {
    Optional<Department> findByCode(String code);
    Optional<Department> findByName(String name);
}
