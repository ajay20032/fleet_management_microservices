package com.fleetbooking.booking.dto;

// Mirrors vehicle-service's VehicleDto. Kept as a separate copy on purpose -
// each service owns its own contract; a shared client library or schema
// registry is the usual next step once you have more than a couple services.
public record VehicleDto(Long id, String plateNumber, String type, String driverName) {}
