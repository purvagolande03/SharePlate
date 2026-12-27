package com.shareplate.service;

import com.shareplate.dao.FoodDonationDao;
import com.shareplate.dao.FoodRequestDao;
import com.shareplate.model.FoodDonation;
import com.shareplate.model.FoodRequest;
import java.time.LocalDateTime;
import java.util.List;

public class DonationService {
    private FoodDonationDao donationDao;
    private FoodRequestDao requestDao;
    private ActivityLogService logService;

    public DonationService() {
        this.donationDao = new FoodDonationDao();
        this.requestDao = new FoodRequestDao();
        this.logService = new ActivityLogService();
    }

    public FoodDonation getDonation(int donationId) {
        FoodDonation donation = donationDao.findById(donationId);
        if (donation == null) {
            throw new ServiceException("Donation not found", 404);
        }
        return donation;
    }

    public List<FoodDonation> getAllDonations() {
        return donationDao.findAll();
    }

    public List<FoodDonation> getAvailableDonations() {
        return donationDao.findAvailable();
    }

    public List<FoodDonation> getDonationsByDonor(int donorId) {
        return donationDao.findByDonorId(donorId);
    }

    public List<FoodDonation> searchDonations(String keyword, String category, String status) {
        return donationDao.search(keyword, category, status);
    }

    public FoodDonation createDonation(FoodDonation donation) {
        if (donation.getFoodName() == null || donation.getFoodName().trim().isEmpty()) {
            throw new ServiceException("Food name cannot be empty");
        }
        if (donation.getQuantity() == null || donation.getQuantity().signum() <= 0) {
            throw new ServiceException("Quantity must be positive");
        }
        if (donation.getPreparedAt() != null && donation.getSafeUntil() != null &&
            !donation.getPreparedAt().isBefore(donation.getSafeUntil())) {
            throw new ServiceException("Prepared time must be before safe until time");
        }
        if (donation.getSafeUntil() != null && donation.getSafeUntil().isBefore(LocalDateTime.now())) {
            throw new ServiceException("Safe until time cannot be in the past");
        }

        donation.setStatus("AVAILABLE");
        int id = donationDao.create(donation);
        if (id < 0) {
            throw new ServiceException("Failed to create donation");
        }
        donation.setDonationId(id);
        logService.log(donation.getDonorId(), "DONATION_CREATED", "FOOD_DONATION", id);
        return donation;
    }

    public FoodDonation updateDonation(int donationId, int requestingDonorId, FoodDonation updated) {
        FoodDonation existing = getDonation(donationId);
        if (existing.getDonorId() != requestingDonorId) {
            throw new ServiceException("Unauthorized to update this donation", 403);
        }

        if (updated.getFoodName() != null && !updated.getFoodName().trim().isEmpty()) {
            existing.setFoodName(updated.getFoodName());
        }
        if (updated.getCategory() != null) {
            existing.setCategory(updated.getCategory());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }
        if (updated.getQuantity() != null && updated.getQuantity().signum() > 0) {
            existing.setQuantity(updated.getQuantity());
        }
        if (updated.getUnit() != null) {
            existing.setUnit(updated.getUnit());
        }
        if (updated.getPreparedAt() != null) {
            existing.setPreparedAt(updated.getPreparedAt());
        }
        if (updated.getSafeUntil() != null) {
            existing.setSafeUntil(updated.getSafeUntil());
        }
        if (updated.getPickupAddress() != null) {
            existing.setPickupAddress(updated.getPickupAddress());
        }
        if (updated.getStorageNotes() != null) {
            existing.setStorageNotes(updated.getStorageNotes());
        }

        if (existing.getPreparedAt() != null && existing.getSafeUntil() != null &&
            !existing.getPreparedAt().isBefore(existing.getSafeUntil())) {
            throw new ServiceException("Prepared time must be before safe until time");
        }

        donationDao.update(existing);
        logService.log(requestingDonorId, "DONATION_UPDATED", "FOOD_DONATION", donationId);
        return existing;
    }

    public void withdrawDonation(int donationId, int requestingDonorId) {
        FoodDonation existing = getDonation(donationId);
        if (existing.getDonorId() != requestingDonorId) {
            throw new ServiceException("Unauthorized to withdraw this donation", 403);
        }

        // Check for approved/fulfilled requests
        List<FoodRequest> requests = requestDao.findByDonationId(donationId);
        for (FoodRequest r : requests) {
            if ("APPROVED".equals(r.getStatus()) || "FULFILLED".equals(r.getStatus())) {
                throw new ServiceException("Cannot withdraw donation with approved or fulfilled requests", 409);
            }
        }

        donationDao.updateStatus(donationId, "WITHDRAWN");
        logService.log(requestingDonorId, "DONATION_WITHDRAWN", "FOOD_DONATION", donationId);
    }

    public void deleteDonation(int donationId, int requestingDonorId) {
        FoodDonation existing = getDonation(donationId);
        if (existing.getDonorId() != requestingDonorId) {
            throw new ServiceException("Unauthorized to delete this donation", 403);
        }

        List<FoodRequest> requests = requestDao.findByDonationId(donationId);
        if (!requests.isEmpty()) {
            throw new ServiceException("Cannot delete donation that has requests. Withdraw it instead.", 409);
        }

        donationDao.delete(donationId);
        logService.log(requestingDonorId, "DONATION_DELETED", "FOOD_DONATION", donationId);
    }
}
