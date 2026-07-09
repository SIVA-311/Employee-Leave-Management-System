import menu.AdminMenu;
import menu.EmployeeMenu;
import model.Employee;
import service.EmployeeService;
import util.DBConnection;

import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static EmployeeService employeeService = new EmployeeService();
    private static boolean dbConnected = false;

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  EMPLOYEE LEAVE MANAGEMENT SYSTEM");
        System.out.println("==========================================");
        System.out.println("  A Java JDBC Console Application");
        System.out.println("==========================================");

        // Ask for MySQL password
        setupDatabase();

        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Employee Login");
            System.out.println("2. Employee Register");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.println("==========================================");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    employeeLogin();
                    break;
                case 2:
                    employeeRegister();
                    break;
                case 3:
                    adminLogin();
                    break;
                case 4:
                    System.out.println("Thank you for using Employee Leave Management System!");
                    System.out.println("Exiting...");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void setupDatabase() {
        System.out.println("\n--- Database Connection ---");

        while (!dbConnected) {
            System.out.print("Enter your MySQL password: ");
            String mysqlPassword = scanner.nextLine();

            // Set the password globally
            DBConnection.setPassword(mysqlPassword);

            // Test the connection
            try {
                java.sql.Connection conn = DBConnection.getConnection();
                System.out.println("✅ Database ready!\n");
                dbConnected = true;
            } catch (Exception e) {
                System.out.println("❌ Failed to connect! Please check your password and try again.\n");
                // Reset connection for next attempt
                DBConnection.closeConnection();
            }
        }
    }

    private static void employeeLogin() {
        System.out.println("\n--- Employee Login ---");

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        Employee employee = employeeService.loginEmployee(email, password);

        if (employee != null) {
            System.out.println("✅ Login successful! Welcome, " + employee.getName() + "!");
            EmployeeMenu employeeMenu = new EmployeeMenu(employee);
            employeeMenu.showMenu();
        } else {
            System.out.println("❌ Invalid email or password. Please try again.");
        }
    }

    private static void employeeRegister() {
        System.out.println("\n--- Employee Registration ---");

        System.out.print("Full Name: ");
        String name = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        System.out.print("Department: ");
        String department = scanner.nextLine();

        System.out.print("Password (min 4 characters): ");
        String password = scanner.nextLine();

        System.out.print("Confirm Password: ");
        String confirmPassword = scanner.nextLine();

        if (!password.equals(confirmPassword)) {
            System.out.println("❌ Passwords do not match!");
            return;
        }

        Employee employee = new Employee(name, email, phone, department, password);

        if (employeeService.registerEmployee(employee)) {
            System.out.println("✅ Registration successful! You can now login.");
        } else {
            System.out.println("❌ Registration failed. Please try again.");
        }
    }

    private static void adminLogin() {
        System.out.println("\n--- Admin Login ---");

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        // Fixed admin credentials (for demo purposes)
        if (email.equals("admin@company.com") && password.equals("admin123")) {
            System.out.println("✅ Admin login successful!");
            AdminMenu adminMenu = new AdminMenu();
            adminMenu.showMenu();
        } else {
            System.out.println("❌ Invalid admin credentials.");
        }
    }
}