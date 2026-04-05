package com.taskmanager.controller;

import com.taskmanager.model.AppUser;
import com.taskmanager.service.AuthorizationService;
import com.taskmanager.service.DepartmentService;
import com.taskmanager.service.EmployeeService;
import com.taskmanager.service.RoleService;
import com.taskmanager.service.StudentService;
import com.taskmanager.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final EmployeeService employeeService;
    private final StudentService studentService;
    private final UserService userService;
    private final RoleService roleService;
    private final DepartmentService departmentService;
    private final AuthorizationService authorizationService;

    public DashboardController(
            EmployeeService employeeService,
            StudentService studentService,
            UserService userService,
            RoleService roleService,
            DepartmentService departmentService,
            AuthorizationService authorizationService) {
        this.employeeService = employeeService;
        this.studentService = studentService;
        this.userService = userService;
        this.roleService = roleService;
        this.departmentService = departmentService;
        this.authorizationService = authorizationService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        boolean isAdmin = authorizationService.canManageRoles(authentication);
        boolean canManageEmployees = authorizationService.canManageEmployees(authentication);
        boolean canViewEmployees = authorizationService.canViewEmployees(authentication);
        boolean canManageStudents = authorizationService.canManageStudents(authentication);
        boolean canViewStudents = authorizationService.canViewStudents(authentication);
        boolean canManageUsers = authorizationService.canManageUsers(authentication);

        userService.findByUsername(authentication.getName())
                .ifPresent(user -> model.addAttribute("currentUser", user));
        model.addAttribute("username", authentication.getName());
        model.addAttribute("roles", roles);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("canViewEmployees", canViewEmployees);
        model.addAttribute("canManageEmployees", canManageEmployees);
        model.addAttribute("canManageStudents", canManageStudents);
        model.addAttribute("canViewStudents", canViewStudents);
        model.addAttribute("canManageUsers", canManageUsers);
        model.addAttribute("canManageRoles", authorizationService.canManageRoles(authentication));
        model.addAttribute("canManageDepartments", authorizationService.canManageDepartments(authentication));
        model.addAttribute("employeeCount", employeeService.countEmployees());
        model.addAttribute("studentCount", studentService.countStudents());
        model.addAttribute("userCount", userService.countUsers());
        model.addAttribute("adminCount", userService.countUsersByRole().getOrDefault("ADMIN", 0L));
        model.addAttribute("managerCount", userService.countUsersByRole().getOrDefault("MANAGER", 0L));
        model.addAttribute("employeeRoleCount", userService.countUsersByRole().getOrDefault("EMPLOYEE", 0L));
        model.addAttribute("studentRoleCount", userService.countUsersByRole().getOrDefault("STUDENT", 0L));
        model.addAttribute("roleCount", roleService.getAllRoles().size());
        model.addAttribute("departmentCount", departmentService.countDepartments());
        model.addAttribute("departmentInsights", departmentService.getDepartmentInsights());
        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        AppUser currentUser = userService.findByUsername(authentication.getName()).orElse(null);
        model.addAttribute("username", authentication.getName());
        model.addAttribute("roles", authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList());
        model.addAttribute("currentUser", currentUser);
        return "profile";
    }
}
