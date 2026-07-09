package service;

import dao.EmployeeDAO;
import model.Employee;

import java.util.List;

public class EmployeeService {
    private EmployeeDAO employeeDAO;

    public EmployeeService() {
        this.employeeDAO = new EmployeeDAO();
    }

    // Register employee
    public boolean registerEmployee(Employee employee) {
        // Validate email
        if (employeeDAO.isEmailExists(employee.getEmail())) {
            System.out.println("Email already exists!");
            return false;
        }

        // Validate input
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            System.out.println("Name cannot be empty!");
            return false;
        }

        if (employee.getPassword() == null || employee.getPassword().length() < 4) {
            System.out.println("Password must be at least 4 characters!");
            return false;
        }

        return employeeDAO.registerEmployee(employee);
    }

    // Login employee
    public Employee loginEmployee(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            System.out.println("Email cannot be empty!");
            return null;
        }

        if (password == null || password.trim().isEmpty()) {
            System.out.println("Password cannot be empty!");
            return null;
        }

        return employeeDAO.loginEmployee(email, password);
    }

    // Get employee by ID
    public Employee getEmployeeById(int employeeId) {
        return employeeDAO.getEmployeeById(employeeId);
    }

    // Get employee by email
    public Employee getEmployeeByEmail(String email) {
        return employeeDAO.getEmployeeByEmail(email);
    }

    // Update employee profile
    public boolean updateEmployee(Employee employee) {
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            System.out.println("Name cannot be empty!");
            return false;
        }

        return employeeDAO.updateEmployee(employee);
    }

    // Change password
    public boolean changePassword(int employeeId, String oldPassword, String newPassword) {
        Employee employee = employeeDAO.getEmployeeById(employeeId);

        if (employee == null) {
            System.out.println("Employee not found!");
            return false;
        }

        if (!employee.getPassword().equals(oldPassword)) {
            System.out.println("Old password is incorrect!");
            return false;
        }

        if (newPassword == null || newPassword.length() < 4) {
            System.out.println("New password must be at least 4 characters!");
            return false;
        }

        return employeeDAO.changePassword(employeeId, newPassword);
    }

    // Delete employee
    public boolean deleteEmployee(int employeeId) {
        if (employeeId <= 0) {
            System.out.println("Invalid employee ID!");
            return false;
        }

        return employeeDAO.deleteEmployee(employeeId);
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return employeeDAO.getAllEmployees();
    }

    // Search employees
    public List<Employee> searchEmployees(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Search keyword cannot be empty!");
            return new java.util.ArrayList<>();
        }

        return employeeDAO.searchEmployees(keyword);
    }

    // Check if email exists
    public boolean isEmailExists(String email) {
        return employeeDAO.isEmailExists(email);
    }
}