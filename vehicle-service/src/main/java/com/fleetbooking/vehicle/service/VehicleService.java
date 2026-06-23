package com.fleetbooking.vehicle.service;

import com.fleetbooking.vehicle.dto.VehicleDto;
import com.fleetbooking.vehicle.entity.Vehicle;
import com.fleetbooking.vehicle.exception.ResourceNotFoundException;
import com.fleetbooking.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleDto create(VehicleDto dto) {
        Vehicle vehicle = new Vehicle(dto.plateNumber(), dto.type(), dto.driverName());
        vehicle = vehicleRepository.save(vehicle);
        return toDto(vehicle);
    }

    @Transactional(readOnly = true)
    public VehicleDto getById(Long id) {
        return toDto(find(id));
    }

    @Transactional(readOnly = true)
    public List<VehicleDto> search(String query) {
        return vehicleRepository.fuzzySearchByPlate(query).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<VehicleDto> listAll() {
        return vehicleRepository.findAll().stream().map(this::toDto).toList();
    }

    private Vehicle find(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle " + id + " not found"));
    }

    private VehicleDto toDto(Vehicle vehicle) {
        return new VehicleDto(vehicle.getId(), vehicle.getPlateNumber(), vehicle.getType(), vehicle.getDriverName());
    }
}
