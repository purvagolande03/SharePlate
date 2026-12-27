package com.shareplate.service;

import com.shareplate.dao.FoodRequestDao;
import com.shareplate.dao.FoodDonationDao;
import com.shareplate.model.FoodRequest;
import com.shareplate.model.FoodDonation;
import com.shareplate.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;

public class RequestService {
    private FoodRequestDao requestDao;
    private FoodDonationDao donationDao;
    private ActivityLogService logService;
    private NgoService ngoService;

    public RequestService() {
        this.requestDao = new FoodRequestDao();
        this.donationDao = new FoodDonationDao();
        this.logService = new ActivityLogService();
        this.ngoService = new NgoService();
    }

    public FoodRequest getRequest(int requestId) {
        FoodRequest request = requestDao.findById(requestId);
        if (request == null) {
            throw new ServiceException("Request not found", 404);
        }
        return request;
    }

    public List<FoodRequest> getAllRequests() {
        return requestDao.findAll();
    }

    public List<FoodRequest> getRequestsByNgo(int ngoId) {
        return requestDao.findByNgoId(ngoId);
    }

    public List<FoodRequest> getRequestsByDonation(int donationId) {
        return requestDao.findByDonationId(donationId);
    }

    public FoodRequest createRequest(int donationId, int ngoId, BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0) {
            throw new ServiceException("Quantity must be positive");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            // 1. Verify NGO is approved
            if (!ngoService.isApproved(ngoId)) {
                throw new ServiceException("NGO is not approved", 403);
            }
            
            // 2. Verify donation exists, not expired, not withdrawn
            // 3. Use SELECT ... FOR UPDATE to lock donation row
            String selectSql = "SELECT * FROM food_donations WHERE donation_id = ? FOR UPDATE";
            FoodDonation donation = null;
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, donationId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        donation = donationDao.mapResultSetToEntity(rs);
                    }
                }
            }
            
            if (donation == null) {
                throw new ServiceException("Donation not found", 404);
            }
            if ("WITHDRAWN".equals(donation.getStatus())) {
                throw new ServiceException("Donation is withdrawn");
            }
            if (donation.getSafeUntil() != null && donation.getSafeUntil().isBefore(LocalDateTime.now())) {
                throw new ServiceException("Donation is expired");
            }
            
            // 4. Calculate available quantity (total - sum of approved/pending/fulfilled requests)
            BigDecimal usedQuantity = requestDao.calculateUsedQuantity(conn, donationId);
            BigDecimal availableQuantity = donation.getQuantity().subtract(usedQuantity);
            
            // 5. Validate requested quantity <= available
            if (quantity.compareTo(availableQuantity) > 0) {
                throw new ServiceException("Requested quantity exceeds available quantity");
            }
            
            // 6. Insert food_request
            FoodRequest request = new FoodRequest();
            request.setDonationId(donationId);
            request.setNgoId(ngoId);
            request.setRequestedQuantity(quantity);
            request.setStatus("PENDING");
            request.setRequestDate(LocalDateTime.now());
            
            FoodRequest savedRequest = requestDao.saveWithConnection(conn, request);
            
            // 7. Update donation status
            BigDecimal newUsedQuantity = usedQuantity.add(quantity);
            String newStatus = newUsedQuantity.compareTo(donation.getQuantity()) >= 0 ? "FULLY_ALLOCATED" : "PARTIALLY_ALLOCATED";
            
            String updateSql = "UPDATE food_donations SET status = ? WHERE donation_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, newStatus);
                ps.setInt(2, donationId);
                ps.executeUpdate();
            }
            
            // 8. Commit
            conn.commit();
            
            logService.log(ngoId, "CREATED_REQUEST", "FoodRequest", savedRequest.getRequestId());
            return savedRequest;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception re) {
                    re.printStackTrace();
                }
            }
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            }
            throw new ServiceException("Failed to create request: " + e.getMessage(), 500);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void approveRequest(int requestId) {
        FoodRequest request = getRequest(requestId);
        request.setStatus("APPROVED");
        requestDao.update(request);
        logService.log(request.getNgoId(), "APPROVED_REQUEST", "FoodRequest", requestId);
    }

    public void rejectRequest(int requestId) {
        FoodRequest request = getRequest(requestId);
        request.setStatus("REJECTED");
        requestDao.update(request);
        recalculateDonationAllocation(request.getDonationId());
        logService.log(request.getNgoId(), "REJECTED_REQUEST", "FoodRequest", requestId);
    }

    public void cancelRequest(int requestId, int requestingNgoId) {
        FoodRequest request = getRequest(requestId);
        if (request.getNgoId() != requestingNgoId) {
            throw new ServiceException("Unauthorized to cancel this request", 403);
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new ServiceException("Only PENDING requests can be cancelled");
        }
        
        request.setStatus("CANCELLED");
        requestDao.update(request);
        recalculateDonationAllocation(request.getDonationId());
        logService.log(requestingNgoId, "CANCELLED_REQUEST", "FoodRequest", requestId);
    }

    public void fulfillRequest(int requestId) {
        FoodRequest request = getRequest(requestId);
        request.setStatus("FULFILLED");
        requestDao.update(request);
        logService.log(request.getNgoId(), "FULFILLED_REQUEST", "FoodRequest", requestId);
    }

    public void deleteRequest(int requestId, int requestingNgoId) {
        FoodRequest request = getRequest(requestId);
        if (request.getNgoId() != requestingNgoId) {
            throw new ServiceException("Unauthorized to delete this request", 403);
        }
        if (!"PENDING".equals(request.getStatus()) && !"CANCELLED".equals(request.getStatus())) {
            throw new ServiceException("Only PENDING or CANCELLED requests can be deleted");
        }
        requestDao.delete(requestId);
    }

    private void recalculateDonationAllocation(int donationId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            BigDecimal usedQuantity = requestDao.calculateUsedQuantity(conn, donationId);
            FoodDonation donation = donationDao.findById(donationId);
            if (donation != null) {
                String newStatus;
                if (usedQuantity.compareTo(BigDecimal.ZERO) == 0) {
                    newStatus = "AVAILABLE";
                } else if (usedQuantity.compareTo(donation.getQuantity()) >= 0) {
                    newStatus = "FULLY_ALLOCATED";
                } else {
                    newStatus = "PARTIALLY_ALLOCATED";
                }
                
                if (!newStatus.equals(donation.getStatus())) {
                    donation.setStatus(newStatus);
                    donationDao.update(donation);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
