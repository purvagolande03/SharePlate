-- SharePlate Database Schema
-- Food Donation & Redistribution Platform

CREATE DATABASE IF NOT EXISTS shareplate_db;
USE shareplate_db;

SET FOREIGN_KEY_CHECKS = 0;

-- Table 1: users - Central authentication and identity table
DROP TABLE IF EXISTS activity_logs;
DROP TABLE IF EXISTS deliveries;
DROP TABLE IF EXISTS food_requests;
DROP TABLE IF EXISTS food_donations;
DROP TABLE IF EXISTS volunteers;
DROP TABLE IF EXISTS ngos;
DROP TABLE IF EXISTS donors;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(15),
    role ENUM('ADMIN', 'DONOR', 'NGO', 'VOLUNTEER') NOT NULL,
    account_status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role),
    INDEX idx_users_status (account_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table 2: donors - Extended profile for donor users
CREATE TABLE donors (
    donor_id INT PRIMARY KEY,
    organization_name VARCHAR(150) NOT NULL,
    donor_type ENUM('RESTAURANT', 'CAFE', 'CATERER', 'HOTEL', 'SUPERMARKET', 'INDIVIDUAL', 'OTHER') NOT NULL DEFAULT 'OTHER',
    address VARCHAR(300),
    city VARCHAR(100),
    CONSTRAINT fk_donors_user FOREIGN KEY (donor_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table 3: ngos - Extended profile for NGO users
CREATE TABLE ngos (
    ngo_id INT PRIMARY KEY,
    organization_name VARCHAR(200) NOT NULL,
    registration_number VARCHAR(50),
    service_area VARCHAR(200),
    approval_status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    reviewed_at TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT fk_ngos_user FOREIGN KEY (ngo_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_ngos_approval (approval_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table 4: volunteers - Extended profile for volunteer users
CREATE TABLE volunteers (
    volunteer_id INT PRIMARY KEY,
    availability_status ENUM('AVAILABLE', 'BUSY', 'OFFLINE') NOT NULL DEFAULT 'AVAILABLE',
    service_area VARCHAR(200),
    CONSTRAINT fk_volunteers_user FOREIGN KEY (volunteer_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_volunteers_availability (availability_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table 5: food_donations - Food listings published by donors
CREATE TABLE food_donations (
    donation_id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT NOT NULL,
    food_name VARCHAR(150) NOT NULL,
    category ENUM('COOKED_MEALS', 'VEGETABLES', 'FRUITS', 'BREAD', 'PACKAGED_FOOD', 'BAKERY', 'DAIRY', 'BEVERAGES', 'OTHER') NOT NULL,
    description TEXT,
    quantity DECIMAL(10,2) NOT NULL CHECK (quantity > 0),
    unit ENUM('KG', 'LITRES', 'PIECES', 'PLATES', 'PACKETS', 'BOXES') NOT NULL DEFAULT 'KG',
    prepared_at DATETIME NOT NULL,
    safe_until DATETIME NOT NULL,
    pickup_address VARCHAR(300) NOT NULL,
    storage_notes VARCHAR(500),
    status ENUM('AVAILABLE', 'PARTIALLY_ALLOCATED', 'FULLY_ALLOCATED', 'EXPIRED', 'WITHDRAWN') NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_donations_donor FOREIGN KEY (donor_id) REFERENCES donors(donor_id) ON DELETE RESTRICT,
    CONSTRAINT chk_safe_after_prepared CHECK (safe_until > prepared_at),
    INDEX idx_donations_status (status),
    INDEX idx_donations_category (category),
    INDEX idx_donations_donor (donor_id),
    INDEX idx_donations_safe_until (safe_until)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table 6: food_requests - NGO requests for food donations
CREATE TABLE food_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    donation_id INT NOT NULL,
    ngo_id INT NOT NULL,
    requested_quantity DECIMAL(10,2) NOT NULL CHECK (requested_quantity > 0),
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED', 'FULFILLED') NOT NULL DEFAULT 'PENDING',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_requests_donation FOREIGN KEY (donation_id) REFERENCES food_donations(donation_id) ON DELETE RESTRICT,
    CONSTRAINT fk_requests_ngo FOREIGN KEY (ngo_id) REFERENCES ngos(ngo_id) ON DELETE RESTRICT,
    INDEX idx_requests_status (status),
    INDEX idx_requests_donation (donation_id),
    INDEX idx_requests_ngo (ngo_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table 7: deliveries - Pickup and delivery tracking
CREATE TABLE deliveries (
    delivery_id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL,
    volunteer_id INT NOT NULL,
    scheduled_pickup DATETIME,
    picked_up_at DATETIME NULL DEFAULT NULL,
    delivered_at DATETIME NULL DEFAULT NULL,
    status ENUM('ASSIGNED', 'ACCEPTED', 'PICKED_UP', 'DELIVERED', 'FAILED', 'CANCELLED', 'DECLINED') NOT NULL DEFAULT 'ASSIGNED',
    failure_reason VARCHAR(500) NULL DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_deliveries_request FOREIGN KEY (request_id) REFERENCES food_requests(request_id) ON DELETE RESTRICT,
    CONSTRAINT fk_deliveries_volunteer FOREIGN KEY (volunteer_id) REFERENCES volunteers(volunteer_id) ON DELETE RESTRICT,
    INDEX idx_deliveries_status (status),
    INDEX idx_deliveries_volunteer (volunteer_id),
    INDEX idx_deliveries_request (request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table 8: activity_logs - Audit trail for platform actions
CREATE TABLE activity_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_logs_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_logs_user (user_id),
    INDEX idx_logs_entity (entity_type, entity_id),
    INDEX idx_logs_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Data Insertion

-- 1. Users
INSERT INTO users (user_id, full_name, email, password_hash, phone, role, account_status) VALUES 
(1, 'Rajesh Kumar', 'admin@shareplate.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543210', 'ADMIN', 'ACTIVE'),
(2, 'Priya Sharma', 'priya.sharma@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543211', 'DONOR', 'ACTIVE'),
(3, 'Amit Patel', 'amit.patel@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543212', 'DONOR', 'ACTIVE'),
(4, 'Sunita Deshmukh', 'sunita.d@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543213', 'DONOR', 'ACTIVE'),
(5, 'Vikram Joshi', 'vikram.j@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543214', 'DONOR', 'ACTIVE'),
(6, 'Meera Kulkarni', 'meera.k@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543215', 'DONOR', 'ACTIVE'),
(7, 'Rohit Gaikwad', 'rohit.g@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543216', 'DONOR', 'ACTIVE'),
(8, 'Anjali Bhosale', 'anjali.b@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543217', 'DONOR', 'ACTIVE'),
(9, 'Deepak Sawant', 'deepak.s@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543218', 'DONOR', 'ACTIVE'),
(10, 'Ravi Patil', 'ravi.patil@feedindia.org', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543219', 'NGO', 'ACTIVE'),
(11, 'Neha Deshpande', 'neha.d@annapoorna.org', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543220', 'NGO', 'ACTIVE'),
(12, 'Sanjay More', 'sanjay.m@foodforall.org', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543221', 'NGO', 'ACTIVE'),
(13, 'Kavita Jadhav', 'kavita.j@hungerfree.org', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543222', 'NGO', 'ACTIVE'),
(14, 'Arjun Shinde', 'arjun.s@mealsofhope.org', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543223', 'NGO', 'ACTIVE'),
(15, 'Siddharth Pawar', 'siddharth.p@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543224', 'VOLUNTEER', 'ACTIVE'),
(16, 'Pooja Rane', 'pooja.r@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543225', 'VOLUNTEER', 'ACTIVE'),
(17, 'Akash Chavan', 'akash.c@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543226', 'VOLUNTEER', 'ACTIVE'),
(18, 'Ritika Nair', 'ritika.n@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543227', 'VOLUNTEER', 'ACTIVE'),
(19, 'Manish Thorat', 'manish.t@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543228', 'VOLUNTEER', 'ACTIVE'),
(20, 'Divya Kadam', 'divya.k@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543229', 'VOLUNTEER', 'ACTIVE'),
(21, 'Omkar Mane', 'omkar.m@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543230', 'VOLUNTEER', 'ACTIVE'),
(22, 'Sneha Ghosh', 'sneha.g@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543231', 'VOLUNTEER', 'ACTIVE'),
(23, 'Varun Pillai', 'varun.p@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543232', 'VOLUNTEER', 'ACTIVE'),
(24, 'Tanvi Kale', 'tanvi.k@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+919876543233', 'VOLUNTEER', 'ACTIVE');

-- 2. Donors
INSERT INTO donors (donor_id, organization_name, donor_type, address, city) VALUES 
(2, 'Sharma''s Kitchen', 'RESTAURANT', 'Andheri West', 'Mumbai'),
(3, 'Green Garden Cafe', 'CAFE', 'Koregaon Park', 'Pune'),
(4, 'Royal Caterers', 'CATERER', 'Dharampeth', 'Nagpur'),
(5, 'Hotel Maharaja', 'HOTEL', 'Juhu', 'Mumbai'),
(6, 'Fresh Mart', 'SUPERMARKET', 'Thane West', 'Thane'),
(7, 'Taste of India', 'RESTAURANT', 'FC Road', 'Pune'),
(8, 'Sweet Delights Bakery', 'CAFE', 'College Road', 'Nashik'),
(9, 'Sawant Farms', 'INDIVIDUAL', 'Panhala', 'Kolhapur');

-- 3. NGOs
INSERT INTO ngos (ngo_id, organization_name, registration_number, service_area, approval_status, reviewed_at) VALUES 
(10, 'Feed India Foundation', 'NGOF001', 'Mumbai & Thane', 'APPROVED', CURRENT_TIMESTAMP),
(11, 'Annapoorna Trust', 'NGOA002', 'Pune & Pimpri-Chinchwad', 'APPROVED', CURRENT_TIMESTAMP),
(12, 'Food For All NGO', 'NGOF003', 'Mumbai & Navi Mumbai', 'APPROVED', CURRENT_TIMESTAMP),
(13, 'Hunger Free Maharashtra', 'NGOH004', 'Nagpur & Wardha', 'PENDING', NULL),
(14, 'Meals of Hope', 'NGOM005', 'Nashik & Ahmednagar', 'REJECTED', CURRENT_TIMESTAMP);

-- 4. Volunteers
INSERT INTO volunteers (volunteer_id, availability_status, service_area) VALUES 
(15, 'AVAILABLE', 'Mumbai'),
(16, 'AVAILABLE', 'Pune'),
(17, 'BUSY', 'Mumbai'),
(18, 'AVAILABLE', 'Thane'),
(19, 'OFFLINE', 'Nagpur'),
(20, 'AVAILABLE', 'Pune'),
(21, 'BUSY', 'Nashik'),
(22, 'AVAILABLE', 'Mumbai'),
(23, 'AVAILABLE', 'Kolhapur'),
(24, 'OFFLINE', 'Pune');

-- 5. Food Donations
INSERT INTO food_donations (donation_id, donor_id, food_name, category, description, quantity, unit, prepared_at, safe_until, pickup_address, storage_notes, status) VALUES 
(1, 2, 'Paneer Butter Masala', 'COOKED_MEALS', 'Freshly prepared restaurant-style paneer dish', 25.00, 'PLATES', '2024-01-15 10:00:00', '2024-01-15 18:00:00', 'Sharma Kitchen, Andheri West, Mumbai', 'Keep refrigerated', 'FULLY_ALLOCATED'),
(2, 3, 'Organic Salad Mix', 'VEGETABLES', 'Fresh organic vegetable salad mix', 15.00, 'KG', '2024-01-15 08:00:00', '2024-01-16 08:00:00', 'Green Garden Cafe, Koregaon Park, Pune', 'Store in cool place', 'AVAILABLE'),
(3, 4, 'Wedding Buffet Surplus', 'COOKED_MEALS', 'Mixed vegetarian dishes from wedding catering', 50.00, 'PLATES', '2024-01-14 19:00:00', '2024-01-15 06:00:00', 'Royal Caterers, Dharampeth, Nagpur', 'Consume immediately', 'EXPIRED'),
(4, 5, 'Breakfast Buffet Items', 'COOKED_MEALS', 'Idli, dosa, upma, poha from morning buffet', 30.00, 'PLATES', '2024-01-16 07:00:00', '2024-01-16 14:00:00', 'Hotel Maharaja, Juhu, Mumbai', 'Best consumed fresh', 'AVAILABLE'),
(5, 6, 'Fresh Fruits Assortment', 'FRUITS', 'Apples, bananas, oranges - near sell-by date', 40.00, 'KG', '2024-01-15 06:00:00', '2024-01-18 06:00:00', 'Fresh Mart, Thane West', 'Room temperature', 'PARTIALLY_ALLOCATED'),
(6, 7, 'Dal Khichdi', 'COOKED_MEALS', 'Nutritious dal khichdi prepared for lunch service', 20.00, 'KG', '2024-01-16 11:00:00', '2024-01-16 20:00:00', 'Taste of India, FC Road, Pune', 'Keep warm', 'AVAILABLE'),
(7, 8, 'Assorted Bread Loaves', 'BREAD', 'Whole wheat, multigrain, and white bread loaves', 30.00, 'PIECES', '2024-01-16 05:00:00', '2024-01-18 05:00:00', 'Sweet Delights Bakery, College Road, Nashik', 'Store in dry place', 'AVAILABLE'),
(8, 9, 'Fresh Vegetables Basket', 'VEGETABLES', 'Tomatoes, onions, potatoes, carrots from farm', 60.00, 'KG', '2024-01-16 06:00:00', '2024-01-19 06:00:00', 'Sawant Farms, Panhala, Kolhapur', 'Cool dry storage', 'AVAILABLE'),
(9, 2, 'Butter Naan and Roti', 'BREAD', 'Freshly baked naan and roti from tandoor', 50.00, 'PIECES', '2024-01-16 12:00:00', '2024-01-16 22:00:00', 'Sharma Kitchen, Andheri West, Mumbai', 'Best consumed warm', 'PARTIALLY_ALLOCATED'),
(10, 5, 'Packaged Snacks', 'PACKAGED_FOOD', 'Chips, namkeen, biscuit packets', 100.00, 'PACKETS', '2024-01-10 00:00:00', '2024-03-10 00:00:00', 'Hotel Maharaja, Juhu, Mumbai', 'Room temperature', 'AVAILABLE'),
(11, 8, 'Cupcakes and Pastries', 'BAKERY', 'Assorted cupcakes and cream pastries', 24.00, 'PIECES', '2024-01-16 09:00:00', '2024-01-17 09:00:00', 'Sweet Delights Bakery, College Road, Nashik', 'Refrigerate', 'AVAILABLE'),
(12, 3, 'Cold Pressed Juices', 'BEVERAGES', 'Orange, apple, and mixed fruit juices', 20.00, 'LITRES', '2024-01-16 07:00:00', '2024-01-17 07:00:00', 'Green Garden Cafe, Koregaon Park, Pune', 'Keep refrigerated', 'AVAILABLE'),
(13, 6, 'Milk and Curd', 'DAIRY', 'Fresh pasteurized milk and homemade curd', 15.00, 'LITRES', '2024-01-16 05:00:00', '2024-01-17 17:00:00', 'Fresh Mart, Thane West', 'Must refrigerate', 'AVAILABLE'),
(14, 7, 'Veg Biryani', 'COOKED_MEALS', 'Aromatic vegetable biryani with raita', 35.00, 'KG', '2024-01-16 12:00:00', '2024-01-16 23:00:00', 'Taste of India, FC Road, Pune', 'Keep warm or refrigerate', 'FULLY_ALLOCATED'),
(15, 4, 'Party Snacks Platter', 'PACKAGED_FOOD', 'Samosa, kachori, vada pav from party order', 40.00, 'PIECES', '2024-01-16 16:00:00', '2024-01-17 04:00:00', 'Royal Caterers, Dharampeth, Nagpur', 'Consume within hours', 'WITHDRAWN');

-- 6. Food Requests
INSERT INTO food_requests (request_id, donation_id, ngo_id, requested_quantity, request_date, status) VALUES 
(1, 1, 10, 25.00, '2024-01-15 11:00:00', 'FULFILLED'),
(2, 5, 10, 15.00, '2024-01-15 12:00:00', 'APPROVED'),
(3, 2, 11, 10.00, '2024-01-15 14:00:00', 'PENDING'),
(4, 4, 12, 20.00, '2024-01-16 08:00:00', 'APPROVED'),
(5, 9, 10, 30.00, '2024-01-16 13:00:00', 'APPROVED'),
(6, 6, 11, 15.00, '2024-01-16 12:00:00', 'PENDING'),
(7, 14, 12, 35.00, '2024-01-16 13:00:00', 'FULFILLED'),
(8, 7, 10, 20.00, '2024-01-16 14:00:00', 'PENDING'),
(9, 8, 11, 30.00, '2024-01-16 15:00:00', 'APPROVED'),
(10, 10, 12, 50.00, '2024-01-16 09:00:00', 'PENDING'),
(11, 13, 10, 10.00, '2024-01-16 16:00:00', 'REJECTED'),
(12, 12, 11, 15.00, '2024-01-16 17:00:00', 'CANCELLED');

-- 7. Deliveries
INSERT INTO deliveries (delivery_id, request_id, volunteer_id, scheduled_pickup, picked_up_at, delivered_at, status, failure_reason) VALUES 
(1, 1, 15, '2024-01-15 14:00:00', '2024-01-15 14:30:00', '2024-01-15 15:45:00', 'DELIVERED', NULL),
(2, 2, 17, '2024-01-16 10:00:00', '2024-01-16 10:15:00', NULL, 'PICKED_UP', NULL),
(3, 4, 15, '2024-01-16 11:00:00', NULL, NULL, 'ACCEPTED', NULL),
(4, 5, 22, '2024-01-16 15:00:00', NULL, NULL, 'ASSIGNED', NULL),
(5, 7, 16, '2024-01-16 14:00:00', '2024-01-16 14:20:00', '2024-01-16 15:30:00', 'DELIVERED', NULL),
(6, 9, 18, '2024-01-16 17:00:00', NULL, NULL, 'ASSIGNED', NULL),
(7, 4, 21, '2024-01-16 11:00:00', NULL, NULL, 'DECLINED', 'Vehicle breakdown'),
(8, 1, 23, '2024-01-15 14:00:00', '2024-01-15 14:10:00', NULL, 'FAILED', 'Recipient location was closed');

-- 8. Activity Logs
INSERT INTO activity_logs (log_id, user_id, action, entity_type, entity_id, created_at) VALUES 
(1, 1, 'NGO_APPROVED', 'NGO', 10, '2024-01-10 10:00:00'),
(2, 2, 'DONATION_CREATED', 'FOOD_DONATION', 1, '2024-01-15 10:05:00'),
(3, 10, 'REQUEST_SUBMITTED', 'FOOD_REQUEST', 1, '2024-01-15 11:00:00'),
(4, 15, 'DELIVERY_ASSIGNED', 'DELIVERY', 1, '2024-01-15 12:00:00'),
(5, 15, 'DELIVERY_COMPLETED', 'DELIVERY', 1, '2024-01-15 15:45:00'),
(6, 3, 'DONATION_CREATED', 'FOOD_DONATION', 2, '2024-01-15 08:30:00'),
(7, 4, 'DONATION_CREATED', 'FOOD_DONATION', 3, '2024-01-14 19:30:00'),
(8, 11, 'REQUEST_SUBMITTED', 'FOOD_REQUEST', 3, '2024-01-15 14:00:00'),
(9, 1, 'NGO_APPROVED', 'NGO', 11, '2024-01-11 11:00:00'),
(10, 1, 'NGO_REJECTED', 'NGO', 14, '2024-01-12 12:00:00'),
(11, 4, 'DONATION_WITHDRAWN', 'FOOD_DONATION', 15, '2024-01-16 16:30:00'),
(12, 12, 'REQUEST_SUBMITTED', 'FOOD_REQUEST', 4, '2024-01-16 08:00:00'),
(13, 21, 'DELIVERY_DECLINED', 'DELIVERY', 7, '2024-01-16 10:30:00'),
(14, 23, 'DELIVERY_FAILED', 'DELIVERY', 8, '2024-01-15 15:00:00'),
(15, 16, 'DELIVERY_COMPLETED', 'DELIVERY', 5, '2024-01-16 15:30:00');
