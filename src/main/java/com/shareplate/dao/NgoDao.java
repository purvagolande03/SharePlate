package com.shareplate.dao;

import com.shareplate.config.DatabaseConnection;
import com.shareplate.model.Ngo;
import com.shareplate.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NgoDao {

    private Ngo mapRow(ResultSet rs) throws SQLException {
        Ngo ngo = new Ngo();
        ngo.setNgoId(rs.getInt("ngo_id"));
        ngo.setOrganizationName(rs.getString("organization_name"));
        ngo.setRegistrationNumber(rs.getString("registration_number"));
        ngo.setAddress(rs.getString("address"));
        ngo.setCity(rs.getString("city"));
        ngo.setApprovalStatus(rs.getString("approval_status"));
        if (rs.getTimestamp("reviewed_at") != null) {
            ngo.setReviewedAt(rs.getTimestamp("reviewed_at").toLocalDateTime());
        }
        
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setAccountStatus(rs.getString("account_status"));
        
        ngo.setUser(user);
        return ngo;
    }

    public Ngo findById(int ngoId) {
        String sql = "SELECT n.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM ngos n JOIN users u ON n.ngo_id = u.user_id " +
                     "WHERE n.ngo_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ngoId);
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

    public List<Ngo> findAll() {
        List<Ngo> ngos = new ArrayList<>();
        String sql = "SELECT n.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM ngos n JOIN users u ON n.ngo_id = u.user_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                ngos.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ngos;
    }

    public List<Ngo> findByApprovalStatus(String status) {
        List<Ngo> ngos = new ArrayList<>();
        String sql = "SELECT n.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM ngos n JOIN users u ON n.ngo_id = u.user_id " +
                     "WHERE n.approval_status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ngos.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ngos;
    }

    public boolean create(Ngo ngo) {
        String sql = "INSERT INTO ngos (ngo_id, organization_name, registration_number, address, city, approval_status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ngo.getNgoId());
            pstmt.setString(2, ngo.getOrganizationName());
            pstmt.setString(3, ngo.getRegistrationNumber());
            pstmt.setString(4, ngo.getAddress());
            pstmt.setString(5, ngo.getCity());
            pstmt.setString(6, ngo.getApprovalStatus());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Ngo ngo) {
        String sql = "UPDATE ngos SET organization_name = ?, registration_number = ?, address = ?, city = ?, approval_status = ? WHERE ngo_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ngo.getOrganizationName());
            pstmt.setString(2, ngo.getRegistrationNumber());
            pstmt.setString(3, ngo.getAddress());
            pstmt.setString(4, ngo.getCity());
            pstmt.setString(5, ngo.getApprovalStatus());
            pstmt.setInt(6, ngo.getNgoId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateApprovalStatus(int ngoId, String status) {
        String sql = "UPDATE ngos SET approval_status = ?, reviewed_at = NOW() WHERE ngo_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, ngoId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int ngoId) {
        String sql = "DELETE FROM ngos WHERE ngo_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ngoId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countByApprovalStatus(String status) {
        String sql = "SELECT COUNT(*) FROM ngos WHERE approval_status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
