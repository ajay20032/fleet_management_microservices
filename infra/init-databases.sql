-- One Postgres instance hosting four logically separate databases for local dev.
-- In a real deployment each service would point at its own database instance.
CREATE DATABASE vehicle_db;
CREATE DATABASE yard_db;
CREATE DATABASE booking_db;
CREATE DATABASE audit_db;
