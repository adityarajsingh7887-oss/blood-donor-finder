-- =========================================================
-- Blood Donor Finder Directory - Database Setup Script
-- =========================================================

-- 1. Create the database (if it does not already exist)
CREATE DATABASE IF NOT EXISTS blood_donor_db;

-- 2. Select the database
USE blood_donor_db;

-- 3. Create the donors table
CREATE TABLE IF NOT EXISTS donors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    city VARCHAR(50) NOT NULL,
    phone VARCHAR(15) NOT NULL
);

-- 4. Insert 5 sample donors for testing
INSERT INTO donors (name, blood_group, city, phone) VALUES
    ('Aarav Sharma', 'O+', 'Mumbai', '9876543210'),
    ('Priya Nair', 'A+', 'Delhi', '9812345678'),
    ('Rohan Kulkarni', 'O+', 'Pune', '9765432109'),
    ('Ananya Verma', 'B+', 'Bengaluru', '9988776655'),
    ('Kabir Mehta', 'AB-', 'Chennai', '9123456780');
