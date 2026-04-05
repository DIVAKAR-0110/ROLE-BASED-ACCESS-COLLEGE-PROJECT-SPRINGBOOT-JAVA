package com.taskmanager.service;

import com.taskmanager.model.AppUser;
import com.taskmanager.model.Department;
import com.taskmanager.model.Student;
import com.taskmanager.repository.StudentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private static final String DEFAULT_PASSWORD = "password";

    private final StudentRepository studentRepository;
    private final DepartmentService departmentService;
    private final UserService userService;
    private final AuthorizationService authorizationService;

    public StudentService(
            StudentRepository studentRepository,
            DepartmentService departmentService,
            UserService userService,
            AuthorizationService authorizationService) {
        this.studentRepository = studentRepository;
        this.departmentService = departmentService;
        this.userService = userService;
        this.authorizationService = authorizationService;
    }

    public List<Student> getAllForUser(Authentication authentication) {
        List<Student> students = studentRepository.findAll()
                .stream()
                .map(this::applyAcademicProgress)
                .sorted(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        if (authorizationService.isDepartmentScopedManager(authentication)) {
            AppUser currentUser = authorizationService.getCurrentUser(authentication);
            String department = currentUser == null ? "" : currentUser.getDepartment();
            return students.stream()
                    .filter(student -> student.getDepartment() != null && student.getDepartment().equalsIgnoreCase(department))
                    .toList();
        }
        return students;
    }

    public Optional<Student> getById(String id) {
        return studentRepository.findById(id).map(this::applyAcademicProgress);
    }

    public Student save(Student student) {
        Instant now = Instant.now();
        Student existingStudent = null;
        if (student.getId() == null || student.getId().isBlank()) {
            student.setCreatedAt(now);
            if (student.getPassword() == null || student.getPassword().isBlank()) {
                student.setPassword(DEFAULT_PASSWORD);
            }
        } else {
            existingStudent = studentRepository.findById(student.getId()).orElse(null);
            if (existingStudent != null) {
                student.setCreatedAt(existingStudent.getCreatedAt());
                if (student.getPassword() == null || student.getPassword().isBlank()) {
                    student.setPassword(existingStudent.getPassword());
                }
            }
        }

        if (student.getUsername() == null || student.getUsername().isBlank()) {
            student.setUsername(student.getRegisterNumber().trim().toLowerCase());
        }
        departmentService.getByName(student.getDepartment())
                .ifPresent(department -> {
                    if (student.getCourse() == null || student.getCourse().isBlank()) {
                        student.setCourse(department.getCourse());
                    }
                });
        student.setRole(student.getRole() == null || student.getRole().isBlank() ? "STUDENT" : student.getRole().trim().toUpperCase());
        student.setStatus(student.getStatus() == null || student.getStatus().isBlank() ? "ACTIVE" : student.getStatus().trim().toUpperCase());
        student.setBatch(student.getBatch() == null || student.getBatch().isBlank()
                ? student.getAdmissionYear() + "-" + (student.getAdmissionYear() + resolveDurationYears(student.getDepartment()))
                : student.getBatch().trim());
        student.setUpdatedAt(now);

        Student savedStudent = studentRepository.save(applyAcademicProgress(student));
        if (existingStudent != null
                && existingStudent.getUsername() != null
                && !existingStudent.getUsername().equalsIgnoreCase(savedStudent.getUsername())) {
            userService.removeRoleOrDeleteUser(
                    existingStudent.getUsername(),
                    existingStudent.getRole() == null || existingStudent.getRole().isBlank() ? "STUDENT" : existingStudent.getRole());
        }
        userService.createOrUpdateStudentAccount(
                savedStudent.getUsername(),
                savedStudent.getName(),
                savedStudent.getEmail(),
                savedStudent.getDepartment(),
                savedStudent.getRole(),
                savedStudent.getPassword());
        return savedStudent;
    }

    public void delete(String id) {
        studentRepository.findById(id).ifPresent(student -> {
            if (student.getUsername() != null && !student.getUsername().isBlank()) {
                userService.removeRoleOrDeleteUser(student.getUsername(), student.getRole() == null || student.getRole().isBlank() ? "STUDENT" : student.getRole());
            }
            studentRepository.deleteById(id);
        });
    }

    public long countStudents() {
        return studentRepository.count();
    }

    public long countStudentsByDepartment(String department) {
        return studentRepository.countByDepartmentIgnoreCase(department);
    }

    public boolean studentIdExistsForOtherStudent(String studentId, String currentId) {
        if (studentId == null || studentId.isBlank()) {
            return false;
        }
        return studentRepository.findByStudentId(studentId)
                .map(student -> currentId == null || !student.getId().equals(currentId))
                .orElse(false);
    }

    public boolean rollNumberExistsForOtherStudent(String rollNumber, String currentId) {
        if (rollNumber == null || rollNumber.isBlank()) {
            return false;
        }
        return studentRepository.findByRollNumber(rollNumber)
                .map(student -> currentId == null || !student.getId().equals(currentId))
                .orElse(false);
    }

    public boolean registerNumberExistsForOtherStudent(String registerNumber, String currentId) {
        if (registerNumber == null || registerNumber.isBlank()) {
            return false;
        }
        return studentRepository.findByRegisterNumber(registerNumber)
                .map(student -> currentId == null || !student.getId().equals(currentId))
                .orElse(false);
    }

    public boolean usernameExistsForOtherStudent(String username, String currentId) {
        if (username == null || username.isBlank()) {
            return false;
        }
        return studentRepository.findByUsername(username)
                .map(student -> currentId == null || !student.getId().equals(currentId))
                .orElse(false);
    }

    private Student applyAcademicProgress(Student student) {
        int durationYears = resolveDurationYears(student.getDepartment());
        int maxSemesters = Math.max(2, durationYears * 2);
        LocalDate academicStart = LocalDate.of(student.getAdmissionYear(), 6, 1);
        LocalDate now = LocalDate.now();
        int monthsBetween = Period.between(academicStart, now).getYears() * 12 + Period.between(academicStart, now).getMonths();
        int computedSemester = Math.max(1, Math.min(maxSemesters, (monthsBetween / 6) + 1));
        int computedYear = Math.max(1, Math.min(durationYears, ((computedSemester - 1) / 2) + 1));
        student.setSemester(computedSemester);
        student.setYear(computedYear);
        return student;
    }

    private int resolveDurationYears(String departmentName) {
        return departmentService.getByName(departmentName)
                .map(Department::getStudyDurationYears)
                .orElse(4);
    }
}
