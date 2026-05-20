-- EDM Music Festival Dummy Data

-- Clear existing data
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM issued_tickets;
DELETE FROM payments;
DELETE FROM bookings;
DELETE FROM tickets;
DELETE FROM ticket_types;
DELETE FROM performances;
ALTER TABLE performances AUTO_INCREMENT = 1;
DELETE FROM artists;
ALTER TABLE artists AUTO_INCREMENT = 1;
DELETE FROM users;
ALTER TABLE users AUTO_INCREMENT = 1;
SET FOREIGN_KEY_CHECKS = 1;

-- Ticket Types
INSERT INTO ticket_types (name, description, price, max_quantity, created_at, updated_at) VALUES
('1-Day Pass', '1-Day Festival Pass', 99000.00, 4, NOW(), NOW()),
('3-Day Pass', '3-Day Festival Pass', 259000.00, 3, NOW(), NOW()),
('VIP 1-Day Pass', 'VIP 1-Day Pass (Lounge Access)', 199000.00, 2, NOW(), NOW()),
('VIP 3-Day Pass', 'VIP 3-Day Pass (Lounge Access)', 499000.00, 2, NOW(), NOW())
;
COMMIT;

-- Artists
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO artists (name, description, image_url, genre, country, created_at, updated_at) VALUES
('Marshmello', 'Global EDM Artist', 'https://example.com/marshmello.jpg', 'EDM', 'USA', NOW(), NOW()),
('Skrillex', 'Dubstep Pioneer', 'https://example.com/skrillex.jpg', 'Dubstep', 'USA', NOW(), NOW()),
('DJ Snake', 'French DJ', 'https://example.com/djsnake.jpg', 'Trap', 'France', NOW(), NOW()),
('Steve Aoki', 'American DJ/Producer', 'https://example.com/steveaoki.jpg', 'EDM', 'USA', NOW(), NOW()),
('Zedd', 'House Music DJ', 'https://example.com/zedd.jpg', 'House', 'USA', NOW(), NOW()),
('The Chainsmokers', 'EDM/Pop Duo', 'https://example.com/chainsmokers.jpg', 'EDM/Pop', 'USA', NOW(), NOW()),
('Alan Walker', 'Future Bass DJ', 'https://example.com/alanwalker.jpg', 'Future Bass', 'Norway', NOW(), NOW()),
('Martin Garrix', 'Big Room DJ', 'https://example.com/martingarrix.jpg', 'Big Room', 'Netherlands', NOW(), NOW()),
('Kygo', 'Tropical House DJ', 'https://example.com/kygo.jpg', 'Tropical House', 'Norway', NOW(), NOW()),
('Hardwell', 'Big Room Legend', 'https://example.com/hardwell.jpg', 'Big Room', 'Netherlands', NOW(), NOW())
;
COMMIT;

SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Main Stage - Opening', '2026-08-15 18:00:00', 60, NOW(), NOW()
FROM artists a WHERE a.name = 'Marshmello';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Main Stage - Headliner', '2026-08-15 20:00:00', 90, NOW(), NOW()
FROM artists a WHERE a.name = 'Skrillex';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Side Stage', '2026-08-15 17:00:00', 60, NOW(), NOW()
FROM artists a WHERE a.name = 'DJ Snake';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Side Stage', '2026-08-15 19:00:00', 60, NOW(), NOW()
FROM artists a WHERE a.name = 'Steve Aoki';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Main Stage - Main Set', '2026-08-16 18:00:00', 75, NOW(), NOW()
FROM artists a WHERE a.name = 'Zedd';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Main Stage - Closing', '2026-08-16 21:00:00', 90, NOW(), NOW()
FROM artists a WHERE a.name = 'The Chainsmokers';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Side Stage', '2026-08-16 17:00:00', 60, NOW(), NOW()
FROM artists a WHERE a.name = 'Alan Walker';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Side Stage', '2026-08-16 19:00:00', 60, NOW(), NOW()
FROM artists a WHERE a.name = 'Martin Garrix';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Main Stage - Pre-Show', '2026-08-17 17:00:00', 60, NOW(), NOW()
FROM artists a WHERE a.name = 'Kygo';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Main Stage - Finale', '2026-08-17 19:30:00', 120, NOW(), NOW()
FROM artists a WHERE a.name = 'Hardwell';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Side Stage - Surprise', '2026-08-17 14:00:00', 45, NOW(), NOW()
FROM artists a WHERE a.name = 'Marshmello';
INSERT INTO performances (artist_id, stage_name, performance_date, duration, created_at, updated_at)
SELECT a.id, 'Side Stage - Encore', '2026-08-17 21:30:00', 30, NOW(), NOW()
FROM artists a WHERE a.name = 'Skrillex';
COMMIT;
SET FOREIGN_KEY_CHECKS = 1;

