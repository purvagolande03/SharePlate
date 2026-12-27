package com.shareplate.model;

import java.math.BigDecimal;
import java.util.Map;

public class DashboardStats {
    private int totalDonors;
    private int approvedNgos;
    private int availableDonations;
    private int pendingRequests;
    private int activeDeliveries;
    private int completedDeliveries;
    private BigDecimal totalQuantityDonated;
    private BigDecimal totalQuantityDelivered;
    private int failedDeliveries;
    private int totalDonations;
    private int acceptedRequests;

    private Map<String, Integer> donationsByCategory;
    private Map<String, Integer> deliveryStatusDistribution;

    public DashboardStats() {}

    public int getTotalDonors() {
        return totalDonors;
    }

    public void setTotalDonors(int totalDonors) {
        this.totalDonors = totalDonors;
    }

    public int getApprovedNgos() {
        return approvedNgos;
    }

    public void setApprovedNgos(int approvedNgos) {
        this.approvedNgos = approvedNgos;
    }

    public int getAvailableDonations() {
        return availableDonations;
    }

    public void setAvailableDonations(int availableDonations) {
        this.availableDonations = availableDonations;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(int pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public int getActiveDeliveries() {
        return activeDeliveries;
    }

    public void setActiveDeliveries(int activeDeliveries) {
        this.activeDeliveries = activeDeliveries;
    }

    public int getCompletedDeliveries() {
        return completedDeliveries;
    }

    public void setCompletedDeliveries(int completedDeliveries) {
        this.completedDeliveries = completedDeliveries;
    }

    public BigDecimal getTotalQuantityDonated() {
        return totalQuantityDonated;
    }

    public void setTotalQuantityDonated(BigDecimal totalQuantityDonated) {
        this.totalQuantityDonated = totalQuantityDonated;
    }

    public BigDecimal getTotalQuantityDelivered() {
        return totalQuantityDelivered;
    }

    public void setTotalQuantityDelivered(BigDecimal totalQuantityDelivered) {
        this.totalQuantityDelivered = totalQuantityDelivered;
    }

    public int getFailedDeliveries() {
        return failedDeliveries;
    }

    public void setFailedDeliveries(int failedDeliveries) {
        this.failedDeliveries = failedDeliveries;
    }

    public int getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(int totalDonations) {
        this.totalDonations = totalDonations;
    }

    public int getAcceptedRequests() {
        return acceptedRequests;
    }

    public void setAcceptedRequests(int acceptedRequests) {
        this.acceptedRequests = acceptedRequests;
    }

    public Map<String, Integer> getDonationsByCategory() {
        return donationsByCategory;
    }

    public void setDonationsByCategory(Map<String, Integer> donationsByCategory) {
        this.donationsByCategory = donationsByCategory;
    }

    public Map<String, Integer> getDeliveryStatusDistribution() {
        return deliveryStatusDistribution;
    }

    public void setDeliveryStatusDistribution(Map<String, Integer> deliveryStatusDistribution) {
        this.deliveryStatusDistribution = deliveryStatusDistribution;
    }
}
