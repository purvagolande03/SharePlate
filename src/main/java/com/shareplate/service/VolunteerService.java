package com.shareplate.service;

import com.shareplate.dao.VolunteerDao;
import com.shareplate.model.Volunteer;
import java.util.List;

public class VolunteerService {
    private VolunteerDao volunteerDao;

    public VolunteerService() {
        this.volunteerDao = new VolunteerDao();
    }

    public Volunteer getVolunteer(int volunteerId) {
        Volunteer volunteer = volunteerDao.findById(volunteerId);
        if (volunteer == null) {
            throw new ServiceException("Volunteer not found", 404);
        }
        return volunteer;
    }

    public List<Volunteer> getAllVolunteers() {
        return volunteerDao.findAll();
    }

    public List<Volunteer> getAvailableVolunteers() {
        return volunteerDao.findByAvailability("AVAILABLE");
    }

    public Volunteer createVolunteer(int userId, String serviceArea) {
        Volunteer volunteer = new Volunteer();
        volunteer.setVolunteerId(userId);
        volunteer.setServiceArea(serviceArea != null ? serviceArea : "");
        volunteer.setAvailabilityStatus("AVAILABLE");
        volunteerDao.create(volunteer);
        return volunteerDao.findById(userId);
    }

    public Volunteer updateVolunteer(int volunteerId, int requestingUserId, String availability, String serviceArea) {
        Volunteer volunteer = getVolunteer(volunteerId);
        if (volunteer.getUser() != null && volunteer.getUser().getUserId() != requestingUserId
                && volunteerId != requestingUserId) {
            throw new ServiceException("Unauthorized to update this volunteer", 403);
        }

        if (availability != null && !availability.trim().isEmpty()) {
            volunteer.setAvailabilityStatus(availability);
        }
        if (serviceArea != null && !serviceArea.trim().isEmpty()) {
            volunteer.setServiceArea(serviceArea);
        }

        volunteerDao.update(volunteer);
        return volunteerDao.findById(volunteerId);
    }

    public void updateAvailability(int volunteerId, String availability) {
        Volunteer volunteer = getVolunteer(volunteerId);
        volunteer.setAvailabilityStatus(availability);
        volunteerDao.update(volunteer);
    }

    public void deleteVolunteer(int volunteerId, int requestingUserId) {
        Volunteer volunteer = getVolunteer(volunteerId);
        if (volunteer.getUser() != null && volunteer.getUser().getUserId() != requestingUserId
                && volunteerId != requestingUserId) {
            throw new ServiceException("Unauthorized to delete this volunteer", 403);
        }
        volunteerDao.delete(volunteerId);
    }
}