-- Users
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO users (email, name, provider, provider_id, profile_image, role, created_at, updated_at) VALUES
('admin@ticketfest.com', 'Admin', 'naver', 'admin001', 'https://example.com/admin.jpg', 'ADMIN', NOW(), NOW()),
('user1@test.com', 'User1', 'naver', 'user001', 'https://example.com/user1.jpg', 'USER', NOW(), NOW()),
('user2@test.com', 'User2', 'naver', 'user002', 'https://example.com/user2.jpg', 'USER', NOW(), NOW()),
('user3@test.com', 'User3', 'naver', 'user003', 'https://example.com/user3.jpg', 'USER', NOW(), NOW()),
('user4@test.com', 'User4', 'naver', 'user004', 'https://example.com/user4.jpg', 'USER', NOW(), NOW())
;
COMMIT;
SET FOREIGN_KEY_CHECKS = 1;

-- Tickets
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO tickets (ticket_type_id, performance_date, total_quantity, available_quantity, status, created_at, updated_at) VALUES
(1, '2026-08-15', 5000, 5000, 'AVAILABLE', NOW(), NOW()),
(1, '2026-08-16', 5000, 5000, 'AVAILABLE', NOW(), NOW()),
(1, '2026-08-17', 5000, 5000, 'AVAILABLE', NOW(), NOW()),
(2, '2026-08-15', 3000, 3000, 'AVAILABLE', NOW(), NOW()),
(2, '2026-08-16', 3000, 3000, 'AVAILABLE', NOW(), NOW()),
(2, '2026-08-17', 3000, 3000, 'AVAILABLE', NOW(), NOW()),
(3, '2026-08-15', 500, 500, 'AVAILABLE', NOW(), NOW()),
(3, '2026-08-16', 500, 500, 'AVAILABLE', NOW(), NOW()),
(3, '2026-08-17', 500, 500, 'AVAILABLE', NOW(), NOW()),
(4, '2026-08-15', 300, 300, 'AVAILABLE', NOW(), NOW())
;
COMMIT;
SET FOREIGN_KEY_CHECKS = 1;

-- Bookings
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO bookings (user_id, ticket_id, quantity, total_price, status, booking_number, created_at, updated_at) VALUES
(2, 1, 2, 198000.00, 'CONFIRMED', 'BK2026012300001', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(3, 2, 1, 99000.00, 'CONFIRMED', 'BK2026012300002', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(4, 3, 1, 99000.00, 'PENDING', 'BK2026012300003', NOW(), NOW()),
(5, 5, 1, 199000.00, 'CONFIRMED', 'BK2026012300004', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW())
;
COMMIT;
SET FOREIGN_KEY_CHECKS = 1;

-- Payments
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO payments (booking_id, user_id, payment_method, amount, status, transaction_id, created_at, updated_at) VALUES
(1, 2, 'CREDIT_CARD', 198000.00, 'COMPLETED', 'TXN2026011800001', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
(2, 3, 'NAVER_PAY', 99000.00, 'COMPLETED', 'TXN2026012000001', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(4, 5, 'KAKAO_PAY', 199000.00, 'COMPLETED', 'TXN2026012200001', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW())
;
COMMIT;
SET FOREIGN_KEY_CHECKS = 1;

-- Issued Tickets
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO issued_tickets (booking_id, user_id, qr_code, is_used, used_at, created_at) VALUES
(1, 2, 'QR2026011800001', 0, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(1, 2, 'QR2026011800002', 0, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(2, 3, 'QR2026012000001', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(4, 5, 'QR2026012200001', 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY))
;
COMMIT;
SET FOREIGN_KEY_CHECKS = 1;
