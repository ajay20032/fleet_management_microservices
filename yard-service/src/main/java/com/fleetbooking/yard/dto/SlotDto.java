package com.fleetbooking.yard.dto;

import com.fleetbooking.yard.entity.SlotStatus;
import jakarta.validation.constraints.NotBlank;

public record SlotDto(Long id, @NotBlank String yardName, @NotBlank String slotNumber, SlotStatus status) {}
