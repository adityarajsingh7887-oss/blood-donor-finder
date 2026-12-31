-- =========================================================
-- Blood Donor Finder Directory - 3-Table Relational Schema
-- =========================================================

-- 1. Create and select the database
CREATE DATABASE IF NOT EXISTS blood_donor_db;
USE blood_donor_db;

-- 2. Users table (for admin session login)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN'
);

-- Default admin account (admin / admin123)
INSERT IGNORE INTO users (username, password, role) VALUES
    ('admin', 'admin123', 'ADMIN');

-- 3. Donors table (upgraded with age, availability, unique phone, timestamp)
CREATE TABLE IF NOT EXISTS donors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    age INT NOT NULL DEFAULT 22,
    city VARCHAR(50) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5 sample donors (INSERT IGNORE prevents errors if re-run)
INSERT IGNORE INTO donors (name, blood_group, age, city, phone, is_available) VALUES
    ('Aarav Sharma', 'O+', 24, 'Mumbai', '9876543210', TRUE),
    ('Priya Nair', 'A+', 27, 'Delhi', '9812345678', TRUE),
    ('Rohan Kulkarni', 'O+', 22, 'Pune', '9765432109', TRUE),
    ('Ananya Verma', 'B+', 29, 'Bengaluru', '9988776655', FALSE),
    ('Kabir Mehta', 'AB-', 31, 'Chennai', '9123456780', TRUE);

-- 4. Blood Requests table (linked to donors via optional foreign key)
CREATE TABLE IF NOT EXISTS blood_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    hospital VARCHAR(120) NOT NULL,
    city VARCHAR(50) NOT NULL,
    contact_phone VARCHAR(15) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    donor_id INT NULL,
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_request_donor
        FOREIGN KEY (donor_id) REFERENCES donors(id)
        ON DELETE SET NULL
);

-- 2 sample emergency blood requests
INSERT INTO blood_requests (patient_name, blood_group, hospital, city, contact_phone, status, donor_id)
SELECT 'Meera Deshmukh', 'O+', 'KEM Hospital', 'Mumbai', '9820011223', 'PENDING', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM blood_requests WHERE patient_name = 'Meera Deshmukh' AND contact_phone = '9820011223'
);

INSERT INTO blood_requests (patient_name, blood_group, hospital, city, contact_phone, status, donor_id)
SELECT 'Vikram Joshi', 'O+', 'Ruby Hall Clinic', 'Pune', '9850044556', 'FULFILLED',
       (SELECT id FROM donors WHERE blood_group = 'O+' ORDER BY id ASC LIMIT 1)
WHERE NOT EXISTS (
    SELECT 1 FROM blood_requests WHERE patient_name = 'Vikram Joshi' AND contact_phone = '9850044556'
);

-- =========================================================
-- OPTIONAL: Run these statements manually ONLY if upgrading
-- an older `donors` table created before this version:
--
-- ALTER TABLE donors
--     ADD COLUMN age INT NOT NULL DEFAULT 22 AFTER blood_group,
--     ADD COLUMN is_available BOOLEAN NOT NULL DEFAULT TRUE AFTER phone,
--     ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP AFTER is_available,
--     ADD UNIQUE KEY uq_donors_phone (phone);
-- =========================================================
