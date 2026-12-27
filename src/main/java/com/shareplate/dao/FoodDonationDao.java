package com.shareplate.dao;

import com.shareplate.config.DatabaseConnection;
import com.shareplate.model.FoodDonation;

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

public class FoodDonationDao {

    private FoodDonation mapRow(ResultSet rs) throws SQLException {
        FoodDonation donation = new FoodDonation();
        donation.setDonationId(rs.getInt("donation_id"));
        donation.setDonorId(rs.getInt("donor_id"));
        donation.setFoodName(rs.getString("food_name"));
        donation.setCategory(rs.getString("category"));
        donation.setDescription(rs.getString("description"));
        donation.setQuantity(rs.getBigDecimal("quantity"));
        donation.setUnit(rs.getString("unit"));
        Timestamp prepTs = rs.getTimestamp("prepared_at");
        if (prepTs != null) donation.setPreparedAt(prepTs.toLocalDateTime());
        Timestamp safeTs = rs.getTimestamp("safe_until");
        if (safeTs != null) donation.setSafeUntil(safeTs.toLocalDateTime());
        donation.setPickupAddress(rs.getString("pickup_address"));
        donation.setStorageNotes(rs.getString("storage_notes"));
        donation.setStatus(rs.getString("status"));
        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) donation.setCreatedAt(createdTs.toLocalDateTime());
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) donation.setUpdatedAt(updatedTs.toLocalDateTime());

        try {
            rs.findColumn("donor_name");
            donation.setDonorName(rs.getString("donor_name"));
        } catch (SQLException e) {
            // column not present in this query
        }

        return donation;
    }

    /** Public alias so RequestService can map rows inside its own transaction */
    public FoodDonation mapResultSetToEntity(ResultSet rs) throws SQLException {
        return mapRow(rs);
    }

    private final String BASE_SELECT =
        "SELECT fd.*, u.full_name as donor_name " +
        "FROM food_donations fd " +
        "JOIN donors d ON fd.donor_id = d.donor_id " +
        "JOIN users u ON d.donor_id = u.user_id ";

    public FoodDonation findById(int donationId) {
        String sql = BASE_SELECT + "WHERE fd.donation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donationId);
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

    public List<FoodDonation> findAll() {
        List<FoodDonation> donations = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY fd.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                donations.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donations;
    }

    public List<FoodDonation> findByDonorId(int donorId) {
        List<FoodDonation> donations = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE fd.donor_id = ? ORDER BY fd.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    donations.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donations;
    }

    public List<FoodDonation> findAvailable() {
        List<FoodDonation> donations = new ArrayList<>();
        String sql = BASE_SELECT +
            "WHERE fd.status IN ('AVAILABLE', 'PARTIALLY_ALLOCATED') AND fd.safe_until > NOW() " +
            "ORDER BY fd.safe_until ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                donations.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donations;
    }

    public List<FoodDonation> findByStatus(String status) {
        List<FoodDonation> donations = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE fd.status = ? ORDER BY fd.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    donations.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donations;
    }

    public List<FoodDonation> search(String keyword, String category, String status) {
        List<FoodDonation> donations = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (fd.food_name LIKE ? OR fd.pickup_address LIKE ? OR fd.description LIKE ?) ");
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append("AND fd.category = ? ");
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append("AND fd.status = ? ");
        }
        sql.append("ORDER BY fd.created_at DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String searchKeyword = "%" + keyword + "%";
                pstmt.setString(paramIndex++, searchKeyword);
                pstmt.setString(paramIndex++, searchKeyword);
                pstmt.setString(paramIndex++, searchKeyword);
            }
            if (category != null && !category.trim().isEmpty()) {
                pstmt.setString(paramIndex++, category);
            }
            if (status != null && !status.trim().isEmpty()) {
                pstmt.setString(paramIndex++, status);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    donations.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return donations;
    }

    public int create(FoodDonation donation) {
        String sql = "INSERT INTO food_donations (donor_id, food_name, category, description, " +
                     "quantity, unit, prepared_at, safe_until, pickup_address, storage_notes, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, donation.getDonorId());
            pstmt.setString(2, donation.getFoodName());
            pstmt.setString(3, donation.getCategory());
            pstmt.setString(4, donation.getDescription());
            pstmt.setBigDecimal(5, donation.getQuantity());
            pstmt.setString(6, donation.getUnit());
            pstmt.setTimestamp(7, Timestamp.valueOf(donation.getPreparedAt()));
            pstmt.setTimestamp(8, Timestamp.valueOf(donation.getSafeUntil()));
            pstmt.setString(9, donation.getPickupAddress());
            pstmt.setString(10, donation.getStorageNotes());
            pstmt.setString(11, donation.getStatus());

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

    public boolean update(FoodDonation donation) {
        String sql = "UPDATE food_donations SET food_name = ?, category = ?, description = ?, " +
                     "quantity = ?, unit = ?, prepared_at = ?, safe_until = ?, pickup_address = ?, " +
                     "storage_notes = ?, status = ? WHERE donation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, donation.getFoodName());
            pstmt.setString(2, donation.getCategory());
            pstmt.setString(3, donation.getDescription());
            pstmt.setBigDecimal(4, donation.getQuantity());
            pstmt.setString(5, donation.getUnit());
            pstmt.setTimestamp(6, Timestamp.valueOf(donation.getPreparedAt()));
            pstmt.setTimestamp(7, Timestamp.valueOf(donation.getSafeUntil()));
            pstmt.setString(8, donation.getPickupAddress());
            pstmt.setString(9, donation.getStorageNotes());
            pstmt.setString(10, donation.getStatus());
            pstmt.setInt(11, donation.getDonationId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int donationId, String status) {
        String sql = "UPDATE food_donations SET status = ? WHERE donation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, donationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int donationId) {
        String sql = "DELETE FROM food_donations WHERE donation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM food_donations";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM food_donations WHERE status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public BigDecimal getTotalQuantityDonated() {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM food_donations WHERE status != 'WITHDRAWN'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    public Map<String, Integer> countByCategory() {
        Map<String, Integer> categoryCounts = new HashMap<>();
        String sql = "SELECT category, COUNT(*) as cnt FROM food_donations GROUP BY category";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                categoryCounts.put(rs.getString("category"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categoryCounts;
    }

    public BigDecimal getAvailableQuantity(int donationId) {
        String sql = "SELECT fd.quantity - COALESCE(SUM(fr.requested_quantity), 0) as available " +
                     "FROM food_donations fd " +
                     "LEFT JOIN food_requests fr ON fd.donation_id = fr.donation_id " +
                     "AND fr.status IN ('APPROVED', 'FULFILLED', 'PENDING') " +
                     "WHERE fd.donation_id = ? " +
                     "GROUP BY fd.donation_id, fd.quantity " +
                     "FOR UPDATE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("available");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }
}
