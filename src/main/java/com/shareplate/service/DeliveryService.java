package com.shareplate.service;

import com.shareplate.dao.DeliveryDao;
import com.shareplate.model.Delivery;
import com.shareplate.model.FoodRequest;
import com.shareplate.model.Volunteer;
import java.time.LocalDateTime;
import java.util.List;

public class DeliveryService {
    private DeliveryDao deliveryDao;
    private RequestService requestService;
    private VolunteerService volunteerService;
    private ActivityLogService logService;

    public DeliveryService() {
        this.deliveryDao = new DeliveryDao();
        this.requestService = new RequestService();
        this.volunteerService = new VolunteerService();
        this.logService = new ActivityLogService();
    }

    public Delivery getDelivery(int deliveryId) {
        Delivery delivery = deliveryDao.findById(deliveryId);
        if (delivery == null) {
            throw new ServiceException("Delivery not found", 404);
        }
        return delivery;
    }

    public List<Delivery> getAllDeliveries() {
        return deliveryDao.findAll();
    }

    public List<Delivery> getDeliveriesByVolunteer(int volunteerId) {
        return deliveryDao.findByVolunteerId(volunteerId);
    }

    public List<Delivery> getDeliveriesByStatus(String status) {
        return deliveryDao.findByStatus(status);
    }

    public Delivery assignDelivery(int requestId, int volunteerId, LocalDateTime scheduledPickup) {
        FoodRequest request = requestService.getRequest(requestId);
        if (!"APPROVED".equals(request.getStatus())) {
            throw new ServiceException("Can only assign deliveries for APPROVED requests");
        }

        Volunteer volunteer = volunteerService.getVolunteer(volunteerId);
        if (!"AVAILABLE".equals(volunteer.getAvailabilityStatus())) {
            throw new ServiceException("Volunteer is not available");
        }

        if (deliveryDao.hasActiveDelivery(requestId)) {
            throw new ServiceException("An active delivery already exists for this request", 409);
        }

        Delivery delivery = new Delivery();
        delivery.setRequestId(requestId);
        delivery.setVolunteerId(volunteerId);
        delivery.setScheduledPickup(scheduledPickup);
        delivery.setStatus("ASSIGNED");

        int id = deliveryDao.create(delivery);
        delivery.setDeliveryId(id);

        volunteerService.updateAvailability(volunteerId, "BUSY");
        logService.log(volunteerId, "DELIVERY_ASSIGNED", "DELIVERY", id);

        return delivery;
    }

    public void acceptDelivery(int deliveryId, int requestingVolunteerId) {
        Delivery delivery = getDelivery(deliveryId);
        if (delivery.getVolunteerId() != requestingVolunteerId) {
            throw new ServiceException("Unauthorized to accept this delivery", 403);
        }
        if (!"ASSIGNED".equals(delivery.getStatus())) {
            throw new ServiceException("Delivery is not in ASSIGNED status");
        }

        delivery.setStatus("ACCEPTED");
        deliveryDao.update(delivery);
        logService.log(requestingVolunteerId, "DELIVERY_ACCEPTED", "DELIVERY", deliveryId);
    }

    public void declineDelivery(int deliveryId, int requestingVolunteerId, String reason) {
        Delivery delivery = getDelivery(deliveryId);
        if (delivery.getVolunteerId() != requestingVolunteerId) {
            throw new ServiceException("Unauthorized to decline this delivery", 403);
        }
        if (!"ASSIGNED".equals(delivery.getStatus())) {
            throw new ServiceException("Delivery is not in ASSIGNED status");
        }

        delivery.setStatus("DECLINED");
        delivery.setFailureReason(reason);
        deliveryDao.update(delivery);

        volunteerService.updateAvailability(requestingVolunteerId, "AVAILABLE");
        logService.log(requestingVolunteerId, "DELIVERY_DECLINED", "DELIVERY", deliveryId);
    }

    public void pickupDelivery(int deliveryId, int requestingVolunteerId) {
        Delivery delivery = getDelivery(deliveryId);
        if (delivery.getVolunteerId() != requestingVolunteerId) {
            throw new ServiceException("Unauthorized to update this delivery", 403);
        }
        if (!"ACCEPTED".equals(delivery.getStatus())) {
            throw new ServiceException("Delivery must be ACCEPTED before pickup");
        }

        delivery.setStatus("PICKED_UP");
        delivery.setPickedUpAt(LocalDateTime.now());
        deliveryDao.update(delivery);
        logService.log(requestingVolunteerId, "DELIVERY_PICKED_UP", "DELIVERY", deliveryId);
    }

    public void completeDelivery(int deliveryId, int requestingVolunteerId) {
        Delivery delivery = getDelivery(deliveryId);
        if (delivery.getVolunteerId() != requestingVolunteerId) {
            throw new ServiceException("Unauthorized to complete this delivery", 403);
        }
        if (!"PICKED_UP".equals(delivery.getStatus())) {
            throw new ServiceException("Delivery must be PICKED_UP before it can be completed");
        }

        delivery.setStatus("DELIVERED");
        delivery.setDeliveredAt(LocalDateTime.now());
        deliveryDao.update(delivery);

        requestService.fulfillRequest(delivery.getRequestId());
        volunteerService.updateAvailability(requestingVolunteerId, "AVAILABLE");
        logService.log(requestingVolunteerId, "DELIVERY_COMPLETED", "DELIVERY", deliveryId);
    }

    public void failDelivery(int deliveryId, int requestingVolunteerId, String reason) {
        Delivery delivery = getDelivery(deliveryId);
        if (delivery.getVolunteerId() != requestingVolunteerId) {
            throw new ServiceException("Unauthorized to update this delivery", 403);
        }
        if (!"ACCEPTED".equals(delivery.getStatus()) && !"PICKED_UP".equals(delivery.getStatus())) {
            throw new ServiceException("Delivery is not in ACCEPTED or PICKED_UP status");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new ServiceException("Reason for failure is required");
        }

        delivery.setStatus("FAILED");
        delivery.setFailureReason(reason);
        deliveryDao.update(delivery);

        volunteerService.updateAvailability(requestingVolunteerId, "AVAILABLE");
        logService.log(requestingVolunteerId, "DELIVERY_FAILED", "DELIVERY", deliveryId);
    }
}
