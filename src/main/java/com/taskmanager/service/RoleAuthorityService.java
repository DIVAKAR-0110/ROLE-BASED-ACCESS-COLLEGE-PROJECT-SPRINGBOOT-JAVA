package com.taskmanager.service;

import com.taskmanager.model.AppRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Locale;

@Service
public class RoleAuthorityService {

    public String toAuthority(String roleName) {
        return "ROLE_" + roleName.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_");
    }

    public boolean hasAuthority(Collection<? extends GrantedAuthority> authorities, String roleName) {
        String authority = toAuthority(roleName);
        return authorities.stream().anyMatch(item -> item.getAuthority().equals(authority));
    }

    public boolean hasRole(Authentication authentication, String roleName) {
        return authentication != null && hasAuthority(authentication.getAuthorities(), roleName);
    }

    public boolean isPrimaryAdmin(Authentication authentication) {
        return hasRole(authentication, "ADMIN");
    }

    public boolean isDepartmentScoped(AppRole role) {
        return role != null && role.isDepartmentScoped() && role.isManageEmployees();
    }
}
