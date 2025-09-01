-- Smart Expense Tracker Database Schema
-- MySQL 8.0+

-- Create database
CREATE DATABASE IF NOT EXISTS expense_tracker;
USE expense_tracker;

-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- Family groups table
CREATE TABLE family_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name)
);

-- Group members junction table
CREATE TABLE group_members (
    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES family_groups(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_group_id (group_id),
    INDEX idx_user_id (user_id)
);

-- Expenses table
CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    amount DECIMAL(10,2) NOT NULL,
    type ENUM('EXPENSE', 'INCOME') DEFAULT 'EXPENSE',
    category ENUM('FOOD', 'TRAVEL', 'RENT', 'SHOPPING', 'ENTERTAINMENT', 'HEALTH', 'EDUCATION', 'TRANSPORTATION', 'UTILITIES', 'INSURANCE', 'INVESTMENT', 'SALARY', 'FREELANCE', 'BUSINESS', 'OTHER') NOT NULL,
    payment_mode ENUM('CASH', 'CREDIT_CARD', 'DEBIT_CARD', 'BANK_TRANSFER', 'UPI', 'DIGITAL_WALLET', 'CHECK', 'OTHER') DEFAULT 'CASH',
    date DATE NOT NULL,
    user_id BIGINT NOT NULL,
    group_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES family_groups(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_group_id (group_id),
    INDEX idx_category (category),
    INDEX idx_date (date),
    INDEX idx_type (type),
    INDEX idx_payment_mode (payment_mode),
    INDEX idx_amount (amount)
);

-- Budgets table
CREATE TABLE budgets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(10,2) NOT NULL,
    type ENUM('WEEKLY', 'MONTHLY', 'YEARLY') DEFAULT 'MONTHLY',
    category ENUM('FOOD', 'TRAVEL', 'RENT', 'SHOPPING', 'ENTERTAINMENT', 'HEALTH', 'EDUCATION', 'TRANSPORTATION', 'UTILITIES', 'INSURANCE', 'INVESTMENT', 'SALARY', 'FREELANCE', 'BUSINESS', 'OTHER'),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    alert_threshold INT DEFAULT 80,
    is_active BOOLEAN DEFAULT TRUE,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_category (category),
    INDEX idx_type (type),
    INDEX idx_date_range (start_date, end_date),
    INDEX idx_is_active (is_active)
);

