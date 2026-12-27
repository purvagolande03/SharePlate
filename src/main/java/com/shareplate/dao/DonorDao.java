package com.shareplate.dao;

import com.shareplate.config.DatabaseConnection;
import com.shareplate.model.Donor;
import com.shareplate.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DonorDao {

    private Donor mapRow(ResultSet rs) throws SQLException {
        Donor donor = new Donor();
        donor.setDonorId(rs.getInt("donor_id"));
        donor.setOrganizationName(rs.getString("organization_name"));
        donor.setDonorType(rs.getString("donor_type"));
        donor.setAddress(rs.getString("address"));
        donor.setCity(rs.getString("city"));
        
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setAccountStatus(rs.getString("account_status"));
        
        donor.setUser(user);
        return donor;
    }

    public Donor findById(int donorId) {
        String sql = "SELECT d.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM donors d JOIN users u ON d.donor_id = u.user_id " +
                     "WHERE d.donor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donorId);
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

    public List<Donor> findAll() {
        List<Donor> donors = new ArrayList<>();
        String sql = "SELECT d.*, u.full_name, u.email, u.phone, u.role, u.account_status " +
                     "FROM donors d JOIN users u ON d.donor_id = u.user_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                donors.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donors;
    }

    public boolean create(Donor donor) {
        String sql = "INSERT INTO donors (donor_id, organization_name, donor_type, address, city) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donor.getDonorId());
            pstmt.setString(2, donor.getOrganizationName());
            pstmt.setString(3, donor.getDonorType());
            pstmt.setString(4, donor.getAddress());
            pstmt.setString(5, donor.getCity());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Donor donor) {
        String sql = "UPDATE donors SET organization_name = ?, donor_type = ?, address = ?, city = ? WHERE donor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, donor.getOrganizationName());
            pstmt.setString(2, donor.getDonorType());
            pstmt.setString(3, donor.getAddress());
            pstmt.setString(4, donor.getCity());
            pstmt.setInt(5, donor.getDonorId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int donorId) {
        String sql = "DELETE FROM donors WHERE donor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donorId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM donors";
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
