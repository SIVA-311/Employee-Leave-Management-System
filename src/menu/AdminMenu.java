package menu;

import model.Employee;
import model.LeaveRequest;
import service.EmployeeService;
import service.LeaveService;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private EmployeeService employeeService;
    private LeaveService leaveService;
    private Scanner scanner;

    public AdminMenu() {
        this.employeeService = new EmployeeService();
        this.leaveService = new LeaveService();
        this.scanner = new Scanner(System.in);
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n==========================================");
            System.out.println("      ADMIN DASHBOARD");
            System.out.println("==========================================");
            System.out.println("1. View All Employees");
            System.out.println("2. Search Employee");
            System.out.println("3. Delete Employee");
            System.out.println("4. View All Leave Requests");
            System.out.println("5. View Pending Leave Requests");
            System.out.println("6. Approve Leave");
            System.out.println("7. Reject Leave");
            System.out.println("8. Generate Report");
            System.out.println("9. Logout");
            System.out.println("==========================================");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    viewAllEmployees();
                    break;
                case 2:
                    searchEmployee();
                    break;
                case 3:
                    deleteEmployee();
                    break;
                case 4:
                    viewAllLeaveRequests();
                    break;
                case 5:
                    viewPendingLeaveRequests();
                    break;
                case 6:
                    approveLeave();
                    break;
                case 7:
                    rejectLeave();
                    break;
                case 8:
                    generateReport();
                    break;
                case 9:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private void viewAllEmployees() {
        System.out.println("\n--- All Employees ---");

        List<Employee> employees = employeeService.getAllEmployees();

        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }

        System.out.println("+------------+------------------+---------------------------+----------+-----------------+");
        System.out.println("| Employee ID| Name             | Email                     | Phone    | Department      |");
        System.out.println("+------------+------------------+---------------------------+----------+-----------------+");

        for (Employee emp : employees) {
            System.out.printf("| %-10d | %-16s | %-25s | %-8s | %-15s |\n",
                    emp.getEmployeeId(),
                    emp.getName().length() > 16 ? emp.getName().substring(0, 13) + "..." : emp.getName(),
                    emp.getEmail().length() > 25 ? emp.getEmail().substring(0, 22) + "..." : emp.getEmail(),
                    emp.getPhone(),
                    emp.getDepartment()
            );
        }

        System.out.println("+------------+------------------+---------------------------+----------+-----------------+");
        System.out.println("Total Employees: " + employees.size());
    }

    private void searchEmployee() {
        System.out.println("\n--- Search Employee ---");

        System.out.print("Enter name, email, or department to search: ");
        String keyword = scanner.nextLine();

        List<Employee> employees = employeeService.searchEmployees(keyword);

        if (employees.isEmpty()) {
            System.out.println("No employees found matching '" + keyword + "'");
            return;
        }

        System.out.println("\nSearch Results (" + employees.size() + " found):");
        System.out.println("+------------+------------------+---------------------------+----------+-----------------+");
        System.out.println("| Employee ID| Name             | Email                     | Phone    | Department      |");
        System.out.println("+------------+------------------+---------------------------+----------+-----------------+");

        for (Employee emp : employees) {
            System.out.printf("| %-10d | %-16s | %-25s | %-8s | %-15s |\n",
                    emp.getEmployeeId(),
                    emp.getName().length() > 16 ? emp.getName().substring(0, 13) + "..." : emp.getName(),
                    emp.getEmail().length() > 25 ? emp.getEmail().substring(0, 22) + "..." : emp.getEmail(),
                    emp.getPhone(),
                    emp.getDepartment()
            );
        }

        System.out.println("+------------+------------------+---------------------------+----------+-----------------+");
    }

    private void deleteEmployee() {
        System.out.println("\n--- Delete Employee ---");

        viewAllEmployees();

        System.out.print("Enter Employee ID to delete (0 to cancel): ");
        int employeeId = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (employeeId == 0) {
            return;
        }

        // Prevent admin from deleting themselves
        if (employeeId == 1) {
            System.out.println("❌ Cannot delete admin account!");
            return;
        }

        Employee employee = employeeService.getEmployeeById(employeeId);
        if (employee == null) {
            System.out.println("❌ Employee not found!");
            return;
        }

        System.out.print("Are you sure you want to delete " + employee.getName() + "? (y/n): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            if (employeeService.deleteEmployee(employeeId)) {
                System.out.println("✅ Employee deleted successfully!");
            } else {
                System.out.println("❌ Failed to delete employee.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private void viewAllLeaveRequests() {
        System.out.println("\n--- All Leave Requests ---");

        List<LeaveRequest> leaveRequests = leaveService.getAllLeaveRequests();

        if (leaveRequests.isEmpty()) {
            System.out.println("No leave requests found.");
            return;
        }

        displayLeaveRequests(leaveRequests);
    }

    private void viewPendingLeaveRequests() {
        System.out.println("\n--- Pending Leave Requests ---");

        List<LeaveRequest> pendingRequests = leaveService.getPendingLeaveRequests();

        if (pendingRequests.isEmpty()) {
            System.out.println("No pending leave requests.");
            return;
        }

        displayLeaveRequests(pendingRequests);
    }

    private void approveLeave() {
        System.out.println("\n--- Approve Leave ---");

        List<LeaveRequest> pendingRequests = leaveService.getPendingLeaveRequests();

        if (pendingRequests.isEmpty()) {
            System.out.println("No pending leave requests to approve.");
            return;
        }

        displayLeaveRequests(pendingRequests);

        System.out.print("Enter Leave ID to approve (0 to cancel): ");
        int leaveId = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (leaveId == 0) {
            return;
        }

        if (leaveService.approveLeave(leaveId)) {
            System.out.println("✅ Leave request approved successfully!");
        } else {
            System.out.println("❌ Failed to approve leave request.");
        }
    }

    private void rejectLeave() {
        System.out.println("\n--- Reject Leave ---");

        List<LeaveRequest> pendingRequests = leaveService.getPendingLeaveRequests();

        if (pendingRequests.isEmpty()) {
            System.out.println("No pending leave requests to reject.");
            return;
        }

        displayLeaveRequests(pendingRequests);

        System.out.print("Enter Leave ID to reject (0 to cancel): ");
        int leaveId = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (leaveId == 0) {
            return;
        }

        if (leaveService.rejectLeave(leaveId)) {
            System.out.println("✅ Leave request rejected successfully!");
        } else {
            System.out.println("❌ Failed to reject leave request.");
        }
    }

    private void generateReport() {
        System.out.println("\n--- Leave Report ---");

        List<LeaveRequest> allRequests = leaveService.getAllLeaveRequests();
        List<LeaveRequest> pendingRequests = leaveService.getPendingLeaveRequests();
        List<Employee> employees = employeeService.getAllEmployees();

        long approvedCount = allRequests.stream()
                .filter(r -> r.getStatus().equals("Approved"))
                .count();
        long rejectedCount = allRequests.stream()
                .filter(r -> r.getStatus().equals("Rejected"))
                .count();

        System.out.println("==================================================");
        System.out.println("              LEAVE MANAGEMENT REPORT");
        System.out.println("==================================================");
        System.out.println("Total Employees: " + employees.size());
        System.out.println("Total Leave Requests: " + allRequests.size());
        System.out.println("Pending Requests: " + pendingRequests.size());
        System.out.println("Approved Requests: " + approvedCount);
        System.out.println("Rejected Requests: " + rejectedCount);
        System.out.println("==================================================");

        // Show leave breakdown by type
        System.out.println("\nLeave Type Breakdown:");
        String[] leaveTypes = {"Casual Leave", "Sick Leave", "Emergency Leave"};
        for (String type : leaveTypes) {
            long count = allRequests.stream()
                    .filter(r -> r.getLeaveType().equals(type))
                    .count();
            System.out.printf("  %s: %d\n", type, count);
        }

        System.out.println("\n==================================================");
    }

    private void displayLeaveRequests(List<LeaveRequest> leaveRequests) {
        System.out.println("+----------+------------+------------------+------------+------------+-------------------------+------------+");
        System.out.println("| Leave ID | Employee ID| Type             | Start Date | End Date   | Reason                  | Status     |");
        System.out.println("+----------+------------+------------------+------------+------------+-------------------------+------------+");

        for (LeaveRequest request : leaveRequests) {
            Employee employee = employeeService.getEmployeeById(request.getEmployeeId());
            String employeeName = employee != null ? employee.getName() : "Unknown";

            System.out.printf("| %-8d | %-10s | %-16s | %-10s | %-10s | %-23s | %-10s |\n",
                    request.getLeaveId(),
                    request.getEmployeeId() + " (" + employeeName + ")",
                    request.getLeaveType(),
                    request.getStartDate(),
                    request.getEndDate(),
                    request.getReason().length() > 23 ? request.getReason().substring(0, 20) + "..." : request.getReason(),
                    request.getStatus()
            );
        }

        System.out.println("+----------+------------+------------------+------------+------------+-------------------------+------------+");
    }
}