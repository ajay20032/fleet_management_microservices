CREATE TABLE vehicle (
    id BIGSERIAL PRIMARY KEY,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type VARCHAR(30) NOT NULL,
    driver_name VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT now()
);
