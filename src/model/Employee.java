package model;

import java.time.LocalDateTime;

public class Employee {
    private int employeeId;
    private String name;
    private String email;
    private String phone;
    private String department;
    private String password;
    private LocalDateTime createdAt;

    // Default constructor
    public Employee() {}

    // Constructor without employeeId (for registration)
    public Employee(String name, String email, String phone, String department, String password) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.password = password;
    }

    // Full constructor
    public Employee(int employeeId, String name, String email, String phone,
                    String department, String password, LocalDateTime createdAt) {
        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.password = password;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeId=" + employeeId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", department='" + department + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}