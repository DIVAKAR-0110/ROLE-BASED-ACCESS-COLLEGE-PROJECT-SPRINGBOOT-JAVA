package com.taskmanager.controller;

import com.taskmanager.model.Student;
import com.taskmanager.service.AuthorizationService;
import com.taskmanager.service.DepartmentService;
import com.taskmanager.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final DepartmentService departmentService;
    private final AuthorizationService authorizationService;

    public StudentController(StudentService studentService, DepartmentService departmentService, AuthorizationService authorizationService) {
        this.studentService = studentService;
        this.departmentService = departmentService;
        this.authorizationService = authorizationService;
    }

    @ModelAttribute("departments")
    public java.util.List<com.taskmanager.model.Department> departments() {
        return departmentService.getAllDepartments();
    }

    @PreAuthorize("@authorizationService.canViewStudents(authentication)")
    @GetMapping
    public String listStudents(Model model, Authentication authentication) {
        model.addAttribute("students", studentService.getAllForUser(authentication));
        model.addAttribute("canManageStudents", authorizationService.canManageStudents(authentication));
        model.addAttribute("departmentScoped", authorizationService.isDepartmentScopedManager(authentication));
        model.addAttribute("currentDepartment", authorizationService.getCurrentUser(authentication) == null
                ? ""
                : authorizationService.getCurrentUser(authentication).getDepartment());
        return "student-list";
    }

    @PreAuthorize("@authorizationService.canManageStudents(authentication)")
    @GetMapping("/new")
    public String newStudent(Model model, Authentication authentication) {
        Student student = new Student();
        if (authorizationService.isDepartmentScopedManager(authentication) && authorizationService.getCurrentUser(authentication) != null) {
            student.setDepartment(authorizationService.getCurrentUser(authentication).getDepartment());
        }
        model.addAttribute("student", student);
        model.addAttribute("formTitle", "Create Student");
        model.addAttribute("departmentLocked", authorizationService.isDepartmentScopedManager(authentication));
        return "student-form";
    }

    @PreAuthorize("@authorizationService.canManageStudents(authentication)")
    @GetMapping("/edit/{id}")
    public String editStudent(@PathVariable String id, Model model, Authentication authentication) {
        return studentService.getById(id)
                .map(student -> {
                    if (!authorizationService.canManageDepartment(authentication, student.getDepartment())) {
                        return "redirect:/access-denied";
                    }
                    model.addAttribute("student", student);
                    model.addAttribute("formTitle", "Edit Student");
                    model.addAttribute("departmentLocked", authorizationService.isDepartmentScopedManager(authentication));
                    return "student-form";
                })
                .orElse("redirect:/students");
    }

    @PreAuthorize("@authorizationService.canManageStudents(authentication)")
    @PostMapping("/save")
    public String saveStudent(@Valid @ModelAttribute("student") Student student, BindingResult bindingResult, Model model, Authentication authentication) {
        if (!authorizationService.canManageDepartment(authentication, student.getDepartment())) {
            bindingResult.rejectValue("department", "department.denied", "You can only manage students in your own department");
        }
        if (studentService.studentIdExistsForOtherStudent(student.getStudentId(), student.getId())) {
            bindingResult.rejectValue("studentId", "studentId.duplicate", "Student ID already exists");
        }
        if (studentService.rollNumberExistsForOtherStudent(student.getRollNumber(), student.getId())) {
            bindingResult.rejectValue("rollNumber", "rollNumber.duplicate", "Roll number already exists");
        }
        if (studentService.registerNumberExistsForOtherStudent(student.getRegisterNumber(), student.getId())) {
            bindingResult.rejectValue("registerNumber", "registerNumber.duplicate", "Register number already exists");
        }
        if (student.getUsername() != null && !student.getUsername().isBlank()
                && studentService.usernameExistsForOtherStudent(student.getUsername(), student.getId())) {
            bindingResult.rejectValue("username", "username.duplicate", "Username already exists");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", student.getId() == null || student.getId().isBlank() ? "Create Student" : "Edit Student");
            model.addAttribute("departmentLocked", authorizationService.isDepartmentScopedManager(authentication));
            return "student-form";
        }
        if (student.getCreatedBy() == null || student.getCreatedBy().isBlank()) {
            student.setCreatedBy(authentication.getName());
        }
        studentService.save(student);
        return "redirect:/students";
    }

    @PreAuthorize("@authorizationService.canManageStudents(authentication)")
    @PostMapping("/delete/{id}")
    public String deleteStudent(@PathVariable String id, Authentication authentication) {
        return studentService.getById(id)
                .map(student -> {
                    if (!authorizationService.canManageDepartment(authentication, student.getDepartment())) {
                        return "redirect:/access-denied";
                    }
                    studentService.delete(id);
                    return "redirect:/students";
                })
                .orElse("redirect:/students");
    }
}
