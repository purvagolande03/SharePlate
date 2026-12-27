package com.shareplate.service;

import com.shareplate.dao.NgoDao;
import com.shareplate.model.Ngo;
import java.util.List;

public class NgoService {
    private NgoDao ngoDao;

    public NgoService() {
        this.ngoDao = new NgoDao();
    }

    public Ngo getNgo(int ngoId) {
        Ngo ngo = ngoDao.findById(ngoId);
        if (ngo == null) {
            throw new ServiceException("NGO not found", 404);
        }
        return ngo;
    }

    public List<Ngo> getAllNgos() {
        return ngoDao.findAll();
    }

    public List<Ngo> getNgosByApprovalStatus(String status) {
        return ngoDao.findByApprovalStatus(status);
    }

    public Ngo createNgo(int userId, String orgName, String regNumber, String serviceArea) {
        Ngo ngo = new Ngo();
        ngo.setNgoId(userId);
        ngo.setOrganizationName(orgName != null ? orgName : "");
        ngo.setRegistrationNumber(regNumber);
        ngo.setServiceArea(serviceArea);
        ngo.setApprovalStatus("PENDING");
        ngoDao.create(ngo);
        return ngoDao.findById(userId);
    }

    public Ngo updateNgo(int ngoId, int requestingUserId, String orgName, String regNumber, String serviceArea) {
        Ngo ngo = getNgo(ngoId);
        if (ngo.getUser() != null && ngo.getUser().getUserId() != requestingUserId
                && ngoId != requestingUserId) {
            throw new ServiceException("Unauthorized to update this NGO", 403);
        }
        if (orgName != null) ngo.setOrganizationName(orgName);
        if (regNumber != null) ngo.setRegistrationNumber(regNumber);
        if (serviceArea != null) ngo.setServiceArea(serviceArea);
        ngoDao.update(ngo);
        return ngoDao.findById(ngoId);
    }

    public void approveNgo(int ngoId, String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new ServiceException("Status must be APPROVED or REJECTED");
        }
        ngoDao.updateApprovalStatus(ngoId, status);
    }

    public void deleteNgo(int ngoId, int requestingUserId) {
        Ngo ngo = getNgo(ngoId);
        if (ngo.getUser() != null && ngo.getUser().getUserId() != requestingUserId
                && ngoId != requestingUserId) {
            throw new ServiceException("Unauthorized to delete this NGO", 403);
        }
        ngoDao.delete(ngoId);
    }

    public boolean isApproved(int ngoId) {
        Ngo ngo = ngoDao.findById(ngoId);
        return ngo != null && "APPROVED".equals(ngo.getApprovalStatus());
    }
}
