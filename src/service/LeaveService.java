package service;

import dao.LeaveDAO;
import model.LeaveRequest;

import java.time.LocalDate;
import java.util.List;

public class LeaveService {
    private LeaveDAO leaveDAO;

    public LeaveService() {
        this.leaveDAO = new LeaveDAO();
    }

    // Apply for leave
    public boolean applyLeave(LeaveRequest leaveRequest) {
        // Validate dates
        if (leaveRequest.getStartDate() == null || leaveRequest.getEndDate() == null) {
            System.out.println("Invalid date range!");
            return false;
        }

        if (leaveRequest.getStartDate().isAfter(leaveRequest.getEndDate())) {
            System.out.println("Start date cannot be after end date!");
            return false;
        }

        if (leaveRequest.getStartDate().isBefore(LocalDate.now())) {
            System.out.println("Start date cannot be in the past!");
            return false;
        }

        if (leaveRequest.getReason() == null || leaveRequest.getReason().trim().isEmpty()) {
            System.out.println("Reason cannot be empty!");
            return false;
        }

        return leaveDAO.applyLeave(leaveRequest);
    }

    // Get leave requests by employee ID
    public List<LeaveRequest> getLeaveRequestsByEmployeeId(int employeeId) {
        return leaveDAO.getLeaveRequestsByEmployeeId(employeeId);
    }

    // Get all leave requests (for admin)
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveDAO.getAllLeaveRequests();
    }

    // Get pending leave requests (for admin)
    public List<LeaveRequest> getPendingLeaveRequests() {
        return leaveDAO.getPendingLeaveRequests();
    }

    // Approve leave request
    public boolean approveLeave(int leaveId) {
        LeaveRequest leaveRequest = leaveDAO.getLeaveRequestById(leaveId);

        if (leaveRequest == null) {
            System.out.println("Leave request not found!");
            return false;
        }

        if (!leaveRequest.getStatus().equals("Pending")) {
            System.out.println("Leave request is already " + leaveRequest.getStatus());
            return false;
        }

        return leaveDAO.updateLeaveStatus(leaveId, "Approved");
    }

    // Reject leave request
    public boolean rejectLeave(int leaveId) {
        LeaveRequest leaveRequest = leaveDAO.getLeaveRequestById(leaveId);

        if (leaveRequest == null) {
            System.out.println("Leave request not found!");
            return false;
        }

        if (!leaveRequest.getStatus().equals("Pending")) {
            System.out.println("Leave request is already " + leaveRequest.getStatus());
            return false;
        }

        return leaveDAO.updateLeaveStatus(leaveId, "Rejected");
    }

    // Cancel leave request (employee can cancel only pending requests)
    public boolean cancelLeaveRequest(int leaveId, int employeeId) {
        // Verify that the leave request belongs to the employee
        if (!leaveDAO.isLeaveBelongsToEmployee(leaveId, employeeId)) {
            System.out.println("Leave request not found or doesn't belong to you!");
            return false;
        }

        LeaveRequest leaveRequest = leaveDAO.getLeaveRequestById(leaveId);

        if (leaveRequest == null) {
            System.out.println("Leave request not found!");
            return false;
        }

        if (!leaveRequest.getStatus().equals("Pending")) {
            System.out.println("Only pending leave requests can be cancelled!");
            return false;
        }

        return leaveDAO.cancelLeaveRequest(leaveId);
    }
}