package com.taskmanager.controller;

import com.taskmanager.dto.UserForm;
import com.taskmanager.service.RoleService;
import com.taskmanager.service.UserService;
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

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final RoleService roleService;
    private final DepartmentService departmentService;

    public UserController(UserService userService, RoleService roleService, DepartmentService departmentService) {
        this.userService = userService;
        this.roleService = roleService;
        this.departmentService = departmentService;
    }

    @ModelAttribute("allRoles")
    public java.util.List<com.taskmanager.model.AppRole> allRoles() {
        return roleService.getAllRoles();
    }

    @ModelAttribute("departments")
    public java.util.List<com.taskmanager.model.Department> departments() {
        return departmentService.getAllDepartments();
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "user-list";
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    @GetMapping("/new")
    public String newUser(Model model) {
        UserForm form = new UserForm();
        form.getRoles().add("EMPLOYEE");
        model.addAttribute("userForm", form);
        model.addAttribute("formTitle", "Create User");
        model.addAttribute("passwordRequired", false);
        model.addAttribute("defaultPassword", "password");
        return "user-form";
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable String id, Model model) {
        return userService.getById(id)
                .map(user -> {
                    model.addAttribute("userForm", userService.toForm(user));
                    model.addAttribute("formTitle", "Edit User");
                    model.addAttribute("passwordRequired", false);
                    model.addAttribute("defaultPassword", "password");
                    return "user-form";
                })
                .orElse("redirect:/users");
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    @PostMapping("/save")
    public String saveUser(@Valid @ModelAttribute("userForm") UserForm userForm, BindingResult bindingResult, Model model) {
        validateForm(userForm, bindingResult);
        if (userService.usernameExistsForOtherUser(userForm.getUsername(), userForm.getId())) {
            bindingResult.rejectValue("username", "username.duplicate", "Username already exists");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", userForm.getId() == null || userForm.getId().isBlank() ? "Create User" : "Edit User");
            model.addAttribute("passwordRequired", false);
            model.addAttribute("defaultPassword", "password");
            return "user-form";
        }

        userService.saveUser(userForm);
        return "redirect:/users";
    }

    @PreAuthorize("@authorizationService.canManageUsers(authentication)")
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return "redirect:/users";
    }

    private void validateForm(UserForm userForm, BindingResult bindingResult) {
        if (userForm.getRoles() == null || userForm.getRoles().isEmpty()) {
            bindingResult.rejectValue("roles", "roles.empty", "Select at least one role");
        }

        boolean requiresDepartment = userForm.getRoles().stream()
                .map(roleService::findByName)
                .filter(optionalRole -> optionalRole.isPresent())
                .map(optionalRole -> optionalRole.get())
                .anyMatch(role -> role.isDepartmentScoped());
        if (requiresDepartment && (userForm.getDepartment() == null || userForm.getDepartment().isBlank())) {
            bindingResult.rejectValue("department", "department.required", "Department is required for department-scoped roles");
        }

        if (userForm.getPassword() != null && !userForm.getPassword().isBlank() && userForm.getPassword().length() < 6) {
            bindingResult.rejectValue("password", "password.short", "Password must contain at least 6 characters");
        }

        String password = userForm.getPassword() == null ? "" : userForm.getPassword();
        String confirmPassword = userForm.getConfirmPassword() == null ? "" : userForm.getConfirmPassword();
        if (!password.equals(confirmPassword)) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Password and confirm password must match");
        }
    }
}
