package com.fleetbooking.booking.client;

import com.fleetbooking.booking.dto.SlotDto;
import com.fleetbooking.booking.dto.SlotStatusUpdateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "yard-service")
public interface SlotClient {

    @GetMapping("/api/slots/{id}")
    SlotDto getSlot(@PathVariable("id") Long id);

    @PatchMapping("/api/slots/{id}/status")
    SlotDto updateStatus(@PathVariable("id") Long id, @RequestBody SlotStatusUpdateRequest request);
}
