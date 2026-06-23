CREATE TABLE booking (
    id BIGSERIAL PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    scheduled_time TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_booking_vehicle_status ON booking (vehicle_id, status);
CREATE INDEX idx_booking_slot_status ON booking (slot_id, status);
