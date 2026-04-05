package com.taskmanager.controller;

import com.taskmanager.dto.RoleForm;
import com.taskmanager.service.RoleService;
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
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PreAuthorize("@authorizationService.canManageRoles(authentication)")
    @GetMapping
    public String listRoles(Model model) {
        model.addAttribute("roles", roleService.getAllRoles());
        return "role-list";
    }

    @PreAuthorize("@authorizationService.canManageRoles(authentication)")
    @GetMapping("/new")
    public String newRole(Model model) {
        model.addAttribute("roleForm", new RoleForm());
        model.addAttribute("formTitle", "Create Role");
        return "role-form";
    }

    @PreAuthorize("@authorizationService.canManageRoles(authentication)")
    @GetMapping("/edit/{id}")
    public String editRole(@PathVariable String id, Model model) {
        return roleService.findById(id)
                .map(role -> {
                    model.addAttribute("roleForm", roleService.toForm(role));
                    model.addAttribute("formTitle", "Edit Role");
                    return "role-form";
                })
                .orElse("redirect:/roles");
    }

    @PreAuthorize("@authorizationService.canManageRoles(authentication)")
    @PostMapping("/save")
    public String saveRole(@Valid @ModelAttribute("roleForm") RoleForm roleForm, BindingResult bindingResult, Model model) {
        if (roleService.existsByNameForOtherRole(roleForm.getName(), roleForm.getId())) {
            bindingResult.rejectValue("name", "name.duplicate", "Role name already exists");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", roleForm.getId() == null || roleForm.getId().isBlank() ? "Create Role" : "Edit Role");
            return "role-form";
        }
        roleService.save(roleForm);
        return "redirect:/roles";
    }
}