-- Group settlements table
CREATE TABLE group_settlements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    settled_at TIMESTAMP NULL,
    from_user_id BIGINT NOT NULL,
    to_user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (from_user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (to_user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES family_groups(id) ON DELETE CASCADE,
    INDEX idx_from_user (from_user_id),
    INDEX idx_to_user (to_user_id),
    INDEX idx_group_id (group_id),
    INDEX idx_status (status)
);

-- Insert sample data for testing
INSERT INTO users (username, email, password, first_name, last_name, role) VALUES
('john_doe', 'john@example.com', '$2a$10$encrypted_password_hash', 'John', 'Doe', 'USER'),
('jane_smith', 'jane@example.com', '$2a$10$encrypted_password_hash', 'Jane', 'Smith', 'USER'),
('admin', 'admin@example.com', '$2a$10$encrypted_password_hash', 'Admin', 'User', 'ADMIN');

-- Insert sample family group
INSERT INTO family_groups (name, description) VALUES
('Smith Family', 'Main family group for shared expenses');

-- Add users to family group
INSERT INTO group_members (group_id, user_id) VALUES
(1, 1), (1, 2);

-- Insert sample expenses
INSERT INTO expenses (title, description, amount, type, category, payment_mode, date, user_id, group_id) VALUES
('Grocery Shopping', 'Weekly groceries from Walmart', 85.50, 'EXPENSE', 'FOOD', 'CREDIT_CARD', CURDATE(), 1, 1),
('Gas Station', 'Fuel for car', 45.00, 'EXPENSE', 'TRANSPORTATION', 'CASH', CURDATE(), 2, 1),
('Movie Tickets', 'Weekend movie with family', 32.00, 'EXPENSE', 'ENTERTAINMENT', 'DEBIT_CARD', CURDATE(), 1, 1),
('Salary', 'Monthly salary payment', 3500.00, 'INCOME', 'SALARY', 'BANK_TRANSFER', CURDATE(), 1, NULL),
('Rent Payment', 'Monthly apartment rent', 1200.00, 'EXPENSE', 'RENT', 'BANK_TRANSFER', CURDATE(), 2, NULL);

-- Insert sample budgets
INSERT INTO budgets (amount, type, category, start_date, end_date, user_id) VALUES
(500.00, 'MONTHLY', 'FOOD', DATE_FORMAT(CURDATE(), '%Y-%m-01'), LAST_DAY(CURDATE()), 1),
(200.00, 'MONTHLY', 'TRANSPORTATION', DATE_FORMAT(CURDATE(), '%Y-%m-01'), LAST_DAY(CURDATE()), 1),
(1000.00, 'MONTHLY', NULL, DATE_FORMAT(CURDATE(), '%Y-%m-01'), LAST_DAY(CURDATE()), 2);

-- Create views for common queries
CREATE VIEW expense_summary AS
SELECT 
    u.username,
    e.category,
    e.type,
    SUM(e.amount) as total_amount,
    COUNT(*) as expense_count
FROM expenses e
JOIN users u ON e.user_id = u.id
GROUP BY u.username, e.category, e.type;

CREATE VIEW monthly_expense_trend AS
SELECT 
    YEAR(e.date) as year,
    MONTH(e.date) as month,
    SUM(CASE WHEN e.type = 'EXPENSE' THEN e.amount ELSE 0 END) as total_expenses,
    SUM(CASE WHEN e.type = 'INCOME' THEN e.amount ELSE 0 END) as total_income,
    COUNT(*) as transaction_count
FROM expenses e
GROUP BY YEAR(e.date), MONTH(e.date)
ORDER BY year DESC, month DESC;

CREATE VIEW category_performance AS
SELECT 
    e.category,
    SUM(CASE WHEN e.type = 'EXPENSE' THEN e.amount ELSE 0 END) as total_expenses,
    COUNT(CASE WHEN e.type = 'EXPENSE' THEN 1 END) as expense_count,
    AVG(CASE WHEN e.type = 'EXPENSE' THEN e.amount END) as avg_expense
FROM expenses e
WHERE e.type = 'EXPENSE'
GROUP BY e.category
ORDER BY total_expenses DESC;

-- Create indexes for better performance
CREATE INDEX idx_expenses_user_date ON expenses(user_id, date);
CREATE INDEX idx_expenses_category_date ON expenses(category, date);
CREATE INDEX idx_expenses_type_date ON expenses(type, date);
CREATE INDEX idx_budgets_user_category ON budgets(user_id, category);
CREATE INDEX idx_budgets_user_date ON budgets(user_id, start_date, end_date);

-- Create stored procedures for common operations
DELIMITER //

CREATE PROCEDURE GetUserExpenseSummary(IN user_id BIGINT, IN start_date DATE, IN end_date DATE)
BEGIN
    SELECT 
        e.category,
        SUM(CASE WHEN e.type = 'EXPENSE' THEN e.amount ELSE 0 END) as total_expenses,
        SUM(CASE WHEN e.type = 'INCOME' THEN e.amount ELSE 0 END) as total_income,
        COUNT(*) as transaction_count
    FROM expenses e
    WHERE e.user_id = user_id 
        AND e.date BETWEEN start_date AND end_date
    GROUP BY e.category
    ORDER BY total_expenses DESC;
END //

CREATE PROCEDURE GetBudgetStatus(IN user_id BIGINT, IN budget_id BIGINT)
BEGIN
    DECLARE budget_amount DECIMAL(10,2);
    DECLARE spent_amount DECIMAL(10,2);
    DECLARE remaining_amount DECIMAL(10,2);
    DECLARE percentage_used DECIMAL(5,2);
    
    SELECT amount INTO budget_amount FROM budgets WHERE id = budget_id AND user_id = user_id;
    
    SELECT COALESCE(SUM(amount), 0) INTO spent_amount 
    FROM expenses 
    WHERE user_id = user_id 
        AND type = 'EXPENSE'
        AND date BETWEEN (SELECT start_date FROM budgets WHERE id = budget_id) 
                     AND (SELECT end_date FROM budgets WHERE id = budget_id);
    
    SET remaining_amount = budget_amount - spent_amount;
    SET percentage_used = (spent_amount / budget_amount) * 100;
    
    SELECT 
        budget_amount,
        spent_amount,
        remaining_amount,
        percentage_used,
        CASE 
            WHEN percentage_used >= 90 THEN 'CRITICAL'
            WHEN percentage_used >= 80 THEN 'WARNING'
            ELSE 'SAFE'
        END as status;
END //

DELIMITER ;

-- Grant permissions (adjust as needed for your environment)
-- GRANT ALL PRIVILEGES ON expense_tracker.* TO 'your_user'@'localhost';
-- FLUSH PRIVILEGES;
