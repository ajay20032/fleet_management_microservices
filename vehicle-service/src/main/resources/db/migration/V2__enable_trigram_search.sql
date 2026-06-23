CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_vehicle_plate_trgm ON vehicle USING gin (plate_number gin_trgm_ops);
