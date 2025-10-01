-- BuildSmart HR Management Database Schema
-- Created for HR Executive Module

CREATE DATABASE IF NOT EXISTS buildsmart_hr;
USE buildsmart_hr;

-- Workers Table
CREATE TABLE workers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    join_date DATE NOT NULL,
    address VARCHAR(200) NOT NULL,
    monthly_salary DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Active',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATE NOT NULL,
    updated_at DATE,
    INDEX idx_employee_id (employee_id),
    INDEX idx_email (email),
    INDEX idx_status (status),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Attendance Table
CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    worker_id BIGINT NOT NULL,
    date DATE NOT NULL,
    check_in_time TIME NOT NULL,
    check_out_time TIME,
    status VARCHAR(20) NOT NULL DEFAULT 'Present',
    remarks VARCHAR(200),
    hours_worked DECIMAL(5, 2) NOT NULL DEFAULT 0.0,
    created_at DATE NOT NULL,
    UNIQUE KEY unique_worker_date (worker_id, date),
    FOREIGN KEY (worker_id) REFERENCES workers(id) ON DELETE CASCADE,
    INDEX idx_date (date),
    INDEX idx_status (status),
    INDEX idx_worker_date (worker_id, date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Leave Requests Table
CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    worker_id BIGINT NOT NULL,
    leave_type VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    number_of_days INT NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Pending',
    hr_remarks VARCHAR(300),
    reviewed_by VARCHAR(100),
    reviewed_at DATE,
    submitted_at DATE NOT NULL,
    FOREIGN KEY (worker_id) REFERENCES workers(id) ON DELETE CASCADE,
    INDEX idx_worker_id (worker_id),
    INDEX idx_status (status),
    INDEX idx_start_date (start_date),
    INDEX idx_submitted_at (submitted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Payroll Table
CREATE TABLE payroll (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    worker_id BIGINT NOT NULL,
    month INT NOT NULL,
    year INT NOT NULL,
    base_salary DECIMAL(10, 2) NOT NULL,
    working_days INT NOT NULL,
    present_days INT NOT NULL,
    leave_days INT NOT NULL,
    absent_days INT NOT NULL,
    allowances DECIMAL(10, 2) NOT NULL DEFAULT 0.0,
    deductions DECIMAL(10, 2) NOT NULL DEFAULT 0.0,
    overtime_pay DECIMAL(10, 2) NOT NULL DEFAULT 0.0,
    net_salary DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Pending',
    processed_by VARCHAR(100),
    processed_at DATE,
    payment_date DATE,
    remarks VARCHAR(300),
    created_at DATE NOT NULL,
    UNIQUE KEY unique_worker_month_year (worker_id, month, year),
    FOREIGN KEY (worker_id) REFERENCES workers(id) ON DELETE CASCADE,
    INDEX idx_month_year (month, year),
    INDEX idx_status (status),
    INDEX idx_worker_id (worker_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert Sample Data for Testing

-- Sample Workers
INSERT INTO workers (employee_id, full_name, email, phone, designation, join_date, address, monthly_salary, status, is_active, created_at, updated_at) VALUES
('EMP001', 'Kamal Perera', 'kamal.perera@buildsmart.lk', '0771234567', 'Mason', '2024-01-15', 'No. 45, Galle Road, Colombo 03', 55000.00, 'Active', TRUE, CURDATE(), CURDATE()),
('EMP002', 'Nimal Silva', 'nimal.silva@buildsmart.lk', '0772345678', 'Carpenter', '2024-02-01', 'No. 78, Kandy Road, Peradeniya', 50000.00, 'Active', TRUE, CURDATE(), CURDATE()),
('EMP003', 'Ruwan Fernando', 'ruwan.fernando@buildsmart.lk', '0773456789', 'Electrician', '2024-03-10', 'No. 12, Main Street, Negombo', 60000.00, 'Active', TRUE, CURDATE(), CURDATE()),
('EMP004', 'Sunil Wickramasinghe', 'sunil.wick@buildsmart.lk', '0774567890', 'Plumber', '2024-01-20', 'No. 34, Temple Road, Gampaha', 52000.00, 'Active', TRUE, CURDATE(), CURDATE()),
('EMP005', 'Chaminda Rajapaksa', 'chaminda.raja@buildsmart.lk', '0775678901', 'Supervisor', '2023-11-01', 'No. 56, Lake Road, Kandy', 75000.00, 'Active', TRUE, CURDATE(), CURDATE());

-- Sample Attendance Records
INSERT INTO attendance (worker_id, date, check_in_time, check_out_time, status, hours_worked, created_at) VALUES
(1, CURDATE(), '08:00:00', '17:00:00', 'Present', 9.0, CURDATE()),
(2, CURDATE(), '08:15:00', '17:00:00', 'Late', 8.75, CURDATE()),
(3, CURDATE(), '08:00:00', '17:00:00', 'Present', 9.0, CURDATE()),
(4, CURDATE(), '08:00:00', NULL, 'Present', 0.0, CURDATE()),
(5, CURDATE(), '07:45:00', '17:00:00', 'Present', 9.25, CURDATE());

-- Sample Leave Requests
INSERT INTO leave_requests (worker_id, leave_type, start_date, end_date, number_of_days, reason, status, submitted_at) VALUES
(2, 'Sick Leave', DATE_ADD(CURDATE(), INTERVAL 3 DAY), DATE_ADD(CURDATE(), INTERVAL 4 DAY), 2, 'Medical appointment and rest', 'Pending', CURDATE()),
(3, 'Annual Leave', DATE_ADD(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 11 DAY), 5, 'Family vacation', 'Pending', CURDATE()),
(1, 'Casual Leave', DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 9 DAY), 2, 'Personal matters', 'Approved', DATE_SUB(CURDATE(), INTERVAL 15 DAY));

-- Sample Payroll Records (Previous Month)
INSERT INTO payroll (worker_id, month, year, base_salary, working_days, present_days, leave_days, absent_days, allowances, deductions, overtime_pay, net_salary, status, processed_by, processed_at, created_at) VALUES
(1, MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), 55000.00, 26, 24, 2, 0, 2000.00, 0.00, 0.00, 53769.23, 'Paid', 'HR_Admin', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
(2, MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), 50000.00, 26, 25, 0, 1, 1500.00, 0.00, 0.00, 49519.23, 'Paid', 'HR_Admin', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
(3, MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), 60000.00, 26, 26, 0, 0, 2500.00, 0.00, 1500.00, 64000.00, 'Paid', 'HR_Admin', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
(4, MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), 52000.00, 26, 23, 1, 2, 1000.00, 0.00, 0.00, 47846.15, 'Paid', 'HR_Admin', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
(5, MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)), 75000.00, 26, 26, 0, 0, 5000.00, 0.00, 2000.00, 82000.00, 'Paid', 'HR_Admin', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY));

