package com.shareplate.service;

public class ServiceException extends RuntimeException {
    private int statusCode;

    public ServiceException(String message) {
        super(message);
        this.statusCode = 400; // Default bad request
    }

    public ServiceException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
