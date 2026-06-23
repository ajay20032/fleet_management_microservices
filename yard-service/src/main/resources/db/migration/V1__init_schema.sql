CREATE TABLE yard_slot (
    id BIGSERIAL PRIMARY KEY,
    yard_name VARCHAR(60) NOT NULL,
    slot_number VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    UNIQUE (yard_name, slot_number)
);