-- Useful Queries for HR Module

-- 1. Get all active workers with their current status
-- SELECT * FROM workers WHERE is_active = TRUE ORDER BY employee_id;

-- 2. Get today's attendance summary
-- SELECT w.employee_id, w.full_name, a.check_in_time, a.status 
-- FROM workers w 
-- LEFT JOIN attendance a ON w.id = a.worker_id AND a.date = CURDATE()
-- ORDER BY w.employee_id;

-- 3. Get pending leave requests
-- SELECT lr.id, w.employee_id, w.full_name, lr.leave_type, lr.start_date, lr.end_date, lr.number_of_days, lr.reason
-- FROM leave_requests lr
-- JOIN workers w ON lr.worker_id = w.id
-- WHERE lr.status = 'Pending'
-- ORDER BY lr.submitted_at ASC;

-- 4. Get monthly payroll summary
-- SELECT w.employee_id, w.full_name, p.base_salary, p.present_days, p.net_salary, p.status
-- FROM payroll p
-- JOIN workers w ON p.worker_id = w.id
-- WHERE p.month = MONTH(CURDATE()) AND p.year = YEAR(CURDATE())
-- ORDER BY w.employee_id;

-- 5. Get worker attendance for a specific month
-- SELECT date, check_in_time, check_out_time, status, hours_worked
-- FROM attendance
-- WHERE worker_id = ? AND MONTH(date) = ? AND YEAR(date) = ?
-- ORDER BY date DESC;

-- 6. Calculate total hours worked by a worker in a month
-- SELECT SUM(hours_worked) as total_hours
-- FROM attendance
-- WHERE worker_id = ? AND MONTH(date) = ? AND YEAR(date) = ?;

-- 7. Get workers who are currently on leave
-- SELECT w.employee_id, w.full_name, lr.start_date, lr.end_date, lr.leave_type
-- FROM workers w
-- JOIN leave_requests lr ON w.id = lr.worker_id
-- WHERE lr.status = 'Approved' 
-- AND CURDATE() BETWEEN lr.start_date AND lr.end_date;

-- 8. Get absent workers for a specific date
-- SELECT w.employee_id, w.full_name, w.phone
-- FROM workers w
-- LEFT JOIN attendance a ON w.id = a.worker_id AND a.date = ?
-- WHERE w.is_active = TRUE AND (a.id IS NULL OR a.status = 'Absent');

-- 9. Monthly payroll total
-- SELECT SUM(net_salary) as total_payroll
-- FROM payroll
-- WHERE month = ? AND year = ? AND status = 'Paid';

-- 10. Worker leave balance calculation (assuming 21 days annual leave)
-- SELECT w.employee_id, w.full_name,
--        21 - COALESCE(SUM(lr.number_of_days), 0) as remaining_leave_days
-- FROM workers w
-- LEFT JOIN leave_requests lr ON w.id = lr.worker_id 
--        AND lr.status = 'Approved' 
--        AND YEAR(lr.start_date) = YEAR(CURDATE())
-- WHERE w.is_active = TRUE
-- GROUP BY w.id, w.employee_id, w.full_name;