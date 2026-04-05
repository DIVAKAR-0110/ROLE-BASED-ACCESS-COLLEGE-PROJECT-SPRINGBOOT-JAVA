package com.taskmanager.model;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "roles")
public class AppRole {

    @Id
    private String id;

    @Indexed(unique = true)
    @NotBlank(message = "Role name is required")
    private String name;

    private String description;
    private boolean viewEmployees;
    private boolean manageEmployees;
    private boolean viewStudents;
    private boolean manageStudents;
    private boolean manageUsers;
    private boolean manageRoles;
    private boolean manageDepartments;
    private boolean departmentScoped;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isViewEmployees() {
        return viewEmployees;
    }

    public void setViewEmployees(boolean viewEmployees) {
        this.viewEmployees = viewEmployees;
    }

    public boolean isManageEmployees() {
        return manageEmployees;
    }

    public void setManageEmployees(boolean manageEmployees) {
        this.manageEmployees = manageEmployees;
    }

    public boolean isViewStudents() {
        return viewStudents;
    }

    public void setViewStudents(boolean viewStudents) {
        this.viewStudents = viewStudents;
    }

    public boolean isManageStudents() {
        return manageStudents;
    }

    public void setManageStudents(boolean manageStudents) {
        this.manageStudents = manageStudents;
    }

    public boolean isManageUsers() {
        return manageUsers;
    }

    public void setManageUsers(boolean manageUsers) {
        this.manageUsers = manageUsers;
    }

    public boolean isManageRoles() {
        return manageRoles;
    }

    public void setManageRoles(boolean manageRoles) {
        this.manageRoles = manageRoles;
    }

    public boolean isManageDepartments() {
        return manageDepartments;
    }

    public void setManageDepartments(boolean manageDepartments) {
        this.manageDepartments = manageDepartments;
    }

    public boolean isDepartmentScoped() {
        return departmentScoped;
    }

    public void setDepartmentScoped(boolean departmentScoped) {
        this.departmentScoped = departmentScoped;
    }
}
