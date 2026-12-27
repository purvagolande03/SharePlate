package com.shareplate.dao;

import com.shareplate.config.DatabaseConnection;
import com.shareplate.model.Delivery;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeliveryDao {

    private Delivery mapRow(ResultSet rs) throws SQLException {
        Delivery delivery = new Delivery();
        delivery.setDeliveryId(rs.getInt("delivery_id"));
        delivery.setRequestId(rs.getInt("request_id"));
        delivery.setVolunteerId(rs.getInt("volunteer_id"));
        delivery.setStatus(rs.getString("status"));
        
        if (rs.getTimestamp("picked_up_at") != null) {
            delivery.setPickedUpAt(rs.getTimestamp("picked_up_at").toLocalDateTime());
        }
        if (rs.getTimestamp("delivered_at") != null) {
            delivery.setDeliveredAt(rs.getTimestamp("delivered_at").toLocalDateTime());
        }
        
        delivery.setFailureReason(rs.getString("failure_reason"));
        
        if (rs.getTimestamp("created_at") != null) {
            delivery.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        
        try {
            if (rs.findColumn("volunteer_name") > 0) delivery.setVolunteerName(rs.getString("volunteer_name"));
            if (rs.findColumn("donation_name") > 0) delivery.setDonationName(rs.getString("donation_name"));
            if (rs.findColumn("pickup_address") > 0) delivery.setPickupAddress(rs.getString("pickup_address"));
            if (rs.findColumn("ngo_name") > 0) delivery.setNgoName(rs.getString("ngo_name"));
            if (rs.findColumn("donor_name") > 0) delivery.setDonorName(rs.getString("donor_name"));
        } catch (SQLException e) {
            // Ignore missing columns
        }
        
        return delivery;
    }

    private final String BASE_SELECT = "SELECT d.*, u.full_name as volunteer_name, " +
                                       "fd.food_name as donation_name, fd.pickup_address, " +
                                       "n.organization_name as ngo_name, " +
                                       "du.full_name as donor_name " +
                                       "FROM deliveries d " +
                                       "JOIN volunteers v ON d.volunteer_id = v.volunteer_id " +
                                       "JOIN users u ON v.volunteer_id = u.user_id " +
                                       "JOIN food_requests fr ON d.request_id = fr.request_id " +
                                       "JOIN food_donations fd ON fr.donation_id = fd.donation_id " +
                                       "JOIN donors dn ON fd.donor_id = dn.donor_id " +
                                       "JOIN users du ON dn.donor_id = du.user_id " +
                                       "JOIN ngos n ON fr.ngo_id = n.ngo_id ";

    public Delivery findById(int deliveryId) {
        String sql = BASE_SELECT + "WHERE d.delivery_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, deliveryId);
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

    public List<Delivery> findAll() {
        List<Delivery> deliveries = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(BASE_SELECT);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                deliveries.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveries;
    }

    public List<Delivery> findByVolunteerId(int volunteerId) {
        List<Delivery> deliveries = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE d.volunteer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, volunteerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    deliveries.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveries;
    }

    public List<Delivery> findByStatus(String status) {
        List<Delivery> deliveries = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE d.status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    deliveries.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveries;
    }

    public List<Delivery> findActiveByRequestId(int requestId) {
        List<Delivery> deliveries = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE d.request_id = ? AND d.status NOT IN ('DECLINED', 'FAILED', 'CANCELLED')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    deliveries.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveries;
    }

    public int create(Delivery delivery) {
        String sql = "INSERT INTO deliveries (request_id, volunteer_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, delivery.getRequestId());
            pstmt.setInt(2, delivery.getVolunteerId());
            pstmt.setString(3, delivery.getStatus());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean update(Delivery delivery) {
        String sql = "UPDATE deliveries SET status = ?, picked_up_at = ?, delivered_at = ?, failure_reason = ? WHERE delivery_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, delivery.getStatus());
            pstmt.setTimestamp(2, delivery.getPickedUpAt() != null ? Timestamp.valueOf(delivery.getPickedUpAt()) : null);
            pstmt.setTimestamp(3, delivery.getDeliveredAt() != null ? Timestamp.valueOf(delivery.getDeliveredAt()) : null);
            pstmt.setString(4, delivery.getFailureReason());
            pstmt.setInt(5, delivery.getDeliveryId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int deliveryId, String status) {
        String sql = "UPDATE deliveries SET status = ? WHERE delivery_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, deliveryId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int deliveryId) {
        String sql = "DELETE FROM deliveries WHERE delivery_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, deliveryId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM deliveries WHERE status = ?";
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

    public BigDecimal getTotalQuantityDelivered() {
        String sql = "SELECT SUM(fr.requested_quantity) FROM deliveries d " +
                     "JOIN food_requests fr ON d.request_id = fr.request_id " +
                     "WHERE d.status = 'DELIVERED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                BigDecimal result = rs.getBigDecimal(1);
                return result != null ? result : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    public Map<String, Integer> countByStatusGrouped() {
        Map<String, Integer> statusCounts = new HashMap<>();
        String sql = "SELECT status, COUNT(*) as count FROM deliveries GROUP BY status";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                statusCounts.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return statusCounts;
    }

    public boolean hasActiveDelivery(int requestId) {
        String sql = "SELECT COUNT(*) FROM deliveries WHERE request_id = ? AND status NOT IN ('DECLINED', 'FAILED', 'CANCELLED')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
