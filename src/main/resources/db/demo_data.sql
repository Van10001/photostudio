-- Демонстрационные данные для отчётов: брони за сентябрь–декабрь 2026
-- Выполнять ОДИН раз после schema.sql и data.sql, целиком одним скриптом
-- (используются переменные сессии @u1...@u4, @b).
-- Повторный запуск продублирует брони: чтобы начать заново, выполните schema.sql и data.sql.
-- Демо-клиенты anna/oleg/maria имеют тот же пароль, что и client@photostudio.local (Client123!).

INSERT INTO users (email, full_name, phone, password_salt, password_hash, role)
SELECT 'anna.demo@photostudio.local', 'Анна Петрова', '+33000000021', password_salt, password_hash, 'CLIENT'
FROM users WHERE email = 'client@photostudio.local';
INSERT INTO users (email, full_name, phone, password_salt, password_hash, role)
SELECT 'oleg.demo@photostudio.local', 'Олег Смирнов', '+33000000022', password_salt, password_hash, 'CLIENT'
FROM users WHERE email = 'client@photostudio.local';
INSERT INTO users (email, full_name, phone, password_salt, password_hash, role)
SELECT 'maria.demo@photostudio.local', 'Мария Козлова', '+33000000023', password_salt, password_hash, 'CLIENT'
FROM users WHERE email = 'client@photostudio.local';

