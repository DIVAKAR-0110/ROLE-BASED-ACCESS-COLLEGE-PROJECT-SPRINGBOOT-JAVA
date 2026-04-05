package com.taskmanager.config;

import com.taskmanager.model.AppUser;
import com.taskmanager.model.AppRole;
import com.taskmanager.model.Department;
import com.taskmanager.model.Employee;
import com.taskmanager.model.Student;
import com.taskmanager.repository.DepartmentRepository;
import com.taskmanager.repository.EmployeeRepository;
import com.taskmanager.repository.RoleRepository;
import com.taskmanager.repository.StudentRepository;
import com.taskmanager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            RoleRepository roleRepository,
            DepartmentRepository departmentRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.roleRepository = roleRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedRoles();
        seedDepartments();
        seedUsers();
        seedEmployees();
        seedStudents();
    }

    private void seedRoles() {
        createRoleIfMissing("ADMIN", "Primary administrator", true, true, true, true, true, true, true, false);
        createRoleIfMissing("MANAGER", "Can view employees and students", true, false, true, false, false, false, false, false);
        createRoleIfMissing("EMPLOYEE", "Basic authenticated user", false, false, false, false, false, false, false, false);
        createRoleIfMissing("STUDENT", "Student portal account", false, false, false, false, false, false, false, false);
        createRoleIfMissing("SECONDARY_ADMIN", "Department level manager", true, true, true, true, false, false, false, true);
    }

    private void createRoleIfMissing(
            String name,
            String description,
            boolean viewEmployees,
            boolean manageEmployees,
            boolean viewStudents,
            boolean manageStudents,
            boolean manageUsers,
            boolean manageRoles,
            boolean manageDepartments,
            boolean departmentScoped) {
        if (roleRepository.findByName(name).isPresent()) {
            return;
        }
        AppRole role = new AppRole();
        role.setName(name);
        role.setDescription(description);
        role.setViewEmployees(viewEmployees);
        role.setManageEmployees(manageEmployees);
        role.setViewStudents(viewStudents);
        role.setManageStudents(manageStudents);
        role.setManageUsers(manageUsers);
        role.setManageRoles(manageRoles);
        role.setManageDepartments(manageDepartments);
        role.setDepartmentScoped(departmentScoped);
        roleRepository.save(role);
    }

    private void seedDepartments() {
        createDepartmentIfMissing("CSE", "Computer Science and Engineering", "B.E. Computer Science and Engineering", 4, "Dr. Nandhini", "Core computing, software engineering, and AI systems.");
        createDepartmentIfMissing("ECE", "Electronics and Communication Engineering", "B.E. Electronics and Communication Engineering", 4, "Dr. Prakash", "Electronics, embedded systems, and communication networks.");
        createDepartmentIfMissing("MECH", "Mechanical Engineering", "B.E. Mechanical Engineering", 4, "Dr. Kumar", "Manufacturing, design, and thermal engineering.");
    }

    private void createDepartmentIfMissing(
            String code,
            String name,
            String course,
            int studyDurationYears,
            String hodName,
            String description) {
        if (departmentRepository.findByCode(code).isPresent()) {
            return;
        }
        Department department = new Department();
        department.setCode(code);
        department.setName(name);
        department.setCourse(course);
        department.setStudyDurationYears(studyDurationYears);
        department.setHodName(hodName);
        department.setDescription(description);
        department.setCreatedAt(java.time.Instant.now());
        department.setUpdatedAt(java.time.Instant.now());
        departmentRepository.save(department);
    }

    private void seedUsers() {
        createUserIfMissing("admin", "admin123", "System Admin", "admin@college.local", "Administration", Set.of("ADMIN"));
        createUserIfMissing("manager", "manager123", "Department Manager", "manager@college.local", "Computer Science and Engineering", Set.of("MANAGER"));
        createUserIfMissing("employee", "employee123", "College Employee", "employee@college.local", "Mechanical Engineering", Set.of("EMPLOYEE"));
        createUserIfMissing("secondaryadmin", "password", "Secondary Admin", "secondaryadmin@college.local", "Computer Science and Engineering", Set.of("SECONDARY_ADMIN"));
    }

    private void createUserIfMissing(String username, String password, String fullName, String email, String department, Set<String> roles) {
        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }
        AppUser user = new AppUser(username, passwordEncoder.encode(password), fullName, email, department, roles);
        userRepository.save(user);
    }

    private void seedEmployees() {
        if (employeeRepository.count() > 0) {
            return;
        }

        employeeRepository.save(buildEmployee("Anita Roy", "EMP101", "Computer Science and Engineering", "TEACHING", "anita.roy@college.local", "9876543210"));
        employeeRepository.save(buildEmployee("Rahul Das", "EMP102", "Electronics and Communication Engineering", "NON_TEACHING", "rahul.das@college.local", "9123456780"));
        employeeRepository.save(buildEmployee("Meena Paul", "EMP103", "Mechanical Engineering", "NON_TEACHING", "meena.paul@college.local", "9988776655"));
    }

    private void seedStudents() {
        if (studentRepository.count() > 0) {
            return;
        }
        Student studentOne = buildStudent("STU1001", "22CSE001", "REG22001", "Aarav Raman", "Male", "O+", "Indian", "aarav.raman@cit.edu.in", "9876543211", "12, Airport Road", "Coimbatore", "Tamil Nadu", "641014", "Computer Science and Engineering", "B.E. Computer Science and Engineering", "A", 2022, "Raman", "Lakshmi", "9123456789", "parent1@cit.edu.in", "aarav.raman");
        Student studentTwo = buildStudent("STU1002", "23ECE012", "REG23012", "Nivetha S", "Female", "A+", "Indian", "nivetha.s@cit.edu.in", "9876543212", "45, Avinashi Road", "Coimbatore", "Tamil Nadu", "641018", "Electronics and Communication Engineering", "B.E. Electronics and Communication Engineering", "B", 2023, "Sivakumar", "Vijaya", "9234567890", "parent2@cit.edu.in", "nivetha.s");
        studentRepository.save(studentOne);
        studentRepository.save(studentTwo);
        createUserIfMissing(studentOne.getUsername(), "password", studentOne.getName(), studentOne.getEmail(), studentOne.getDepartment(), Set.of("STUDENT"));
        createUserIfMissing(studentTwo.getUsername(), "password", studentTwo.getName(), studentTwo.getEmail(), studentTwo.getDepartment(), Set.of("STUDENT"));
    }

    private Student buildStudent(
            String studentId,
            String rollNumber,
            String registerNumber,
            String name,
            String gender,
            String bloodGroup,
            String nationality,
            String email,
            String phone,
            String address,
            String city,
            String state,
            String pincode,
            String department,
            String course,
            String section,
            int admissionYear,
            String fatherName,
            String motherName,
            String parentPhone,
            String parentEmail,
            String username) {
        Student student = new Student();
        student.setStudentId(studentId);
        student.setRollNumber(rollNumber);
        student.setRegisterNumber(registerNumber);
        student.setName(name);
        student.setGender(gender);
        student.setDob(LocalDate.of(admissionYear - 18, 8, 15));
        student.setBloodGroup(bloodGroup);
        student.setNationality(nationality);
        student.setEmail(email);
        student.setPhone(phone);
        student.setAddress(address);
        student.setCity(city);
        student.setState(state);
        student.setPincode(pincode);
        student.setDepartment(department);
        student.setCourse(course);
        student.setSection(section);
        student.setAdmissionYear(admissionYear);
        student.setFatherName(fatherName);
        student.setMotherName(motherName);
        student.setParentPhone(parentPhone);
        student.setParentEmail(parentEmail);
        student.setUsername(username);
        student.setPassword("password");
        student.setRole("STUDENT");
        student.setStatus("ACTIVE");
        student.setCreatedBy("system");
        student.setCreatedAt(java.time.Instant.now());
        student.setUpdatedAt(java.time.Instant.now());
        student.setBatch(admissionYear + "-" + (admissionYear + 4));
        return student;
    }

    private Employee buildEmployee(
            String name,
            String employeeId,
            String department,
            String type,
            String email,
            String phone) {
        Employee employee = new Employee();
        employee.setName(name);
        employee.setEmployeeId(employeeId);
        employee.setDepartment(department);
        employee.setType(type);
        employee.setEmail(email);
        employee.setPhone(phone);
        return employee;
    }
}
