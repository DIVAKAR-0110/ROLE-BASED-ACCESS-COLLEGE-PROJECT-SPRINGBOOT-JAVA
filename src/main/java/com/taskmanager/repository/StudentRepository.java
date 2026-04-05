package com.taskmanager.repository;

import com.taskmanager.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface StudentRepository extends MongoRepository<Student, String> {
    Optional<Student> findByStudentId(String studentId);
    Optional<Student> findByRollNumber(String rollNumber);
    Optional<Student> findByRegisterNumber(String registerNumber);
    Optional<Student> findByUsername(String username);
    long countByDepartmentIgnoreCase(String department);
}
