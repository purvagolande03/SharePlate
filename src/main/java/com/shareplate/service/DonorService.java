package com.shareplate.service;

import com.shareplate.dao.DonorDao;
import com.shareplate.model.Donor;
import java.util.List;

public class DonorService {
    private DonorDao donorDao;

    public DonorService() {
        this.donorDao = new DonorDao();
    }

    public Donor getDonor(int donorId) {
        Donor donor = donorDao.findById(donorId);
        if (donor == null) {
            throw new ServiceException("Donor not found", 404);
        }
        return donor;
    }

    public List<Donor> getAllDonors() {
        return donorDao.findAll();
    }

    public Donor createDonor(int userId, String orgName, String type, String address, String city) {
        Donor donor = new Donor();
        donor.setDonorId(userId);
        donor.setOrganizationName(orgName != null ? orgName : "");
        donor.setDonorType(type != null ? type : "OTHER");
        donor.setAddress(address);
        donor.setCity(city);
        donorDao.create(donor);
        return donorDao.findById(userId);
    }

    public Donor updateDonor(int donorId, int requestingUserId, String orgName, String type, String address, String city) {
        Donor donor = getDonor(donorId);
        if (donor.getUser() != null && donor.getUser().getUserId() != requestingUserId
                && donorId != requestingUserId) {
            throw new ServiceException("Unauthorized to update this donor", 403);
        }

        if (orgName != null) donor.setOrganizationName(orgName);
        if (type != null) donor.setDonorType(type);
        if (address != null) donor.setAddress(address);
        if (city != null) donor.setCity(city);

        donorDao.update(donor);
        return donorDao.findById(donorId);
    }

    public void deleteDonor(int donorId, int requestingUserId) {
        Donor donor = getDonor(donorId);
        if (donor.getUser() != null && donor.getUser().getUserId() != requestingUserId
                && donorId != requestingUserId) {
            throw new ServiceException("Unauthorized to delete this donor", 403);
        }
        donorDao.delete(donorId);
    }
}
