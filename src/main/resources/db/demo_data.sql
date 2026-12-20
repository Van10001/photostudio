-- Демонстрационные данные для отчётов: брони за сентябрь–декабрь 2026
-- Все суммы в белорусских рублях (BYN)
-- Выполнять ОДИН раз после schema.sql и data.sql, целиком одним скриптом
-- (используются переменные сессии @u1...@u4, @b).
-- Повторный запуск продублирует брони: чтобы начать заново, выполните schema.sql и data.sql.
-- Демо-клиенты anna/oleg/maria имеют тот же пароль, что и client@photostudio.local (Client123!).

INSERT INTO users (email, full_name, phone, password_salt, password_hash, role)
SELECT 'anna.demo@photostudio.local', 'Анна Петрова', '+375291000021', password_salt, password_hash, 'CLIENT'
FROM users WHERE email = 'client@photostudio.local';
INSERT INTO users (email, full_name, phone, password_salt, password_hash, role)
SELECT 'oleg.demo@photostudio.local', 'Олег Смирнов', '+375291000022', password_salt, password_hash, 'CLIENT'
FROM users WHERE email = 'client@photostudio.local';
INSERT INTO users (email, full_name, phone, password_salt, password_hash, role)
SELECT 'maria.demo@photostudio.local', 'Мария Козлова', '+375291000023', password_salt, password_hash, 'CLIENT'
FROM users WHERE email = 'client@photostudio.local';

