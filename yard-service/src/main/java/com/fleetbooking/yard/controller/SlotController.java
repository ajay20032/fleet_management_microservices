package com.fleetbooking.yard.controller;

import com.fleetbooking.yard.dto.SlotDto;
import com.fleetbooking.yard.dto.SlotStatusUpdateRequest;
import com.fleetbooking.yard.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SlotDto create(@Valid @RequestBody SlotDto dto) {
        return slotService.create(dto);
    }

    @GetMapping("/{id}")
    public SlotDto getById(@PathVariable Long id) {
        return slotService.getById(id);
    }

    @GetMapping
    public List<SlotDto> listAll() {
        return slotService.listAll();
    }

    @PatchMapping("/{id}/status")
    public SlotDto updateStatus(@PathVariable Long id, @Valid @RequestBody SlotStatusUpdateRequest request) {
        return slotService.updateStatus(id, request.status());
    }
}
