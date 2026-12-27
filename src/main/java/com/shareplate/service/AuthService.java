package com.shareplate.service;

import com.shareplate.dao.UserDao;
import com.shareplate.dao.DonorDao;
import com.shareplate.dao.NgoDao;
import com.shareplate.dao.VolunteerDao;
import com.shareplate.model.User;
import com.shareplate.model.Donor;
import com.shareplate.model.Ngo;
import com.shareplate.model.Volunteer;
import com.shareplate.util.PasswordUtil;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private UserDao userDao;
    private DonorDao donorDao;
    private NgoDao ngoDao;
    private VolunteerDao volunteerDao;

    public AuthService() {
        this.userDao = new UserDao();
        this.donorDao = new DonorDao();
        this.ngoDao = new NgoDao();
        this.volunteerDao = new VolunteerDao();
    }

    public User login(String email, String password) {
        if (email == null || password == null) {
            throw new ServiceException("Email and password are required");
        }
        User user = userDao.findByEmail(email.trim());
        if (user == null) {
            throw new ServiceException("Invalid email or password");
        }
        if (!PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            throw new ServiceException("Invalid email or password");
        }
        if (!"ACTIVE".equals(user.getAccountStatus())) {
            throw new ServiceException("Account is suspended or inactive");
        }
        return user;
    }

    public User register(String fullName, String email, String password, String phone, String role) {
        if (fullName == null || email == null || password == null || role == null) {
            throw new ServiceException("Full name, email, password, and role are required");
        }
        User existing = userDao.findByEmail(email.trim());
        if (existing != null) {
            throw new ServiceException("Email is already registered", 409);
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        user.setPhone(phone);
        user.setRole(role.toUpperCase());
        user.setAccountStatus("ACTIVE");

        int userId = userDao.create(user);
        if (userId < 0) {
            throw new ServiceException("Failed to create user account");
        }
        user.setUserId(userId);
        return user;
    }

    public User getCurrentUser(int userId) {
        User user = userDao.findById(userId);
        if (user == null) {
            throw new ServiceException("User not found", 404);
        }
        return user;
    }

    /** Returns user info plus role-specific profile as a combined Map for JSON serialization */
    public Map<String, Object> getCurrentUserWithProfile(int userId) {
        User user = getCurrentUser(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getUserId());
        result.put("fullName", user.getFullName());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("role", user.getRole());
        result.put("accountStatus", user.getAccountStatus());
        result.put("createdAt", user.getCreatedAt());

        switch (user.getRole()) {
            case "DONOR":
                Donor donor = donorDao.findById(userId);
                if (donor != null) {
                    result.put("organizationName", donor.getOrganizationName());
                    result.put("donorType", donor.getDonorType());
                    result.put("address", donor.getAddress());
                    result.put("city", donor.getCity());
                }
                break;
            case "NGO":
                Ngo ngo = ngoDao.findById(userId);
                if (ngo != null) {
                    result.put("organizationName", ngo.getOrganizationName());
                    result.put("registrationNumber", ngo.getRegistrationNumber());
                    result.put("serviceArea", ngo.getServiceArea());
                    result.put("approvalStatus", ngo.getApprovalStatus());
                    result.put("reviewedAt", ngo.getReviewedAt());
                }
                break;
            case "VOLUNTEER":
                Volunteer vol = volunteerDao.findById(userId);
                if (vol != null) {
                    result.put("availabilityStatus", vol.getAvailabilityStatus());
                    result.put("serviceArea", vol.getServiceArea());
                }
                break;
        }
        return result;
    }
}
