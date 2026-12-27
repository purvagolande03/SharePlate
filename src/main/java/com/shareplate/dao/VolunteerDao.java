package com.shareplate.dao;

import com.shareplate.config.DatabaseConnection;
import com.shareplate.model.User;
import com.shareplate.model.Volunteer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VolunteerDao {

    private Volunteer mapRow(ResultSet rs) throws SQLException {
        Volunteer volunteer = new Volunteer();
        volunteer.setVolunteerId(rs.getInt("volunteer_id"));
        volunteer.setAvailabilityStatus(rs.getString("availability_status"));
        volunteer.setServiceArea(rs.getString("service_area"));
        
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setAccountStatus(rs.getString("account_status"));
        
        volunteer.setUser(user);
        return volunteer;
    }

    public Volunteer findById(int volunteerId) {
        String sql = "SELECT v.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM volunteers v JOIN users u ON v.volunteer_id = u.user_id " +
                     "WHERE v.volunteer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, volunteerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Volunteer> findAll() {
        List<Volunteer> volunteers = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM volunteers v JOIN users u ON v.volunteer_id = u.user_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                volunteers.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return volunteers;
    }

    public List<Volunteer> findByAvailability(String status) {
        List<Volunteer> volunteers = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM volunteers v JOIN users u ON v.volunteer_id = u.user_id " +
                     "WHERE v.availability_status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    volunteers.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return volunteers;
    }

    public boolean create(Volunteer volunteer) {
        String sql = "INSERT INTO volunteers (volunteer_id, availability_status, service_area) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, volunteer.getVolunteerId());
            pstmt.setString(2, volunteer.getAvailabilityStatus());
            pstmt.setString(3, volunteer.getServiceArea());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Volunteer volunteer) {
        String sql = "UPDATE volunteers SET availability_status = ?, service_area = ? WHERE volunteer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, volunteer.getAvailabilityStatus());
            pstmt.setString(2, volunteer.getServiceArea());
            pstmt.setInt(3, volunteer.getVolunteerId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int volunteerId) {
        String sql = "DELETE FROM volunteers WHERE volunteer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, volunteerId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM volunteers";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
