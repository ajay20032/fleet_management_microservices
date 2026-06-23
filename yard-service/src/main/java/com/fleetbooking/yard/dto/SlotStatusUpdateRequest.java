package com.fleetbooking.yard.dto;

import com.fleetbooking.yard.entity.SlotStatus;
import jakarta.validation.constraints.NotNull;

public record SlotStatusUpdateRequest(@NotNull SlotStatus status) {}
