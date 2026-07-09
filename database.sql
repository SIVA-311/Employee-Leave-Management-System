-- Create database
CREATE DATABASE IF NOT EXISTS employee_leave_db;
USE employee_leave_db;

-- Employees table
CREATE TABLE IF NOT EXISTS employees (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15),
    department VARCHAR(50),
    password VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Leave requests table
CREATE TABLE IF NOT EXISTS leave_requests (
    leave_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    leave_type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT,
    status VARCHAR(20) DEFAULT 'Pending',
    applied_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE
);

-- Insert sample admin
INSERT INTO employees (name, email, phone, department, password) 
VALUES ('Admin', 'admin@company.com', '9999999999', 'Administration', 'admin123');

-- Insert sample employee
INSERT INTO employees (name, email, phone, department, password) 
VALUES ('John Doe', 'john@company.com', '8888888888', 'IT', 'john123');

-- Insert sample leave requests
INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, reason, status) 
VALUES (2, 'Casual Leave', '2026-08-10', '2026-08-12', 'Personal work', 'Approved');

INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, reason, status) 
VALUES (2, 'Sick Leave', '2026-08-15', '2026-08-16', 'Fever', 'Pending');