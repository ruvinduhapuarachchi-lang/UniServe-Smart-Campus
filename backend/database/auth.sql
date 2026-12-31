-- Run this AFTER uniserve_db.sql. It is safe to run more than once.
USE uniserve_db;

-- two columns that login and logout need
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS account_status ENUM('ACTIVE', 'DISABLED') NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN IF NOT EXISTS token_version INT NOT NULL DEFAULT 0;

-- demo accounts for testing only, password: uniserve123
INSERT IGNORE INTO users (full_name, email, password_hash, role) VALUES
    ('Demo Student', 'student@uniserve.demo', '$2a$10$FQvAP8Qd/YNuP0KG1fEZ0ust.64rWmZJKefo/GYmcOefq0yJMS4aa', 'STUDENT'),
    ('Demo Lecturer', 'staff@uniserve.demo', '$2a$10$FQvAP8Qd/YNuP0KG1fEZ0ust.64rWmZJKefo/GYmcOefq0yJMS4aa', 'ACADEMIC_STAFF'),
    ('Demo Officer', 'officer@uniserve.demo', '$2a$10$FQvAP8Qd/YNuP0KG1fEZ0ust.64rWmZJKefo/GYmcOefq0yJMS4aa', 'ADMIN_OFFICER'),
    ('Demo Technician', 'maintenance@uniserve.demo', '$2a$10$FQvAP8Qd/YNuP0KG1fEZ0ust.64rWmZJKefo/GYmcOefq0yJMS4aa', 'MAINTENANCE'),
    ('Demo Manager', 'management@uniserve.demo', '$2a$10$FQvAP8Qd/YNuP0KG1fEZ0ust.64rWmZJKefo/GYmcOefq0yJMS4aa', 'MANAGEMENT'),
    ('Demo Admin', 'admin@uniserve.demo', '$2a$10$FQvAP8Qd/YNuP0KG1fEZ0ust.64rWmZJKefo/GYmcOefq0yJMS4aa', 'SYS_ADMIN');
