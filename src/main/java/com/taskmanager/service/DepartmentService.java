package com.taskmanager.service;

import com.taskmanager.dto.DepartmentInsight;
import com.taskmanager.model.Department;
import com.taskmanager.repository.EmployeeRepository;
import com.taskmanager.repository.DepartmentRepository;
import com.taskmanager.repository.StudentRepository;
import com.taskmanager.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleService roleService;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            StudentRepository studentRepository,
            UserRepository userRepository,
            RoleService roleService) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.roleService = roleService;
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Department::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<Department> getById(String id) {
        return departmentRepository.findById(id);
    }

    public Optional<Department> getByName(String name) {
        return departmentRepository.findByName(name);
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    public Department save(Department department) {
        Instant now = Instant.now();
        if (department.getId() == null || department.getId().isBlank()) {
            department.setCreatedAt(now);
        } else {
            departmentRepository.findById(department.getId())
                    .map(Department::getCreatedAt)
                    .ifPresent(department::setCreatedAt);
        }
        department.setCode(department.getCode().trim().toUpperCase());
        department.setName(department.getName().trim());
        department.setCourse(department.getCourse().trim());
        department.setUpdatedAt(now);
        return departmentRepository.save(department);
    }

    public boolean codeExistsForOtherDepartment(String code, String currentId) {
        if (code == null || code.isBlank()) {
            return false;
        }
        return departmentRepository.findByCode(code.trim().toUpperCase())
                .map(department -> currentId == null || !department.getId().equals(currentId))
                .orElse(false);
    }

    public boolean nameExistsForOtherDepartment(String name, String currentId) {
        if (name == null || name.isBlank()) {
            return false;
        }
        return departmentRepository.findByName(name.trim())
                .map(department -> currentId == null || !department.getId().equals(currentId))
                .orElse(false);
    }

    public long countDepartments() {
        return departmentRepository.count();
    }

    public List<DepartmentInsight> getDepartmentInsights() {
        return getAllDepartments().stream()
                .map(department -> new DepartmentInsight(
                        department,
                        employeeRepository.countByDepartmentIgnoreCase(department.getName()),
                        studentRepository.countByDepartmentIgnoreCase(department.getName()),
                        userRepository.countByDepartmentIgnoreCase(department.getName()),
                        userRepository.findAll()
                                .stream()
                                .filter(user -> user.getDepartment() != null && user.getDepartment().equalsIgnoreCase(department.getName()))
                                .filter(user -> user.getRoles() != null && user.getRoles().stream().anyMatch(roleName ->
                                        roleName.equalsIgnoreCase("MANAGER")
                                                || roleService.findByName(roleName)
                                                .map(role -> role.isDepartmentScoped() || role.isManageEmployees() || role.isManageStudents())
                                                .orElse(false)))
                                .count()))
                .toList();
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    public boolean canDeleteDepartment(String id) {
        return departmentRepository.findById(id)
                .map(department -> employeeRepository.countByDepartmentIgnoreCase(department.getName()) == 0
                        && studentRepository.countByDepartmentIgnoreCase(department.getName()) == 0
                        && userRepository.countByDepartmentIgnoreCase(department.getName()) == 0)
                .orElse(false);
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    public void deleteById(String id) {
        departmentRepository.deleteById(id);
    }
}
