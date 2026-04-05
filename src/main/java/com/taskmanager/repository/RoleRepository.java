package com.taskmanager.repository;

import com.taskmanager.model.AppRole;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RoleRepository extends MongoRepository<AppRole, String> {
    Optional<AppRole> findByName(String name);
}
