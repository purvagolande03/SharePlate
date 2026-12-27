# 🍽️ SharePlate — Food Donation & Redistribution Platform

A full-stack web application that connects food donors (restaurants, cafes, caterers) with NGOs and volunteers to efficiently redistribute surplus food and reduce waste.

> **Note:** This is a DBMS course demonstration project. All data shown is sample/demo data for educational purposes.

![Java](https://img.shields.io/badge/Java-17-orange) ![MySQL](https://img.shields.io/badge/MySQL-8.0-blue) ![Jakarta](https://img.shields.io/badge/Jakarta_Servlet-6.0-green) ![JDBC](https://img.shields.io/badge/JDBC-✓-brightgreen) ![License](https://img.shields.io/badge/License-MIT-yellow)

---

## 📋 Table of Contents

- [Features](#-features)
- [Technology Stack](#-technology-stack)
- [Architecture](#-architecture)
- [Database Schema](#-database-schema)
- [Demo Credentials](#-demo-credentials)
- [Setup Instructions (Windows)](#-setup-instructions-windows)
- [API Documentation](#-api-documentation)
- [SQL Examples for DBMS Viva](#-sql-examples-for-dbms-viva)
- [Screenshots](#-screenshots)
- [Project Structure](#-project-structure)

---

## ✨ Features

### Four User Roles
| Role | Key Capabilities |
|------|-----------------|
| **Admin** | Platform-wide dashboard, manage donors/NGOs/volunteers, approve NGO registrations, assign deliveries, view activity logs |
| **Donor** | Create/edit/withdraw food donation listings, view requests for their donations, track delivery status |
| **NGO** | Browse available donations, submit food requests, track request and delivery progress |
| **Volunteer** | View assigned deliveries, accept/decline assignments, mark pickup/delivery/failure |

### Technical Highlights
- ✅ **Real JDBC MySQL Integration** — All data persists in MySQL via JDBC PreparedStatements
- ✅ **Transaction-Safe Allocation** — `SELECT ... FOR UPDATE` locking prevents concurrent over-allocation
- ✅ **BCrypt Password Hashing** — Secure password storage using industry-standard hashing
- ✅ **Session-Based Authentication** — Server-side sessions with role-based access control
- ✅ **HikariCP Connection Pool** — Production-grade database connection management
- ✅ **RESTful JSON API** — Complete CRUD endpoints with proper HTTP status codes
- ✅ **Professional UI** — Emerald green SaaS dashboard with responsive design
- ✅ **Input Validation** — Server-side validation prevents invalid data and SQL injection
- ✅ **Foreign Key Constraints** — Referential integrity enforced at the database level

---

## 🛠 Technology Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Jakarta Servlet 6.0 |
| Database | MySQL 8.0 Community Server |
| Connectivity | JDBC, MySQL Connector/J 8.3.0, HikariCP 5.1.0 |
| Security | BCrypt (jBCrypt 0.4), HTTP Sessions |
| Serialization | Jackson 2.17.0 |
| Server | Apache Tomcat 10.1 |
| Build | Apache Maven |
| Frontend | HTML5, CSS3, Vanilla JavaScript, Fetch API |
| Icons | Lucide Icons (CDN) |

---

## 🏗 Architecture

```
┌─────────────────────────────────────────────────┐
│                   FRONTEND                       │
│  HTML5 + CSS3 + Vanilla JavaScript + Fetch API   │
├─────────────────────────────────────────────────┤
│                  SERVLET LAYER                    │
│  Jakarta Servlets (REST API Endpoints)            │
├─────────────────────────────────────────────────┤
│         FILTER LAYER (Auth + CORS)                │
├─────────────────────────────────────────────────┤
│                 SERVICE LAYER                     │
│  Business Logic, Validation, Transactions         │
├─────────────────────────────────────────────────┤
│                   DAO LAYER                       │
│  JDBC PreparedStatements, ResultSet Mapping       │
├─────────────────────────────────────────────────┤
│              CONNECTION POOL                      │
│           HikariCP + MySQL Connector/J            │
├─────────────────────────────────────────────────┤
│                   MySQL 8.0                       │
│          shareplate_db (8 tables)                 │
└─────────────────────────────────────────────────┘
```

### Package Structure
```
com.shareplate
├── config/        # DatabaseConnection, AppContextListener
├── model/         # User, Donor, Ngo, Volunteer, FoodDonation, FoodRequest, Delivery, ActivityLog, DashboardStats
├── dao/           # UserDao, DonorDao, NgoDao, VolunteerDao, FoodDonationDao, FoodRequestDao, DeliveryDao, ActivityLogDao, DashboardDao
├── service/       # AuthService, DonorService, NgoService, VolunteerService, DonationService, RequestService, DeliveryService, ActivityLogService, DashboardService
├── servlet/       # AuthServlet, DonorServlet, NgoServlet, VolunteerServlet, DonationServlet, RequestServlet, DeliveryServlet, DashboardServlet, ActivityLogServlet
├── filter/        # AuthFilter, AuthorizationFilter, CorsFilter
└── util/          # PasswordUtil, JsonUtil, ValidationUtil
```

---

## 🗃 Database Schema

### ER Diagram

```mermaid
erDiagram
    users ||--o| donors : "1:1"
    users ||--o| ngos : "1:1"
    users ||--o| volunteers : "1:1"
    users ||--o{ activity_logs : "1:N"
    donors ||--o{ food_donations : "1:N"
    food_donations ||--o{ food_requests : "1:N"
    ngos ||--o{ food_requests : "1:N"
    food_requests ||--o{ deliveries : "1:N"
    volunteers ||--o{ deliveries : "1:N"

    users {
        int user_id PK
        varchar full_name
        varchar email UK
        varchar password_hash
        varchar phone
        enum role
        enum account_status
        timestamp created_at
    }

    donors {
        int donor_id PK_FK
        varchar organization_name
        enum donor_type
        varchar address
        varchar city
    }

    ngos {
        int ngo_id PK_FK
        varchar organization_name
        varchar registration_number
        varchar service_area
        enum approval_status
        timestamp reviewed_at
    }

    volunteers {
        int volunteer_id PK_FK
        enum availability_status
        varchar service_area
    }

    food_donations {
        int donation_id PK
        int donor_id FK
        varchar food_name
        enum category
        text description
        decimal quantity
        enum unit
        datetime prepared_at
        datetime safe_until
        varchar pickup_address
        enum status
    }

    food_requests {
        int request_id PK
        int donation_id FK
        int ngo_id FK
        decimal requested_quantity
        timestamp request_date
        enum status
    }

    deliveries {
        int delivery_id PK
        int request_id FK
        int volunteer_id FK
        datetime scheduled_pickup
        datetime picked_up_at
        datetime delivered_at
        enum status
        varchar failure_reason
    }

    activity_logs {
        int log_id PK
        int user_id FK
        varchar action
        varchar entity_type
        int entity_id
        timestamp created_at
    }
```

### Key Relationships
- **users ↔ donors/ngos/volunteers**: One-to-one (shared user_id as PK + FK)
- **donors → food_donations**: One-to-many (a donor can list multiple food donations)
- **food_donations → food_requests**: One-to-many (a donation can receive multiple NGO requests)
- **ngos → food_requests**: One-to-many (an NGO can submit multiple requests)
- **food_requests → deliveries**: One-to-many (allows reassignment on decline)
- **volunteers → deliveries**: One-to-many (a volunteer handles multiple deliveries)

---

## 🔐 Demo Credentials

| Role | Email | Password |
|------|-------|----------|
| **Admin** | `admin@shareplate.com` | `password123` |
| **Donor** | `priya.sharma@gmail.com` | `password123` |
| **NGO** | `ravi.patil@feedindia.org` | `password123` |
| **Volunteer** | `siddharth.p@gmail.com` | `password123` |

> All demo accounts use the password `password123`. Passwords are stored as BCrypt hashes in the database.

---

## 🚀 Setup Instructions (Windows)

### Prerequisites
- **Java JDK 17+** — [Download](https://adoptium.net/)
- **Apache Maven 3.9+** — [Download](https://maven.apache.org/download.cgi)
- **MySQL Community Server 8.0+** — [Download](https://dev.mysql.com/downloads/mysql/)
- **Apache Tomcat 10.1+** — [Download](https://tomcat.apache.org/download-10.cgi)

### Step 1: Install & Verify Java
```powershell
java -version
# Should show: java version "17.x.x" or later
```
If not installed, download JDK 17 and add to PATH.

### Step 2: Install & Verify Maven
```powershell
mvn -version
# Should show: Apache Maven 3.9.x
```

### Step 3: Install & Verify MySQL
```powershell
mysql --version
# Should show: mysql Ver 8.x.x
```
Ensure MySQL Server is running as a Windows service.

### Step 4: Create the Database & Load Sample Data
```powershell
# Open MySQL as root
mysql -u root -p

# In the MySQL prompt, run:
SOURCE C:/Users/HP/Downloads/dbms da5/database/schema.sql;

# Verify the data:
USE shareplate_db;
SELECT COUNT(*) FROM users;
# Should return: 24
SELECT COUNT(*) FROM food_donations;
# Should return: 15
```

### Step 5: Configure Environment Variables
```powershell
# Create a .env file or set system environment variables:
$env:DB_URL = "jdbc:mysql://localhost:3306/shareplate_db?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password_here"
```

Or set them permanently in Windows System Properties → Environment Variables.

### Step 6: Build the WAR File
```powershell
cd "C:\Users\HP\Downloads\dbms da5"
mvn clean package -DskipTests
# This produces: target/shareplate.war
```

### Step 7: Deploy to Tomcat
1. Copy `target/shareplate.war` to `TOMCAT_HOME/webapps/`
2. Or use Tomcat Manager to deploy the WAR file

### Step 8: Start Tomcat
```powershell
cd TOMCAT_HOME/bin
./startup.bat
```

### Step 9: Access the Application
Open your browser and navigate to:
- **Landing Page**: [http://localhost:8080/shareplate/](http://localhost:8080/shareplate/)
- **Login Page**: [http://localhost:8080/shareplate/login.html](http://localhost:8080/shareplate/login.html)

### Step 10: Verify in MySQL Workbench
Open MySQL Workbench and connect to `localhost:3306`:
```sql
USE shareplate_db;

-- Check users
SELECT user_id, full_name, email, role FROM users;

-- Check donations
SELECT donation_id, food_name, category, status FROM food_donations;

-- After performing CRUD operations in the app, re-run queries to verify changes
SELECT * FROM food_donations ORDER BY created_at DESC LIMIT 5;
```

---

## 📡 API Documentation

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login with email and password |
| POST | `/api/auth/register` | Register new user with role |
| POST | `/api/auth/logout` | Logout and invalidate session |
| GET | `/api/auth/me` | Get current user profile |

### Donors
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/donors` | List all donors |
| GET | `/api/donors/{id}` | Get donor by ID |
| POST | `/api/donors` | Create donor profile |
| PUT | `/api/donors/{id}` | Update donor profile |
| DELETE | `/api/donors/{id}` | Delete donor |

### NGOs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/ngos` | List all NGOs |
| GET | `/api/ngos/{id}` | Get NGO by ID |
| POST | `/api/ngos` | Create NGO profile |
| PUT | `/api/ngos/{id}` | Update NGO profile |
| PUT | `/api/ngos/{id}/approval` | Approve/reject NGO (Admin) |
| DELETE | `/api/ngos/{id}` | Delete NGO |

### Donations
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/donations` | List donations (supports ?status=, ?category=, ?search=, ?donor_id=) |
| GET | `/api/donations/{id}` | Get donation details |
| POST | `/api/donations` | Create donation listing |
| PUT | `/api/donations/{id}` | Update donation |
| PUT | `/api/donations/{id}/withdraw` | Withdraw donation |
| DELETE | `/api/donations/{id}` | Delete donation |

### Requests
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/requests` | List requests (supports ?ngo_id=, ?donation_id=, ?status=) |
| GET | `/api/requests/{id}` | Get request details |
| POST | `/api/requests` | Create food request (NGO) |
| PUT | `/api/requests/{id}/approve` | Approve request (Admin) |
| PUT | `/api/requests/{id}/reject` | Reject request (Admin) |
| PUT | `/api/requests/{id}/cancel` | Cancel request (NGO) |
| DELETE | `/api/requests/{id}` | Delete request |

### Deliveries
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/deliveries` | List deliveries (supports ?volunteer_id=, ?status=) |
| GET | `/api/deliveries/{id}` | Get delivery details |
| POST | `/api/deliveries` | Assign delivery (Admin) |
| PUT | `/api/deliveries/{id}/accept` | Accept delivery (Volunteer) |
| PUT | `/api/deliveries/{id}/decline` | Decline delivery (Volunteer) |
| PUT | `/api/deliveries/{id}/pickup` | Mark as picked up (Volunteer) |
| PUT | `/api/deliveries/{id}/complete` | Mark as delivered (Volunteer) |
| PUT | `/api/deliveries/{id}/fail` | Report failure (Volunteer) |

### Dashboard & Logs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard/stats` | Platform-wide statistics |
| GET | `/api/dashboard/recent-activity` | Recent activity logs |
| GET | `/api/activity-logs` | All activity logs (Admin) |

### Response Format
```json
// Success
{ "userId": 1, "fullName": "Rajesh Kumar", "role": "ADMIN", ... }

// Error
{ "error": "Invalid email or password" }
```

---

## 📝 SQL Examples for DBMS Viva

### 1. INSERT a new food donation
```sql
INSERT INTO food_donations (donor_id, food_name, category, description, quantity, unit,
    prepared_at, safe_until, pickup_address, storage_notes, status)
VALUES (2, 'Vegetable Curry', 'COOKED_MEALS', 'Fresh curry for 30 people',
    30.00, 'PLATES', NOW(), DATE_ADD(NOW(), INTERVAL 6 HOUR),
    'Sharma Kitchen, Andheri', 'Keep warm', 'AVAILABLE');
```

### 2. SELECT available donations
```sql
SELECT fd.donation_id, fd.food_name, fd.category, fd.quantity, fd.unit,
       fd.safe_until, u.full_name AS donor_name
FROM food_donations fd
JOIN donors d ON fd.donor_id = d.donor_id
JOIN users u ON d.donor_id = u.user_id
WHERE fd.status IN ('AVAILABLE', 'PARTIALLY_ALLOCATED')
  AND fd.safe_until > NOW();
-- Joins: food_donations → donors (donor_id) → users (user_id)
```

### 3. UPDATE a donation
```sql
UPDATE food_donations
SET food_name = 'Updated Dish Name', quantity = 25.00
WHERE donation_id = 1 AND donor_id = 2;
-- Filters by both donation_id AND donor_id for ownership verification
```

### 4. DELETE an eligible record
```sql
DELETE FROM food_requests
WHERE request_id = 12 AND status IN ('PENDING', 'CANCELLED');
-- Only pending or cancelled requests can be safely deleted
```

### 5. JOIN donations with donor names
```sql
SELECT fd.donation_id, fd.food_name, fd.category, fd.quantity, fd.unit,
       fd.status, d.organization_name, u.full_name AS donor_name
FROM food_donations fd
INNER JOIN donors d ON fd.donor_id = d.donor_id
INNER JOIN users u ON d.donor_id = u.user_id
ORDER BY fd.created_at DESC;
-- Tables: food_donations JOIN donors ON donor_id, donors JOIN users ON donor_id=user_id
```

### 6. JOIN requests with NGO and donation details
```sql
SELECT fr.request_id, fd.food_name, fd.category, fr.requested_quantity, fd.unit,
       n.organization_name AS ngo_name, u.full_name AS contact_person,
       fr.status, fr.request_date
FROM food_requests fr
INNER JOIN food_donations fd ON fr.donation_id = fd.donation_id
INNER JOIN ngos n ON fr.ngo_id = n.ngo_id
INNER JOIN users u ON n.ngo_id = u.user_id
ORDER BY fr.request_date DESC;
-- Tables: food_requests JOIN food_donations, food_requests JOIN ngos JOIN users
```

### 7. Count donations by category
```sql
SELECT category, COUNT(*) AS total_donations, SUM(quantity) AS total_quantity
FROM food_donations
WHERE status != 'WITHDRAWN'
GROUP BY category
ORDER BY total_donations DESC;
```

### 8. Calculate completed deliveries
```sql
SELECT COUNT(*) AS completed_deliveries,
       SUM(fr.requested_quantity) AS total_quantity_delivered
FROM deliveries d
JOIN food_requests fr ON d.request_id = fr.request_id
WHERE d.status = 'DELIVERED';
```

### 9. Donations approaching safe-consumption deadline (within 6 hours)
```sql
SELECT fd.donation_id, fd.food_name, fd.safe_until,
       TIMESTAMPDIFF(HOUR, NOW(), fd.safe_until) AS hours_remaining,
       u.full_name AS donor_name, fd.pickup_address
FROM food_donations fd
JOIN donors d ON fd.donor_id = d.donor_id
JOIN users u ON d.donor_id = u.user_id
WHERE fd.status IN ('AVAILABLE', 'PARTIALLY_ALLOCATED')
  AND fd.safe_until > NOW()
  AND fd.safe_until <= DATE_ADD(NOW(), INTERVAL 6 HOUR)
ORDER BY fd.safe_until ASC;
```

### 10. NGOs with the most fulfilled requests
```sql
SELECT n.organization_name, u.full_name AS contact_person,
       COUNT(*) AS fulfilled_requests,
       SUM(fr.requested_quantity) AS total_quantity_received
FROM food_requests fr
JOIN ngos n ON fr.ngo_id = n.ngo_id
JOIN users u ON n.ngo_id = u.user_id
WHERE fr.status = 'FULFILLED'
GROUP BY n.ngo_id, n.organization_name, u.full_name
ORDER BY fulfilled_requests DESC;
```

---

## 📁 Project Structure

```
shareplate/
├── pom.xml                          # Maven build configuration
├── .env.example                     # Environment variable template
├── .gitignore                       # Git ignore rules
├── README.md                        # This file
├── database/
│   └── schema.sql                   # MySQL schema + demo data (24 users, 15 donations, 12 requests, 8 deliveries)
└── src/
    └── main/
        ├── java/com/shareplate/
        │   ├── config/              # Database connection pool, context listener
        │   ├── model/               # 9 Java model classes
        │   ├── dao/                 # 9 DAO classes with JDBC queries
        │   ├── service/             # 9 service classes with business logic
        │   ├── servlet/             # 9 REST servlets
        │   ├── filter/              # Auth, Authorization, CORS filters
        │   └── util/                # Password hashing, JSON, validation
        └── webapp/
            ├── index.html           # Public landing page
            ├── login.html           # Login with demo credential cards
            ├── register.html        # Multi-role registration
            ├── dashboard.html       # Role-aware dashboard with stats
            ├── donations.html       # Donation CRUD & marketplace
            ├── requests.html        # Request management
            ├── deliveries.html      # Delivery tracking & volunteer actions
            ├── profile.html         # User profile editing
            ├── admin.html           # Admin panel with tabs
            ├── db-overview.html     # DBMS demo page with SQL examples
            ├── css/styles.css       # Complete design system
            └── js/app.js            # Shared JS utilities & API client
```

---

## 🧪 Testing Checklist

| # | Test Case | Status |
|---|-----------|--------|
| 1 | Database connectivity via JDBC | ⬜ Verify |
| 2 | Demo data loads correctly (24 users, 15 donations) | ⬜ Verify |
| 3 | Login works for all 4 roles | ⬜ Verify |
| 4 | Unauthorized access returns 401 | ⬜ Verify |
| 5 | Donors can create and update donations | ⬜ Verify |
| 6 | Eligible donations can be withdrawn | ⬜ Verify |
| 7 | Approved NGOs can submit requests | ⬜ Verify |
| 8 | Unapproved NGOs cannot submit requests | ⬜ Verify |
| 9 | Excess quantity requests are rejected | ⬜ Verify |
| 10 | Concurrent requests cannot overallocate | ⬜ Verify |
| 11 | Admin can approve/reject NGOs | ⬜ Verify |
| 12 | Admin can assign volunteer to delivery | ⬜ Verify |
| 13 | Volunteers can update their delivery status | ⬜ Verify |
| 14 | Invalid delivery transitions are rejected | ⬜ Verify |
| 15 | Dashboard values match database queries | ⬜ Verify |
| 16 | Invalid IDs return 404 errors | ⬜ Verify |
| 17 | Foreign key constraints prevent unsafe deletes | ⬜ Verify |
| 18 | Changes persist after browser refresh | ⬜ Verify |
| 19 | Frontend handles failed API requests | ⬜ Verify |
| 20 | Application starts without missing assets | ⬜ Verify |

> Run tests after deploying. Check each checkbox as you verify. Mark items that cannot be tested due to environment limitations.

---

## 👤 Author

**DBMS Course Project** — Built with Java, MySQL, JDBC, and Jakarta Servlets

---

## 📜 License

This project is for educational purposes. MIT License.
