-- PostgreSQL schema for the Shipment entity
-- Run:  psql -U postgres -c "CREATE DATABASE shipment_db;"
--       psql -U postgres -d shipment_db -f database/postgres-init.sql

CREATE TABLE IF NOT EXISTS shipments (
    id                  BIGSERIAL PRIMARY KEY,
    order_id            BIGINT        NOT NULL,
    tracking_number     VARCHAR(40)   NOT NULL UNIQUE,
    carrier             VARCHAR(60)   NOT NULL,
    destination_address VARCHAR(255)  NOT NULL,
    status              VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING','SHIPPED','IN_TRANSIT','DELIVERED','CANCELLED')),
    weight_kg           NUMERIC(8,2)  NOT NULL CHECK (weight_kg > 0),
    shipping_date       DATE          NOT NULL
);

-- Sample data for the demo
INSERT INTO shipments (order_id, tracking_number, carrier, destination_address, status, weight_kg, shipping_date)
VALUES
    (1001, 'KZP-000001', 'Kazpost', 'Petropavl, Abay St 12, apt 5',        'DELIVERED',  1.20, '2026-12-01'),
    (1002, 'CDK-000002', 'CDEK',    'Astana, Mangilik El Ave 55',          'IN_TRANSIT', 3.75, '2026-12-03'),
    (1003, 'DHL-000003', 'DHL',     'Almaty, Al-Farabi Ave 77',            'SHIPPED',    0.85, '2026-12-04'),
    (1004, 'KZP-000004', 'Kazpost', 'Kokshetau, Auezov St 140',            'PENDING',    5.10, '2026-12-05')
ON CONFLICT (tracking_number) DO NOTHING;
