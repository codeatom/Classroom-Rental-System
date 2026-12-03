
CREATE DATABASE IF NOT EXISTS classroom_rental;
USE classroom_rental;

CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('SUPER_ADMIN', 'ADMIN', 'CUSTOMER') NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS customers (
                                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                         user_id BIGINT NOT NULL UNIQUE,
                                         customer_type ENUM('COMPANY', 'INDIVIDUAL') NOT NULL,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(40),
    address VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS classrooms (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          name VARCHAR(100) NOT NULL UNIQUE,
    capacity INT NOT NULL,
    equipment TEXT,
    is_accessible BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CHECK (capacity > 0)
    );

CREATE TABLE IF NOT EXISTS bookings (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        classroom_id BIGINT NOT NULL,
                                        customer_id BIGINT NOT NULL,
                                        created_by BIGINT NOT NULL,
                                        start_time DATETIME NOT NULL,
                                        end_time DATETIME NOT NULL,
                                        comments TEXT,
                                        status ENUM('CONFIRMED', 'CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (classroom_id) REFERENCES classrooms(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (created_by) REFERENCES users(id),
    CHECK (end_time > start_time),
    INDEX idx_booking_time (classroom_id, start_time, end_time, status),
    INDEX idx_customer_booking (customer_id, start_time)
    );

-- Initial 20 classrooms.
INSERT IGNORE INTO classrooms
(name, capacity, equipment, is_accessible )
VALUES
('Classroom 1', 10, 'WHITEBOARD', TRUE),
('Classroom 2', 15, 'WHITEBOARD,PROJECTOR', TRUE),
('Classroom 3', 20, 'WHITEBOARD,PROJECTOR', FALSE),
('Classroom 4', 25, 'WHITEBOARD', TRUE),
('Classroom 5', 30, 'WHITEBOARD,PROJECTOR', TRUE),
('Classroom 6', 35, 'PROJECTOR', FALSE),
('Classroom 7', 40, 'WHITEBOARD,PROJECTOR', TRUE),
('Classroom 8', 45, 'WHITEBOARD', TRUE),
('Classroom 9', 50, 'WHITEBOARD,PROJECTOR', FALSE),
('Classroom 10', 55, 'PROJECTOR', TRUE),
('Classroom 11', 60, 'WHITEBOARD,PROJECTOR', TRUE),
('Classroom 12', 65, 'WHITEBOARD', FALSE),
('Classroom 13', 70, 'WHITEBOARD,PROJECTOR', TRUE),
('Classroom 14', 75, 'PROJECTOR', TRUE),
('Classroom 15', 80, 'WHITEBOARD,PROJECTOR', FALSE),
('Classroom 16', 85, 'WHITEBOARD', TRUE),
('Classroom 17', 90, 'WHITEBOARD,PROJECTOR', TRUE),
('Classroom 18', 95, 'PROJECTOR', FALSE),
('Classroom 19', 100, 'WHITEBOARD,PROJECTOR', TRUE),
('Classroom 20', 120, 'WHITEBOARD,PROJECTOR', TRUE);
