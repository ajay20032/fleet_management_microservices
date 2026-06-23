package com.fleetbooking.vehicle.dto;

import jakarta.validation.constraints.NotBlank;

public record VehicleDto(Long id, @NotBlank String plateNumber, @NotBlank String type, String driverName) {}