SET @u1 = (SELECT id FROM users WHERE email = 'client@photostudio.local');
SET @u2 = (SELECT id FROM users WHERE email = 'anna.demo@photostudio.local');
SET @u3 = (SELECT id FROM users WHERE email = 'oleg.demo@photostudio.local');
SET @u4 = (SELECT id FROM users WHERE email = 'maria.demo@photostudio.local');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-09-01 15:00:00', '2026-09-01 18:00:00', 'COMPLETED', 4200.00, 1260.00, '2026-08-23 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1260.00, '2026-08-23 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-09-02 12:00:00', '2026-09-02 13:00:00', 'COMPLETED', 1200.00, 360.00, '2026-08-23 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 360.00, '2026-08-23 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 5, '2026-09-04 21:00:00', '2026-09-04 22:00:00', 'COMPLETED', 2500.00, 750.00, '2026-08-28 18:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 750.00, '2026-08-28 19:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 5, '2026-09-06 19:00:00', '2026-09-06 21:00:00', 'COMPLETED', 5600.00, 1680.00, '2026-08-27 15:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1680.00, '2026-08-27 16:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 2, '2026-09-13 09:00:00', '2026-09-13 10:00:00', 'COMPLETED', 1800.00, 540.00, '2026-09-10 07:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 4, 1), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 540.00, '2026-09-10 08:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 4, '2026-09-13 19:00:00', '2026-09-13 20:00:00', 'COMPLETED', 1700.00, 510.00, '2026-09-07 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 510.00, '2026-09-07 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 4, '2026-09-15 18:00:00', '2026-09-15 21:00:00', 'COMPLETED', 5100.00, 1530.00, '2026-09-07 14:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1530.00, '2026-09-07 15:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-09-16 17:00:00', '2026-09-16 20:00:00', 'COMPLETED', 5250.00, 1575.00, '2026-09-14 17:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 2), (@b, 2, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1575.00, '2026-09-14 18:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-09-18 11:00:00', '2026-09-18 14:00:00', 'COMPLETED', 6000.00, 1800.00, '2026-09-12 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1), (@b, 3, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1800.00, '2026-09-12 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 2, '2026-09-22 17:00:00', '2026-09-22 20:00:00', 'COMPLETED', 5700.00, 1710.00, '2026-09-21 16:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1710.00, '2026-09-21 17:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 1, '2026-09-23 17:00:00', '2026-09-23 20:00:00', 'COMPLETED', 4500.00, 1350.00, '2026-09-19 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 1), (@b, 4, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1350.00, '2026-09-19 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-09-30 16:00:00', '2026-09-30 19:00:00', 'CANCELLED', 6300.00, 1890.00, '2026-09-23 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 2), (@b, 2, 2);

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 1, '2026-10-05 11:00:00', '2026-10-05 12:00:00', 'COMPLETED', 1500.00, 450.00, '2026-09-27 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 450.00, '2026-09-27 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 3, '2026-10-06 14:00:00', '2026-10-06 15:00:00', 'COMPLETED', 2200.00, 660.00, '2026-09-29 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 2), (@b, 4, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 660.00, '2026-09-29 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-10-11 18:00:00', '2026-10-11 21:00:00', 'COMPLETED', 5400.00, 1620.00, '2026-09-28 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1620.00, '2026-09-28 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 3, '2026-10-13 10:00:00', '2026-10-13 13:00:00', 'COMPLETED', 4200.00, 1260.00, '2026-10-07 09:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1260.00, '2026-10-07 10:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-10-23 09:00:00', '2026-10-23 11:00:00', 'COMPLETED', 3000.00, 900.00, '2026-10-19 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 900.00, '2026-10-19 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 2, '2026-11-02 12:00:00', '2026-11-02 15:00:00', 'COMPLETED', 4950.00, 1485.00, '2026-10-30 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1485.00, '2026-10-30 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 4, '2026-11-03 16:00:00', '2026-11-03 18:00:00', 'COMPLETED', 3100.00, 930.00, '2026-10-25 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 7, 2), (@b, 6, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 930.00, '2026-10-25 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 5, '2026-11-09 13:00:00', '2026-11-09 15:00:00', 'COMPLETED', 5000.00, 1500.00, '2026-10-31 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1500.00, '2026-10-31 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 5, '2026-11-13 10:00:00', '2026-11-13 11:00:00', 'COMPLETED', 3100.00, 930.00, '2026-11-02 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 930.00, '2026-11-02 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 2, '2026-11-14 15:00:00', '2026-11-14 17:00:00', 'COMPLETED', 3800.00, 1140.00, '2026-11-13 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 1), (@b, 1, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1140.00, '2026-11-13 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-11-15 14:00:00', '2026-11-15 16:00:00', 'COMPLETED', 2400.00, 720.00, '2026-11-01 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 720.00, '2026-11-01 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 3, '2026-11-15 15:00:00', '2026-11-15 18:00:00', 'COMPLETED', 4950.00, 1485.00, '2026-11-13 15:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 1), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1485.00, '2026-11-13 16:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 5, '2026-11-22 09:00:00', '2026-11-22 11:00:00', 'COMPLETED', 6200.00, 1860.00, '2026-11-15 05:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1860.00, '2026-11-15 06:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 3, '2026-11-22 09:00:00', '2026-11-22 10:00:00', 'COMPLETED', 2100.00, 630.00, '2026-11-14 05:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 2), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 630.00, '2026-11-14 06:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-11-24 12:00:00', '2026-11-24 15:00:00', 'COMPLETED', 4500.00, 1350.00, '2026-11-18 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1350.00, '2026-11-18 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-11-27 19:00:00', '2026-11-27 22:00:00', 'COMPLETED', 5100.00, 1530.00, '2026-11-20 19:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1530.00, '2026-11-20 20:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 5, '2026-12-01 16:00:00', '2026-12-01 18:00:00', 'CANCELLED', 6200.00, 1860.00, '2026-11-25 16:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 7, 1), (@b, 6, 2);

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-12-02 18:00:00', '2026-12-02 19:00:00', 'COMPLETED', 1500.00, 450.00, '2026-11-21 16:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 450.00, '2026-11-21 17:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 5, '2026-12-05 10:00:00', '2026-12-05 13:00:00', 'COMPLETED', 7500.00, 2250.00, '2026-11-30 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 2250.00, '2026-11-30 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 4, '2026-12-09 19:00:00', '2026-12-09 22:00:00', 'COMPLETED', 5700.00, 1710.00, '2026-12-02 14:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 6, 2), (@b, 5, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1710.00, '2026-12-02 15:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-12-10 15:00:00', '2026-12-10 16:00:00', 'COMPLETED', 1600.00, 480.00, '2026-12-08 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 4, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 480.00, '2026-12-08 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 4, '2026-12-15 17:00:00', '2026-12-15 19:00:00', 'COMPLETED', 3200.00, 960.00, '2026-12-02 17:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 6, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 960.00, '2026-12-02 18:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-12-22 12:00:00', '2026-12-22 15:00:00', 'PENDING_PAYMENT', 5400.00, 1620.00, '2026-12-20 12:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2), (@b, 1, 1);

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 2, '2026-12-23 10:00:00', '2026-12-23 11:00:00', 'CONFIRMED', 1700.00, 510.00, '2026-12-20 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 510.00, '2026-12-20 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u4, 1, '2026-12-23 16:00:00', '2026-12-23 18:00:00', 'CONFIRMED', 3800.00, 1140.00, '2026-12-17 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2), (@b, 4, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1140.00, '2026-12-17 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-12-27 13:00:00', '2026-12-27 16:00:00', 'CONFIRMED', 5100.00, 1530.00, '2026-12-22 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1530.00, '2026-12-22 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-12-27 19:00:00', '2026-12-27 22:00:00', 'CONFIRMED', 6150.00, 1845.00, '2026-12-26 18:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 4, 2), (@b, 2, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 1845.00, '2026-12-26 19:00:00');