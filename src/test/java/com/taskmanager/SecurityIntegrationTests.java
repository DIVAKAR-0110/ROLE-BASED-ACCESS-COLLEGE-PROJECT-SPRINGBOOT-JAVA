package com.taskmanager;

import com.taskmanager.config.SecurityConfig;
import com.taskmanager.controller.AuthController;
import com.taskmanager.controller.DepartmentController;
import com.taskmanager.controller.DashboardController;
import com.taskmanager.controller.EmployeeController;
import com.taskmanager.controller.RoleController;
import com.taskmanager.controller.StudentController;
import com.taskmanager.controller.UserController;
import com.taskmanager.model.AppRole;
import com.taskmanager.model.AppUser;
import com.taskmanager.model.Department;
import com.taskmanager.model.Employee;
import com.taskmanager.service.AuthorizationService;
import com.taskmanager.service.DepartmentService;
import com.taskmanager.service.EmployeeService;
import com.taskmanager.service.RoleService;
import com.taskmanager.service.StudentService;
import com.taskmanager.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthController.class, DashboardController.class, EmployeeController.class, UserController.class, RoleController.class, DepartmentController.class, StudentController.class})
@Import(SecurityConfig.class)
class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean(name = "employeeService")
    private EmployeeService employeeService;

    @MockBean(name = "studentService")
    private StudentService studentService;

    @MockBean(name = "userService")
    private UserService userService;

    @MockBean(name = "departmentService")
    private DepartmentService departmentService;

    @MockBean(name = "roleService")
    private RoleService roleService;

    @MockBean(name = "authorizationService")
    private AuthorizationService authorizationService;

    @MockBean(name = "userDetailsService")
    private UserDetailsService userDetailsService;

    @Test
    void unauthenticatedUserShouldBeRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void managerCanViewEmployeesButCannotOpenAdminPages() throws Exception {
        when(employeeService.getAll()).thenReturn(List.of(new Employee()));
        when(employeeService.getAllForUser(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(new Employee()));
        when(studentService.getAllForUser(org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
        when(departmentService.getAllDepartments()).thenReturn(List.of());
        when(authorizationService.canViewEmployees(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.canManageEmployees(org.mockito.ArgumentMatchers.any())).thenReturn(false);
        when(authorizationService.canViewStudents(org.mockito.ArgumentMatchers.any())).thenReturn(false);
        when(authorizationService.canManageStudents(org.mockito.ArgumentMatchers.any())).thenReturn(false);
        when(authorizationService.canManageUsers(org.mockito.ArgumentMatchers.any())).thenReturn(false);
        when(authorizationService.canManageRoles(org.mockito.ArgumentMatchers.any())).thenReturn(false);
        when(authorizationService.canManageDepartments(org.mockito.ArgumentMatchers.any())).thenReturn(false);
        when(authorizationService.isDepartmentScopedManager(org.mockito.ArgumentMatchers.any())).thenReturn(false);

        mockMvc.perform(get("/employees").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/employees/new").with(user("manager").roles("MANAGER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/users").with(user("manager").roles("MANAGER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/roles").with(user("manager").roles("MANAGER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/students").with(user("manager").roles("MANAGER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/departments").with(user("manager").roles("MANAGER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenUserManagementAndEmployeeForm() throws Exception {
        AppUser admin = new AppUser("admin", "encoded", "System Admin", "admin@college.local", "Administration", Set.of("ADMIN"));
        AppRole role = new AppRole();
        role.setName("ADMIN");
        Department department = new Department();
        department.setCode("CSE");
        department.setName("Computer Science and Engineering");

        when(userService.getAllUsers()).thenReturn(List.of(admin));
        when(userService.findByUsername(anyString())).thenReturn(Optional.of(admin));
        when(userService.countUsers()).thenReturn(4L);
        when(userService.countUsersByRole()).thenReturn(Map.of("ADMIN", 1L, "MANAGER", 1L, "EMPLOYEE", 1L, "STUDENT", 1L));
        when(employeeService.countEmployees()).thenReturn(3L);
        when(employeeService.getAllForUser(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(new Employee()));
        when(studentService.countStudents()).thenReturn(2L);
        when(studentService.getAllForUser(org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
        when(departmentService.countDepartments()).thenReturn(3L);
        when(departmentService.getAllDepartments()).thenReturn(List.of(department));
        when(roleService.getAllRoles()).thenReturn(List.of(role));
        when(authorizationService.canViewEmployees(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.canManageEmployees(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.canViewStudents(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.canManageStudents(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.canManageUsers(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.canManageRoles(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.canManageDepartments(org.mockito.ArgumentMatchers.any())).thenReturn(true);
        when(authorizationService.isDepartmentScopedManager(org.mockito.ArgumentMatchers.any())).thenReturn(false);
        when(authorizationService.getCurrentUser(org.mockito.ArgumentMatchers.any())).thenReturn(admin);

        mockMvc.perform(get("/users").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/employees/new").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/dashboard").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/roles").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/departments").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}