SET @u1 = (SELECT id FROM users WHERE email = 'client@photostudio.local');
SET @u2 = (SELECT id FROM users WHERE email = 'anna.demo@photostudio.local');
SET @u3 = (SELECT id FROM users WHERE email = 'oleg.demo@photostudio.local');
SET @u4 = (SELECT id FROM users WHERE email = 'maria.demo@photostudio.local');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-09-01 15:00:00', '2026-09-01 18:00:00', 'COMPLETED', 135.00, 40.50, '2026-08-23 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 40.50, '2026-08-23 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-09-02 12:00:00', '2026-09-02 13:00:00', 'COMPLETED', 40.00, 12.00, '2026-08-23 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 12.00, '2026-08-23 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 5, '2026-09-04 21:00:00', '2026-09-04 22:00:00', 'COMPLETED', 80.00, 24.00, '2026-08-28 18:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 24.00, '2026-08-28 19:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 5, '2026-09-06 19:00:00', '2026-09-06 21:00:00', 'COMPLETED', 180.00, 54.00, '2026-08-27 15:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 54.00, '2026-08-27 16:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 2, '2026-09-13 09:00:00', '2026-09-13 10:00:00', 'COMPLETED', 61.00, 18.30, '2026-09-10 07:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 4, 1), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 18.30, '2026-09-10 08:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 4, '2026-09-13 19:00:00', '2026-09-13 20:00:00', 'COMPLETED', 55.00, 16.50, '2026-09-07 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 16.50, '2026-09-07 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 4, '2026-09-15 18:00:00', '2026-09-15 21:00:00', 'COMPLETED', 165.00, 49.50, '2026-09-07 14:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 49.50, '2026-09-07 15:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-09-16 17:00:00', '2026-09-16 20:00:00', 'COMPLETED', 174.00, 52.20, '2026-09-14 17:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 2), (@b, 2, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 52.20, '2026-09-14 18:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-09-18 11:00:00', '2026-09-18 14:00:00', 'COMPLETED', 204.00, 61.20, '2026-09-12 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1), (@b, 3, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 61.20, '2026-09-12 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 2, '2026-09-22 17:00:00', '2026-09-22 20:00:00', 'COMPLETED', 192.00, 57.60, '2026-09-21 16:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 57.60, '2026-09-21 17:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 1, '2026-09-23 17:00:00', '2026-09-23 20:00:00', 'COMPLETED', 153.00, 45.90, '2026-09-19 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 1), (@b, 4, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 45.90, '2026-09-19 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-09-30 16:00:00', '2026-09-30 19:00:00', 'CANCELLED', 210.00, 63.00, '2026-09-23 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 2), (@b, 2, 2);

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 1, '2026-10-05 11:00:00', '2026-10-05 12:00:00', 'COMPLETED', 50.00, 15.00, '2026-09-27 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 15.00, '2026-09-27 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 3, '2026-10-06 14:00:00', '2026-10-06 15:00:00', 'COMPLETED', 72.00, 21.60, '2026-09-29 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 2), (@b, 4, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 21.60, '2026-09-29 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-10-11 18:00:00', '2026-10-11 21:00:00', 'COMPLETED', 180.00, 54.00, '2026-09-28 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 54.00, '2026-09-28 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 3, '2026-10-13 10:00:00', '2026-10-13 13:00:00', 'COMPLETED', 135.00, 40.50, '2026-10-07 09:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 40.50, '2026-10-07 10:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-10-23 09:00:00', '2026-10-23 11:00:00', 'COMPLETED', 100.00, 30.00, '2026-10-19 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 30.00, '2026-10-19 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 2, '2026-11-02 12:00:00', '2026-11-02 15:00:00', 'COMPLETED', 165.00, 49.50, '2026-10-30 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 49.50, '2026-10-30 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 4, '2026-11-03 16:00:00', '2026-11-03 18:00:00', 'COMPLETED', 102.00, 30.60, '2026-10-25 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 7, 2), (@b, 6, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 30.60, '2026-10-25 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 5, '2026-11-09 13:00:00', '2026-11-09 15:00:00', 'COMPLETED', 160.00, 48.00, '2026-10-31 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 48.00, '2026-10-31 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 5, '2026-11-13 10:00:00', '2026-11-13 11:00:00', 'COMPLETED', 100.00, 30.00, '2026-11-02 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 30.00, '2026-11-02 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 2, '2026-11-14 15:00:00', '2026-11-14 17:00:00', 'COMPLETED', 128.00, 38.40, '2026-11-13 10:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 1), (@b, 1, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 38.40, '2026-11-13 11:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-11-15 14:00:00', '2026-11-15 16:00:00', 'COMPLETED', 80.00, 24.00, '2026-11-01 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 24.00, '2026-11-01 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 3, '2026-11-15 15:00:00', '2026-11-15 18:00:00', 'COMPLETED', 162.00, 48.60, '2026-11-13 15:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 1), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 48.60, '2026-11-13 16:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 5, '2026-11-22 09:00:00', '2026-11-22 11:00:00', 'COMPLETED', 200.00, 60.00, '2026-11-15 05:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 5, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 60.00, '2026-11-15 06:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 3, '2026-11-22 09:00:00', '2026-11-22 10:00:00', 'COMPLETED', 69.00, 20.70, '2026-11-14 05:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 2), (@b, 3, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 20.70, '2026-11-14 06:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-11-24 12:00:00', '2026-11-24 15:00:00', 'COMPLETED', 150.00, 45.00, '2026-11-18 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 45.00, '2026-11-18 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-11-27 19:00:00', '2026-11-27 22:00:00', 'COMPLETED', 165.00, 49.50, '2026-11-20 19:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 1, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 49.50, '2026-11-20 20:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 5, '2026-12-01 16:00:00', '2026-12-01 18:00:00', 'CANCELLED', 200.00, 60.00, '2026-11-25 16:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 7, 1), (@b, 6, 2);

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-12-02 18:00:00', '2026-12-02 19:00:00', 'COMPLETED', 50.00, 15.00, '2026-11-21 16:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 15.00, '2026-11-21 17:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 5, '2026-12-05 10:00:00', '2026-12-05 13:00:00', 'COMPLETED', 240.00, 72.00, '2026-11-30 08:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 72.00, '2026-11-30 09:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u3, 4, '2026-12-09 19:00:00', '2026-12-09 22:00:00', 'COMPLETED', 183.00, 54.90, '2026-12-02 14:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 6, 2), (@b, 5, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 54.90, '2026-12-02 15:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-12-10 15:00:00', '2026-12-10 16:00:00', 'COMPLETED', 52.00, 15.60, '2026-12-08 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 4, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 15.60, '2026-12-08 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 4, '2026-12-15 17:00:00', '2026-12-15 19:00:00', 'COMPLETED', 102.00, 30.60, '2026-12-02 17:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 6, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 30.60, '2026-12-02 18:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 1, '2026-12-22 12:00:00', '2026-12-22 15:00:00', 'PENDING_PAYMENT', 180.00, 54.00, '2026-12-20 12:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2), (@b, 1, 1);

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u2, 2, '2026-12-23 10:00:00', '2026-12-23 11:00:00', 'CONFIRMED', 58.00, 17.40, '2026-12-20 06:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 3, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 17.40, '2026-12-20 07:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u4, 1, '2026-12-23 16:00:00', '2026-12-23 18:00:00', 'CONFIRMED', 128.00, 38.40, '2026-12-17 13:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2), (@b, 4, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 38.40, '2026-12-17 14:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 3, '2026-12-27 13:00:00', '2026-12-27 16:00:00', 'CONFIRMED', 165.00, 49.50, '2026-12-22 11:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 2, 2);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 49.50, '2026-12-22 12:00:00');

INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at)
VALUES (@u1, 2, '2026-12-27 19:00:00', '2026-12-27 22:00:00', 'CONFIRMED', 207.00, 62.10, '2026-12-26 18:00:00');
SET @b = LAST_INSERT_ID();
INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (@b, 4, 2), (@b, 2, 1);
INSERT INTO payments (booking_id, amount, paid_at) VALUES (@b, 62.10, '2026-12-26 19:00:00');
