package com.taskmanager.service;

import com.taskmanager.model.Employee;
import com.taskmanager.repository.EmployeeRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repo;
    private final UserService userService;
    private final AuthorizationService authorizationService;

    public EmployeeService(EmployeeRepository repo, UserService userService, AuthorizationService authorizationService) {
        this.repo = repo;
        this.userService = userService;
        this.authorizationService = authorizationService;
    }

    public Employee save(Employee emp) {
        String previousUsername = null;
        if (emp.getId() != null && !emp.getId().isBlank()) {
            Employee existingEmployee = getById(emp.getId());
            if (existingEmployee != null && existingEmployee.getEmployeeId() != null) {
                previousUsername = existingEmployee.getEmployeeId().trim().toLowerCase();
            }
        }

        Employee savedEmployee = repo.save(emp);
        String username = savedEmployee.getEmployeeId().trim().toLowerCase();
        if (previousUsername != null && !previousUsername.equalsIgnoreCase(username)) {
            userService.removeRoleOrDeleteUser(previousUsername, "EMPLOYEE");
        }
        userService.createOrUpdateEmployeeAccount(
                username,
                savedEmployee.getName(),
                savedEmployee.getEmail(),
                savedEmployee.getDepartment());
        return savedEmployee;
    }

    public List<Employee> getAll() {
        return repo.findAll()
                .stream()
                .sorted(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public void delete(String id) {
        repo.findById(id).ifPresent(employee -> {
            if (employee.getEmployeeId() != null && !employee.getEmployeeId().isBlank()) {
                userService.removeRoleOrDeleteUser(employee.getEmployeeId().trim().toLowerCase(), "EMPLOYEE");
            }
            repo.deleteById(id);
        });
    }

    public Employee getById(String id) {
        return repo.findById(id).orElse(null);
    }

    public long countEmployees() {
        return repo.count();
    }

    public long countEmployeesByDepartment(String department) {
        return repo.countByDepartmentIgnoreCase(department);
    }

    public boolean employeeIdExistsForOtherRecord(String employeeId, String currentId) {
        if (employeeId == null || employeeId.isBlank()) {
            return false;
        }
        return repo.findByEmployeeId(employeeId)
                .map(employee -> currentId == null || !employee.getId().equals(currentId))
                .orElse(false);
    }

    public List<Employee> getAllForUser(Authentication authentication) {
        List<Employee> employees = getAll();
        if (authorizationService.isDepartmentScopedManager(authentication)) {
            String department = authorizationService.getCurrentUser(authentication) == null
                    ? ""
                    : authorizationService.getCurrentUser(authentication).getDepartment();
            return employees.stream()
                    .filter(employee -> employee.getDepartment() != null && employee.getDepartment().equalsIgnoreCase(department))
                    .toList();
        }
        return employees;
    }
}
