-- Схема БД: Автоматизация фотостудии (аренда залов)
-- MySQL 8.4+ / 9.x, InnoDB, utf8mb4
-- Выполнять в базе photostudio под пользователем photostudio_app

DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS booking_equipment;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS halls;
DROP TABLE IF EXISTS locations;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(20)  NULL,
    password_salt VARCHAR(32)  NOT NULL,
    password_hash VARCHAR(64)  NOT NULL,
    role          ENUM('CLIENT', 'MANAGER', 'ADMIN') NOT NULL DEFAULT 'CLIENT',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE locations (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    name    VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone   VARCHAR(20)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_locations_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE halls (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    location_id    BIGINT        NOT NULL,
    name           VARCHAR(100)  NOT NULL,
    description    VARCHAR(500)  NULL,
    area_sqm       SMALLINT      NOT NULL,
    capacity       SMALLINT      NOT NULL,
    price_per_hour DECIMAL(10,2) NOT NULL,
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uq_halls_location_name (location_id, name),
    CONSTRAINT fk_halls_location FOREIGN KEY (location_id) REFERENCES locations (id),
    CONSTRAINT ck_halls_area     CHECK (area_sqm > 0),
    CONSTRAINT ck_halls_capacity CHECK (capacity > 0),
    CONSTRAINT ck_halls_price    CHECK (price_per_hour > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE equipment (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    location_id    BIGINT        NOT NULL,
    name           VARCHAR(100)  NOT NULL,
    price_per_hour DECIMAL(10,2) NOT NULL,
    total_quantity INT           NOT NULL,
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uq_equipment_location_name (location_id, name),
    CONSTRAINT fk_equipment_location FOREIGN KEY (location_id) REFERENCES locations (id),
    CONSTRAINT ck_equipment_price    CHECK (price_per_hour >= 0),
    CONSTRAINT ck_equipment_quantity CHECK (total_quantity > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE bookings (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    user_id           BIGINT        NOT NULL,
    hall_id           BIGINT        NOT NULL,
    start_time        DATETIME      NOT NULL,
    end_time          DATETIME      NOT NULL,
    status            ENUM('PENDING_PAYMENT', 'CONFIRMED', 'COMPLETED', 'CANCELLED')
                                    NOT NULL DEFAULT 'PENDING_PAYMENT',
    total_price       DECIMAL(10,2) NOT NULL,
    prepayment_amount DECIMAL(10,2) NOT NULL,
    created_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_bookings_hall_time (hall_id, start_time, end_time),
    KEY idx_bookings_user (user_id),
    KEY idx_bookings_status (status),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_bookings_hall FOREIGN KEY (hall_id) REFERENCES halls (id),
    CONSTRAINT ck_bookings_interval   CHECK (end_time > start_time),
    CONSTRAINT ck_bookings_total      CHECK (total_price >= 0),
    CONSTRAINT ck_bookings_prepayment CHECK (prepayment_amount >= 0 AND prepayment_amount <= total_price)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE booking_equipment (
    booking_id   BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    quantity     INT    NOT NULL,
    PRIMARY KEY (booking_id, equipment_id),
    CONSTRAINT fk_be_booking   FOREIGN KEY (booking_id)   REFERENCES bookings (id),
    CONSTRAINT fk_be_equipment FOREIGN KEY (equipment_id) REFERENCES equipment (id),
    CONSTRAINT ck_be_quantity  CHECK (quantity > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE payments (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    booking_id BIGINT        NOT NULL,
    amount     DECIMAL(10,2) NOT NULL,
    paid_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_payments_booking (booking_id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT ck_payments_amount  CHECK (amount > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
