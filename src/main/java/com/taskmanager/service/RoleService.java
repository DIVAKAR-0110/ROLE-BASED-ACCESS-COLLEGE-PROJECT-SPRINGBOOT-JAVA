package com.taskmanager.service;

import com.taskmanager.dto.RoleForm;
import com.taskmanager.model.AppRole;
import com.taskmanager.repository.RoleRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<AppRole> getAllRoles() {
        return roleRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(AppRole::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<AppRole> findById(String id) {
        return roleRepository.findById(id);
    }

    public Optional<AppRole> findByName(String name) {
        return roleRepository.findByName(name);
    }

    @PreAuthorize("@authorizationService.canManageRoles(authentication)")
    public AppRole save(RoleForm form) {
        AppRole role = form.getId() == null || form.getId().isBlank()
                ? new AppRole()
                : roleRepository.findById(form.getId()).orElse(new AppRole());
        role.setName(form.getName().trim().toUpperCase());
        role.setDescription(form.getDescription());
        role.setViewEmployees(form.isViewEmployees());
        role.setManageEmployees(form.isManageEmployees());
        role.setViewStudents(form.isViewStudents());
        role.setManageStudents(form.isManageStudents());
        role.setManageUsers(form.isManageUsers());
        role.setManageRoles(form.isManageRoles());
        role.setManageDepartments(form.isManageDepartments());
        role.setDepartmentScoped(form.isDepartmentScoped());
        return roleRepository.save(role);
    }

    public RoleForm toForm(AppRole role) {
        RoleForm form = new RoleForm();
        form.setId(role.getId());
        form.setName(role.getName());
        form.setDescription(role.getDescription());
        form.setViewEmployees(role.isViewEmployees());
        form.setManageEmployees(role.isManageEmployees());
        form.setViewStudents(role.isViewStudents());
        form.setManageStudents(role.isManageStudents());
        form.setManageUsers(role.isManageUsers());
        form.setManageRoles(role.isManageRoles());
        form.setManageDepartments(role.isManageDepartments());
        form.setDepartmentScoped(role.isDepartmentScoped());
        return form;
    }

    public boolean existsByNameForOtherRole(String name, String currentId) {
        if (name == null || name.isBlank()) {
            return false;
        }
        return roleRepository.findByName(name.trim().toUpperCase())
                .map(role -> currentId == null || !role.getId().equals(currentId))
                .orElse(false);
    }
}
