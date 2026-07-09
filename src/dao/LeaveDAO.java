package dao;

import model.LeaveRequest;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LeaveDAO {

    // Apply for leave
    public boolean applyLeave(LeaveRequest leaveRequest) {
        String query = "INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, reason, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, leaveRequest.getEmployeeId());
            pstmt.setString(2, leaveRequest.getLeaveType());
            pstmt.setDate(3, Date.valueOf(leaveRequest.getStartDate()));
            pstmt.setDate(4, Date.valueOf(leaveRequest.getEndDate()));
            pstmt.setString(5, leaveRequest.getReason());
            pstmt.setString(6, leaveRequest.getStatus());

            int result = pstmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get leave requests by employee ID
    public List<LeaveRequest> getLeaveRequestsByEmployeeId(int employeeId) {
        List<LeaveRequest> leaveRequests = new ArrayList<>();
        String query = "SELECT * FROM leave_requests WHERE employee_id = ? ORDER BY applied_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, employeeId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                leaveRequests.add(extractLeaveRequestFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaveRequests;
    }

    // Get all leave requests (for admin)
    public List<LeaveRequest> getAllLeaveRequests() {
        List<LeaveRequest> leaveRequests = new ArrayList<>();
        String query = "SELECT * FROM leave_requests ORDER BY applied_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                leaveRequests.add(extractLeaveRequestFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaveRequests;
    }

    // Get pending leave requests (for admin)
    public List<LeaveRequest> getPendingLeaveRequests() {
        List<LeaveRequest> leaveRequests = new ArrayList<>();
        String query = "SELECT * FROM leave_requests WHERE status = 'Pending' ORDER BY applied_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                leaveRequests.add(extractLeaveRequestFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaveRequests;
    }

    // Update leave status (approve/reject)
    public boolean updateLeaveStatus(int leaveId, String status) {
        String query = "UPDATE leave_requests SET status = ? WHERE leave_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, leaveId);

            int result = pstmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cancel leave request (employee can cancel only pending requests)
    public boolean cancelLeaveRequest(int leaveId) {
        String query = "DELETE FROM leave_requests WHERE leave_id = ? AND status = 'Pending'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, leaveId);
            int result = pstmt.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if leave request exists and belongs to employee
    public boolean isLeaveBelongsToEmployee(int leaveId, int employeeId) {
        String query = "SELECT COUNT(*) FROM leave_requests WHERE leave_id = ? AND employee_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, leaveId);
            pstmt.setInt(2, employeeId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get leave request by ID
    public LeaveRequest getLeaveRequestById(int leaveId) {
        String query = "SELECT * FROM leave_requests WHERE leave_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, leaveId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractLeaveRequestFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Helper method to extract LeaveRequest from ResultSet
    private LeaveRequest extractLeaveRequestFromResultSet(ResultSet rs) throws SQLException {
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setLeaveId(rs.getInt("leave_id"));
        leaveRequest.setEmployeeId(rs.getInt("employee_id"));
        leaveRequest.setLeaveType(rs.getString("leave_type"));

        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            leaveRequest.setStartDate(startDate.toLocalDate());
        }

        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            leaveRequest.setEndDate(endDate.toLocalDate());
        }

        leaveRequest.setReason(rs.getString("reason"));
        leaveRequest.setStatus(rs.getString("status"));

        Timestamp timestamp = rs.getTimestamp("applied_date");
        if (timestamp != null) {
            leaveRequest.setAppliedDate(timestamp.toLocalDateTime());
        }

        return leaveRequest;
    }
}