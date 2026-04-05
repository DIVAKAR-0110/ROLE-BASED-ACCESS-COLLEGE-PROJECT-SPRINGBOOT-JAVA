package com.taskmanager.dto;

import com.taskmanager.model.Department;

public class DepartmentInsight {

    private final Department department;
    private final long employeeCount;
    private final long studentCount;
    private final long userCount;
    private final long managerCount;

    public DepartmentInsight(
            Department department,
            long employeeCount,
            long studentCount,
            long userCount,
            long managerCount) {
        this.department = department;
        this.employeeCount = employeeCount;
        this.studentCount = studentCount;
        this.userCount = userCount;
        this.managerCount = managerCount;
    }

    public Department getDepartment() {
        return department;
    }

    public long getEmployeeCount() {
        return employeeCount;
    }

    public long getStudentCount() {
        return studentCount;
    }

    public long getUserCount() {
        return userCount;
    }

    public long getManagerCount() {
        return managerCount;
    }
}
