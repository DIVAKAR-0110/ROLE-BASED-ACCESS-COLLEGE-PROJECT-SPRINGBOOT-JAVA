package com.taskmanager.service;

import com.taskmanager.model.AppRole;
import com.taskmanager.model.AppUser;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class AuthorizationService {

    private final UserService userService;
    private final RoleService roleService;
    private final RoleAuthorityService roleAuthorityService;

    public AuthorizationService(UserService userService, RoleService roleService, RoleAuthorityService roleAuthorityService) {
        this.userService = userService;
        this.roleService = roleService;
        this.roleAuthorityService = roleAuthorityService;
    }

    public boolean canViewEmployees(Authentication authentication) {
        return getAssignedRoles(authentication).stream().anyMatch(role -> role.isViewEmployees() || role.isManageEmployees());
    }

    public boolean canManageEmployees(Authentication authentication) {
        return getAssignedRoles(authentication).stream().anyMatch(AppRole::isManageEmployees);
    }

    public boolean canViewStudents(Authentication authentication) {
        return getAssignedRoles(authentication).stream().anyMatch(role -> role.isViewStudents() || role.isManageStudents());
    }

    public boolean canManageStudents(Authentication authentication) {
        return getAssignedRoles(authentication).stream().anyMatch(AppRole::isManageStudents);
    }

    public boolean canManageUsers(Authentication authentication) {
        return roleAuthorityService.isPrimaryAdmin(authentication) || getAssignedRoles(authentication).stream().anyMatch(AppRole::isManageUsers);
    }

    public boolean canManageRoles(Authentication authentication) {
        return roleAuthorityService.isPrimaryAdmin(authentication) || getAssignedRoles(authentication).stream().anyMatch(AppRole::isManageRoles);
    }

    public boolean canManageDepartments(Authentication authentication) {
        return roleAuthorityService.isPrimaryAdmin(authentication) || getAssignedRoles(authentication).stream().anyMatch(AppRole::isManageDepartments);
    }

    public boolean canManageDepartment(Authentication authentication, String department) {
        if (!canManageEmployees(authentication) && !canManageStudents(authentication)) {
            return false;
        }
        if (roleAuthorityService.isPrimaryAdmin(authentication)) {
            return true;
        }
        AppUser user = getCurrentUser(authentication);
        if (user == null) {
            return false;
        }
        boolean hasDepartmentScopedRole = getAssignedRoles(authentication).stream()
                .anyMatch(role -> roleAuthorityService.isDepartmentScoped(role));
        return !hasDepartmentScopedRole || Objects.equals(normalize(user.getDepartment()), normalize(department));
    }

    public boolean isDepartmentScopedManager(Authentication authentication) {
        return !roleAuthorityService.isPrimaryAdmin(authentication)
                && getAssignedRoles(authentication).stream().anyMatch(role -> roleAuthorityService.isDepartmentScoped(role));
    }

    public AppUser getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return userService.findByUsername(authentication.getName()).orElse(null);
    }

    private List<AppRole> getAssignedRoles(Authentication authentication) {
        AppUser user = getCurrentUser(authentication);
        if (user == null || user.getRoles() == null) {
            return List.of();
        }
        return user.getRoles().stream()
                .map(roleService::findByName)
                .filter(optionalRole -> optionalRole.isPresent())
                .map(optionalRole -> optionalRole.get())
                .toList();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }
}
