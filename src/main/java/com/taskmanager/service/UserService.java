package com.taskmanager.service;

import com.taskmanager.dto.UserForm;
import com.taskmanager.model.AppUser;
import com.taskmanager.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String DEFAULT_PASSWORD = "password";

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    public List<AppUser> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(AppUser::getUsername, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    public Optional<AppUser> getById(String id) {
        return userRepository.findById(id);
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    public AppUser saveUser(UserForm form) {
        AppUser user = form.getId() == null || form.getId().isBlank()
                ? new AppUser()
                : userRepository.findById(form.getId()).orElse(new AppUser());

        user.setUsername(form.getUsername().trim());
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim());
        user.setDepartment(form.getDepartment() == null ? null : form.getDepartment().trim());
        user.setRoles(form.getRoles().isEmpty() ? java.util.Set.of("EMPLOYEE") : form.getRoles());

        if (user.getId() == null) {
            String rawPassword = form.getPassword() == null || form.getPassword().isBlank() ? DEFAULT_PASSWORD : form.getPassword();
            user.setPassword(passwordEncoder.encode(rawPassword));
        } else if (form.getPassword() != null && !form.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }

        return userRepository.save(user);
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    public void deleteUserByUsername(String username) {
        userRepository.findByUsername(username)
                .ifPresent(user -> userRepository.deleteById(user.getId()));
    }

    public UserForm toForm(AppUser user) {
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setUsername(user.getUsername());
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setDepartment(user.getDepartment());
        form.setRoles(user.getRoles());
        return form;
    }

    public long countUsers() {
        return userRepository.count();
    }

    public java.util.Map<String, Long> countUsersByRole() {
        return userRepository.findAll()
                .stream()
                .flatMap(user -> user.getRoles().stream())
                .collect(Collectors.groupingBy(role -> role, Collectors.counting()));
    }

    public Optional<AppUser> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean usernameExistsForOtherUser(String username, String currentId) {
        if (username == null || username.isBlank()) {
            return false;
        }
        return userRepository.findByUsername(username)
                .map(user -> currentId == null || !user.getId().equals(currentId))
                .orElse(false);
    }

    public AppUser createOrUpdateEmployeeAccount(String username, String fullName, String email, String department) {
        AppUser user = userRepository.findByUsername(username).orElseGet(AppUser::new);
        boolean isNew = user.getId() == null;
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setDepartment(department);
        Set<String> roles = new HashSet<>(user.getRoles() == null ? Set.of() : user.getRoles());
        roles.add("EMPLOYEE");
        user.setRoles(roles);
        if (isNew) {
            user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        }
        return userRepository.save(user);
    }

    public AppUser createOrUpdateStudentAccount(
            String username,
            String fullName,
            String email,
            String department,
            String role,
            String rawPassword) {
        AppUser user = userRepository.findByUsername(username).orElseGet(AppUser::new);
        boolean isNew = user.getId() == null;
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setDepartment(department);
        Set<String> roles = new HashSet<>(user.getRoles() == null ? Set.of() : user.getRoles());
        roles.add(role == null || role.isBlank() ? "STUDENT" : role.trim().toUpperCase());
        user.setRoles(roles);
        if (isNew) {
            user.setPassword(passwordEncoder.encode(rawPassword == null || rawPassword.isBlank() ? DEFAULT_PASSWORD : rawPassword));
        } else if (rawPassword != null && !rawPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(rawPassword));
        }
        return userRepository.save(user);
    }

    public void removeRoleOrDeleteUser(String username, String roleName) {
        userRepository.findByUsername(username)
                .ifPresent(user -> {
                    Set<String> roles = new HashSet<>(user.getRoles() == null ? Set.of() : user.getRoles());
                    if (roleName != null && !roleName.isBlank()) {
                        roles.remove(roleName.trim().toUpperCase());
                    }
                    if (roles.isEmpty()) {
                        userRepository.deleteById(user.getId());
                        return;
                    }
                    user.setRoles(roles);
                    userRepository.save(user);
                });
    }

    public long countUsersByDepartment(String department) {
        return userRepository.countByDepartmentIgnoreCase(department);
    }

    public long countManagersByDepartment(String department, RoleService roleService) {
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getDepartment() != null && user.getDepartment().equalsIgnoreCase(department))
                .filter(user -> user.getRoles() != null && user.getRoles().stream().anyMatch(roleName ->
                        roleName.equalsIgnoreCase("MANAGER")
                                || roleService.findByName(roleName)
                                .map(role -> role.isDepartmentScoped() || role.isManageEmployees() || role.isManageStudents())
                                .orElse(false)))
                .count();
    }
}
