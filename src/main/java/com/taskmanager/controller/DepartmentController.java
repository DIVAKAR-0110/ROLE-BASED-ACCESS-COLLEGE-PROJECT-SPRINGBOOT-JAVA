package com.taskmanager.controller;

import com.taskmanager.model.Department;
import com.taskmanager.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    @GetMapping
    public String listDepartments(Model model) {
        model.addAttribute("departmentInsights", departmentService.getDepartmentInsights());
        return "department-list";
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    @GetMapping("/new")
    public String newDepartment(Model model) {
        model.addAttribute("department", new Department());
        model.addAttribute("formTitle", "Create Department");
        return "department-form";
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    @GetMapping("/edit/{id}")
    public String editDepartment(@PathVariable String id, Model model) {
        return departmentService.getById(id)
                .map(department -> {
                    model.addAttribute("department", department);
                    model.addAttribute("formTitle", "Edit Department");
                    return "department-form";
                })
                .orElse("redirect:/departments");
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    @PostMapping("/save")
    public String saveDepartment(@Valid @ModelAttribute("department") Department department, BindingResult bindingResult, Model model) {
        if (departmentService.codeExistsForOtherDepartment(department.getCode(), department.getId())) {
            bindingResult.rejectValue("code", "code.duplicate", "Department code already exists");
        }
        if (departmentService.nameExistsForOtherDepartment(department.getName(), department.getId())) {
            bindingResult.rejectValue("name", "name.duplicate", "Department name already exists");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", department.getId() == null || department.getId().isBlank() ? "Create Department" : "Edit Department");
            return "department-form";
        }
        departmentService.save(department);
        return "redirect:/departments";
    }

    @PreAuthorize("@authorizationService.canManageDepartments(authentication)")
    @PostMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable String id, RedirectAttributes redirectAttributes) {
        if (!departmentService.canDeleteDepartment(id)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Department cannot be deleted while users, employees, or students are still assigned to it.");
            return "redirect:/departments";
        }
        departmentService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Department deleted successfully.");
        return "redirect:/departments";
    }
}
