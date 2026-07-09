package menu;

import model.Employee;
import model.LeaveRequest;
import service.EmployeeService;
import service.LeaveService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class EmployeeMenu {
    private EmployeeService employeeService;
    private LeaveService leaveService;
    private Scanner scanner;
    private Employee loggedInEmployee;

    public EmployeeMenu(Employee loggedInEmployee) {
        this.employeeService = new EmployeeService();
        this.leaveService = new LeaveService();
        this.scanner = new Scanner(System.in);
        this.loggedInEmployee = loggedInEmployee;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n==========================================");
            System.out.println("      EMPLOYEE DASHBOARD");
            System.out.println("==========================================");
            System.out.println("Welcome, " + loggedInEmployee.getName() + "!");
            System.out.println("==========================================");
            System.out.println("1. Apply for Leave");
            System.out.println("2. View My Leave History");
            System.out.println("3. Cancel Pending Leave");
            System.out.println("4. Update Profile");
            System.out.println("5. Change Password");
            System.out.println("6. View My Profile");
            System.out.println("7. Logout");
            System.out.println("==========================================");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    applyLeave();
                    break;
                case 2:
                    viewLeaveHistory();
                    break;
                case 3:
                    cancelLeave();
                    break;
                case 4:
                    updateProfile();
                    break;
                case 5:
                    changePassword();
                    break;
                case 6:
                    viewProfile();
                    break;
                case 7:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private void applyLeave() {
        System.out.println("\n--- Apply for Leave ---");

        System.out.print("Leave Type (Casual Leave/Sick Leave/Emergency Leave): ");
        String leaveType = scanner.nextLine();

        System.out.print("Start Date (YYYY-MM-DD): ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine());

        System.out.print("End Date (YYYY-MM-DD): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine());

        System.out.print("Reason: ");
        String reason = scanner.nextLine();

        LeaveRequest leaveRequest = new LeaveRequest(
                loggedInEmployee.getEmployeeId(),
                leaveType,
                startDate,
                endDate,
                reason
        );

        if (leaveService.applyLeave(leaveRequest)) {
            System.out.println("✅ Leave application submitted successfully!");
        } else {
            System.out.println("❌ Failed to apply for leave. Please try again.");
        }
    }

    private void viewLeaveHistory() {
        System.out.println("\n--- My Leave History ---");

        List<LeaveRequest> leaveRequests = leaveService.getLeaveRequestsByEmployeeId(
                loggedInEmployee.getEmployeeId()
        );

        if (leaveRequests.isEmpty()) {
            System.out.println("No leave requests found.");
            return;
        }

        System.out.println("+----------+------------------+------------+------------+-------------------------+------------+");
        System.out.println("| Leave ID | Type             | Start Date | End Date   | Reason                  | Status     |");
        System.out.println("+----------+------------------+------------+------------+-------------------------+------------+");

        for (LeaveRequest request : leaveRequests) {
            System.out.printf("| %-8d | %-16s | %-10s | %-10s | %-23s | %-10s |\n",
                    request.getLeaveId(),
                    request.getLeaveType(),
                    request.getStartDate(),
                    request.getEndDate(),
                    request.getReason().length() > 23 ? request.getReason().substring(0, 20) + "..." : request.getReason(),
                    request.getStatus()
            );
        }

        System.out.println("+----------+------------------+------------+------------+-------------------------+------------+");
    }

    private void cancelLeave() {
        System.out.println("\n--- Cancel Pending Leave ---");

        // Show only pending leave requests
        List<LeaveRequest> pendingRequests = leaveService.getLeaveRequestsByEmployeeId(
                        loggedInEmployee.getEmployeeId()
                ).stream()
                .filter(request -> request.getStatus().equals("Pending"))
                .toList();

        if (pendingRequests.isEmpty()) {
            System.out.println("No pending leave requests to cancel.");
            return;
        }

        System.out.println("Your pending leave requests:");
        for (LeaveRequest request : pendingRequests) {
            System.out.printf("ID: %d, Type: %s, Start: %s, End: %s\n",
                    request.getLeaveId(),
                    request.getLeaveType(),
                    request.getStartDate(),
                    request.getEndDate()
            );
        }

        System.out.print("Enter Leave ID to cancel (0 to cancel): ");
        int leaveId = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (leaveId == 0) {
            return;
        }

        if (leaveService.cancelLeaveRequest(leaveId, loggedInEmployee.getEmployeeId())) {
            System.out.println("✅ Leave request cancelled successfully!");
        } else {
            System.out.println("❌ Failed to cancel leave request.");
        }
    }

    private void updateProfile() {
        System.out.println("\n--- Update Profile ---");
        System.out.println("Leave fields blank to keep current value");

        System.out.print("Name (" + loggedInEmployee.getName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) {
            loggedInEmployee.setName(name);
        }

        System.out.print("Phone (" + loggedInEmployee.getPhone() + "): ");
        String phone = scanner.nextLine();
        if (!phone.isEmpty()) {
            loggedInEmployee.setPhone(phone);
        }

        System.out.print("Department (" + loggedInEmployee.getDepartment() + "): ");
        String department = scanner.nextLine();
        if (!department.isEmpty()) {
            loggedInEmployee.setDepartment(department);
        }

        if (employeeService.updateEmployee(loggedInEmployee)) {
            System.out.println("✅ Profile updated successfully!");
        } else {
            System.out.println("❌ Failed to update profile.");
        }
    }

    private void changePassword() {
        System.out.println("\n--- Change Password ---");

        System.out.print("Current Password: ");
        String oldPassword = scanner.nextLine();

        System.out.print("New Password: ");
        String newPassword = scanner.nextLine();

        System.out.print("Confirm New Password: ");
        String confirmPassword = scanner.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("❌ Passwords do not match!");
            return;
        }

        if (employeeService.changePassword(
                loggedInEmployee.getEmployeeId(),
                oldPassword,
                newPassword
        )) {
            System.out.println("✅ Password changed successfully!");
        } else {
            System.out.println("❌ Failed to change password.");
        }
    }

    private void viewProfile() {
        System.out.println("\n--- My Profile ---");
        System.out.println("Employee ID: " + loggedInEmployee.getEmployeeId());
        System.out.println("Name: " + loggedInEmployee.getName());
        System.out.println("Email: " + loggedInEmployee.getEmail());
        System.out.println("Phone: " + loggedInEmployee.getPhone());
        System.out.println("Department: " + loggedInEmployee.getDepartment());
        System.out.println("Joined: " + loggedInEmployee.getCreatedAt());
    }
}