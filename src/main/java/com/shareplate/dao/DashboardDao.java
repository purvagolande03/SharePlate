package com.shareplate.dao;

import com.shareplate.config.DatabaseConnection;
import com.shareplate.model.DashboardStats;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class DashboardDao {

    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // 1. count from donors
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM donors");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) stats.setTotalDonors(rs.getInt(1));
            }
            
            // 2. count from ngos WHERE approval_status='APPROVED'
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM ngos WHERE approval_status = 'APPROVED'");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) stats.setTotalActiveNgos(rs.getInt(1));
            }
            
            // 3. count from food_donations WHERE status IN ('AVAILABLE','PARTIALLY_ALLOCATED') AND safe_until > NOW()
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM food_donations WHERE status IN ('AVAILABLE', 'PARTIALLY_ALLOCATED') AND safe_until > NOW()");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) stats.setActiveDonations(rs.getInt(1));
            }
            
            // 4. count from food_requests WHERE status='PENDING'
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM food_requests WHERE status = 'PENDING'");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) stats.setPendingRequests(rs.getInt(1));
            }
            
            // 5. count from deliveries WHERE status IN ('ASSIGNED','ACCEPTED','PICKED_UP')
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM deliveries WHERE status IN ('ASSIGNED', 'ACCEPTED', 'PICKED_UP')");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) stats.setActiveDeliveries(rs.getInt(1));
            }
            
            // 6. count from deliveries WHERE status='DELIVERED'
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM deliveries WHERE status = 'DELIVERED'");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) stats.setCompletedDeliveries(rs.getInt(1));
            }
            
            // 7. count from deliveries WHERE status='FAILED'
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM deliveries WHERE status = 'FAILED'");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) stats.setFailedDeliveries(rs.getInt(1));
            }
            
            // 8. SUM(quantity) from food_donations WHERE status != 'WITHDRAWN'
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT SUM(quantity) FROM food_donations WHERE status != 'WITHDRAWN'");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    stats.setTotalQuantityDonated(total != null ? total : BigDecimal.ZERO);
                } else {
                    stats.setTotalQuantityDonated(BigDecimal.ZERO);
                }
            }
            
            // 9. SUM of delivered quantities
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT SUM(fr.requested_quantity) FROM deliveries d JOIN food_requests fr ON d.request_id = fr.request_id WHERE d.status = 'DELIVERED'");
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    stats.setTotalQuantityDelivered(total != null ? total : BigDecimal.ZERO);
                } else {
                    stats.setTotalQuantityDelivered(BigDecimal.ZERO);
                }
            }
            
            // 10. Map<String,Integer> donations by category
            Map<String, Integer> donationsByCategory = new HashMap<>();
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT category, COUNT(*) as count FROM food_donations GROUP BY category");
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    donationsByCategory.put(rs.getString("category"), rs.getInt("count"));
                }
                stats.setDonationsByCategory(donationsByCategory);
            }
            
            // 11. Map<String,Integer> deliveries by status
            Map<String, Integer> deliveriesByStatus = new HashMap<>();
            try (PreparedStatement pstmt = conn.prepareStatement("SELECT status, COUNT(*) as count FROM deliveries GROUP BY status");
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    deliveriesByStatus.put(rs.getString("status"), rs.getInt("count"));
                }
                stats.setDeliveriesByStatus(deliveriesByStatus);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return stats;
    }
}
