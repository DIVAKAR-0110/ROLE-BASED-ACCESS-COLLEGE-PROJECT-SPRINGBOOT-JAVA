package com.taskmanager.controller;

import com.taskmanager.model.Employee;
import com.taskmanager.service.AuthorizationService;
import com.taskmanager.service.DepartmentService;
import com.taskmanager.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService service;
    private final AuthorizationService authorizationService;
    private final DepartmentService departmentService;

    public EmployeeController(EmployeeService service, AuthorizationService authorizationService, DepartmentService departmentService) {
        this.service = service;
        this.authorizationService = authorizationService;
        this.departmentService = departmentService;
    }

    @ModelAttribute("departments")
    public java.util.List<com.taskmanager.model.Department> departments() {
        return departmentService.getAllDepartments();
    }

    @PreAuthorize("@authorizationService.canViewEmployees(authentication)")
    @GetMapping
    public String list(Model model, Authentication authentication) {
        model.addAttribute("employees", service.getAllForUser(authentication));
        model.addAttribute("isAdmin", authorizationService.canManageEmployees(authentication));
        model.addAttribute("departmentScoped", authorizationService.isDepartmentScopedManager(authentication));
        model.addAttribute("currentDepartment", authorizationService.getCurrentUser(authentication) == null
                ? ""
                : authorizationService.getCurrentUser(authentication).getDepartment());
        return "employee-list";
    }

    @PreAuthorize("@authorizationService.canManageEmployees(authentication)")
    @GetMapping("/new")
    public String addForm(Model model, Authentication authentication) {
        Employee employee = new Employee();
        if (authorizationService.isDepartmentScopedManager(authentication) && authorizationService.getCurrentUser(authentication) != null) {
            employee.setDepartment(authorizationService.getCurrentUser(authentication).getDepartment());
        }
        model.addAttribute("employee", employee);
        model.addAttribute("formTitle", "Add Employee");
        model.addAttribute("departmentLocked", authorizationService.isDepartmentScopedManager(authentication));
        return "employee-form";
    }

    @PreAuthorize("@authorizationService.canManageEmployees(authentication)")
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("employee") Employee emp, BindingResult bindingResult, Model model, Authentication authentication) {
        if (!authorizationService.canManageDepartment(authentication, emp.getDepartment())) {
            bindingResult.rejectValue("department", "department.denied", "You can only manage employees in your own department");
        }
        if (service.employeeIdExistsForOtherRecord(emp.getEmployeeId(), emp.getId())) {
            bindingResult.rejectValue("employeeId", "employeeId.duplicate", "Employee ID already exists");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", emp.getId() == null ? "Add Employee" : "Edit Employee");
            model.addAttribute("departmentLocked", authorizationService.isDepartmentScopedManager(authentication));
            return "employee-form";
        }
        service.save(emp);
        return "redirect:/employees";
    }

    @PreAuthorize("@authorizationService.canManageEmployees(authentication)")
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable String id, Authentication authentication) {
        Employee employee = service.getById(id);
        if (employee != null && !authorizationService.canManageDepartment(authentication, employee.getDepartment())) {
            return "redirect:/access-denied";
        }
        service.delete(id);
        return "redirect:/employees";
    }

    @PreAuthorize("@authorizationService.canManageEmployees(authentication)")
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable String id, Model model, Authentication authentication) {
        Employee employee = service.getById(id);
        if (employee == null) {
            return "redirect:/employees";
        }
        if (!authorizationService.canManageDepartment(authentication, employee.getDepartment())) {
            return "redirect:/access-denied";
        }
        model.addAttribute("employee", employee);
        model.addAttribute("formTitle", "Edit Employee");
        model.addAttribute("departmentLocked", authorizationService.isDepartmentScopedManager(authentication));
        return "employee-form";
    }
}
