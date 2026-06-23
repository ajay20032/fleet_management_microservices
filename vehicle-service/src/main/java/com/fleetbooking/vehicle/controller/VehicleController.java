package com.fleetbooking.vehicle.controller;

import com.fleetbooking.vehicle.dto.VehicleDto;
import com.fleetbooking.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleDto create(@Valid @RequestBody VehicleDto dto) {
        return vehicleService.create(dto);
    }

    @GetMapping("/{id}")
    public VehicleDto getById(@PathVariable Long id) {
        return vehicleService.getById(id);
    }

    @GetMapping
    public List<VehicleDto> listAll() {
        return vehicleService.listAll();
    }

    @GetMapping("/search")
    public List<VehicleDto> search(@RequestParam String q) {
        return vehicleService.search(q);
    }
}
