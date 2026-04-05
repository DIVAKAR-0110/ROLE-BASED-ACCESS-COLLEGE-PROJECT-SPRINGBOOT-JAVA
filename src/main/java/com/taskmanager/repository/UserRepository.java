package com.taskmanager.repository;

import com.taskmanager.model.AppUser;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<AppUser, String> {
    Optional<AppUser> findByUsername(String username);
    long countByDepartmentIgnoreCase(String department);
}
