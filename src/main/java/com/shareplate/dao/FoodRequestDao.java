package com.shareplate.dao;

import com.shareplate.config.DatabaseConnection;
import com.shareplate.model.FoodRequest;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class FoodRequestDao {

    private FoodRequest mapRow(ResultSet rs) throws SQLException {
        FoodRequest request = new FoodRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setDonationId(rs.getInt("donation_id"));
        request.setNgoId(rs.getInt("ngo_id"));
        request.setRequestedQuantity(rs.getBigDecimal("requested_quantity"));
        request.setStatus(rs.getString("status"));
        Timestamp rdTs = rs.getTimestamp("request_date");
        if (rdTs != null) request.setRequestDate(rdTs.toLocalDateTime());
        Timestamp upTs = rs.getTimestamp("updated_at");
        if (upTs != null) request.setUpdatedAt(upTs.toLocalDateTime());

        try {
            rs.findColumn("donation_name");
            request.setDonationName(rs.getString("donation_name"));
        } catch (SQLException ignored) {}
        try {
            rs.findColumn("food_category");
            request.setFoodCategory(rs.getString("food_category"));
        } catch (SQLException ignored) {}
        try {
            rs.findColumn("ngo_name");
            request.setNgoName(rs.getString("ngo_name"));
        } catch (SQLException ignored) {}

        return request;
    }

    private final String BASE_SELECT =
        "SELECT fr.*, fd.food_name as donation_name, fd.category as food_category, " +
        "n.organization_name as ngo_name " +
        "FROM food_requests fr " +
        "JOIN food_donations fd ON fr.donation_id = fd.donation_id " +
        "JOIN ngos n ON fr.ngo_id = n.ngo_id ";

    public FoodRequest findById(int requestId) {
        String sql = BASE_SELECT + "WHERE fr.request_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<FoodRequest> findAll() {
        List<FoodRequest> requests = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY fr.request_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) requests.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return requests;
    }

    public List<FoodRequest> findByNgoId(int ngoId) {
        List<FoodRequest> requests = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE fr.ngo_id = ? ORDER BY fr.request_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ngoId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) requests.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return requests;
    }

    public List<FoodRequest> findByDonationId(int donationId) {
        List<FoodRequest> requests = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE fr.donation_id = ? ORDER BY fr.request_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) requests.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return requests;
    }

    public List<FoodRequest> findByStatus(String status) {
        List<FoodRequest> requests = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE fr.status = ? ORDER BY fr.request_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) requests.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return requests;
    }

    public int create(FoodRequest request) {
        String sql = "INSERT INTO food_requests (donation_id, ngo_id, requested_quantity, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, request.getDonationId());
            pstmt.setInt(2, request.getNgoId());
            pstmt.setBigDecimal(3, request.getRequestedQuantity());
            pstmt.setString(4, request.getStatus());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    /** Insert using an existing connection (for transactional use). */
    public FoodRequest saveWithConnection(Connection conn, FoodRequest request) throws SQLException {
        String sql = "INSERT INTO food_requests (donation_id, ngo_id, requested_quantity, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, request.getDonationId());
            pstmt.setInt(2, request.getNgoId());
            pstmt.setBigDecimal(3, request.getRequestedQuantity());
            pstmt.setString(4, request.getStatus());
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    request.setRequestId(rs.getInt(1));
                }
            }
        }
        return request;
    }

    /** Calculate sum of allocated quantities using an existing connection (for transactional locking). */
    public BigDecimal calculateUsedQuantity(Connection conn, int donationId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(requested_quantity), 0) FROM food_requests " +
                     "WHERE donation_id = ? AND status IN ('APPROVED', 'FULFILLED', 'PENDING')";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public boolean update(FoodRequest request) {
        String sql = "UPDATE food_requests SET requested_quantity = ?, status = ? WHERE request_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, request.getRequestedQuantity());
            pstmt.setString(2, request.getStatus());
            pstmt.setInt(3, request.getRequestId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatus(int requestId, String status) {
        String sql = "UPDATE food_requests SET status = ? WHERE request_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, requestId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int requestId) {
        String sql = "DELETE FROM food_requests WHERE request_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM food_requests";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM food_requests WHERE status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
