-- Тестовые данные: Автоматизация фотостудии
-- Все суммы указаны в белорусских рублях (BYN), телефоны в формате +375
-- Выполнять после schema.sql

-- Тестовые пользователи (пароли указаны в README):
--   admin@photostudio.local   / Admin123!    (ADMIN)
--   manager@photostudio.local / Manager123!  (MANAGER)
--   client@photostudio.local  / Client123!   (CLIENT)
-- Формат пароля: PBKDF2WithHmacSHA256, 120000 итераций, соль 16 байт и хеш 32 байта в Base64
INSERT INTO users (email, full_name, phone, password_salt, password_hash, role) VALUES
('admin@photostudio.local', 'Администратор', '+375291000001', '6Oa63nEJjPYwPLBhI55+Lw==', 'R4T1bleprqaZG0AYT4wqjppMvS2Y4CLp8h2jdgQ4x9A=', 'ADMIN'),
('manager@photostudio.local', 'Менеджер Мария', '+375291000002', 'OKqZKgZsibr5RS1gotd8Zg==', 'OIrOgQMcwAId4/WcTzaRqDg6DDLplhnBwO8D3Hc7Yi4=', 'MANAGER'),
('client@photostudio.local', 'Клиент Иван', '+375291000003', 'KA6GLC8ByYwWwax+TE2sFQ==', 'EFv3YdzfUYyzIp5WC2fRuT59WXSJIPwA3yoE8GnGeTk=', 'CLIENT');

INSERT INTO locations (name, address, phone) VALUES
('Студия «Центр»', 'ул. Ленина, 15', '+375291000010'),
('Студия «Лофт»', 'ул. Заводская, 7', '+375291000011');

INSERT INTO halls (location_id, name, description, area_sqm, capacity, price_per_hour) VALUES
(1, 'Белая циклорама', 'Бесшовный белый фон для каталожной и портретной съёмки', 30, 8, 40.00),
(1, 'Кирпичный лофт', 'Кирпичные стены, большие окна, естественный свет', 45, 12, 50.00),
(1, 'Интерьерная гостиная', 'Уютная гостиная для семейных и лайфстайл-съёмок', 40, 10, 45.00),
(2, 'Чёрный фон', 'Тёмный зал для контрастных портретов и съёмки продуктов', 35, 6, 35.00),
(2, 'Большой павильон', 'Просторный павильон для групповых и видеосъёмок', 90, 25, 80.00);

INSERT INTO equipment (location_id, name, price_per_hour, total_quantity) VALUES
(1, 'Импульсный свет', 10.00, 4),
(1, 'Софтбокс', 5.00, 6),
(1, 'Набор цветных фонов', 4.00, 3),
(1, 'Дым-машина', 7.00, 2),
(2, 'Импульсный свет', 10.00, 6),
(2, 'Светодиодная панель', 8.00, 4),
(2, 'Набор реквизита', 4.00, 5);
