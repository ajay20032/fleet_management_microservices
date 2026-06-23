package com.fleetbooking.yard.service;

import com.fleetbooking.yard.dto.SlotDto;
import com.fleetbooking.yard.entity.Slot;
import com.fleetbooking.yard.entity.SlotStatus;
import com.fleetbooking.yard.exception.ResourceNotFoundException;
import com.fleetbooking.yard.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SlotService {

    private final SlotRepository slotRepository;

    public SlotDto create(SlotDto dto) {
        Slot slot = new Slot(dto.yardName(), dto.slotNumber());
        slot = slotRepository.save(slot);
        return toDto(slot);
    }

    @Transactional(readOnly = true)
    public SlotDto getById(Long id) {
        return toDto(find(id));
    }

    @Transactional(readOnly = true)
    public List<SlotDto> listAll() {
        return slotRepository.findAll().stream().map(this::toDto).toList();
    }

    // Called by booking-service when a booking moves through its lifecycle
    public SlotDto updateStatus(Long id, SlotStatus status) {
        Slot slot = find(id);
        slot.setStatus(status);
        return toDto(slot);
    }

    private Slot find(Long id) {
        return slotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Slot " + id + " not found"));
    }

    private SlotDto toDto(Slot slot) {
        return new SlotDto(slot.getId(), slot.getYardName(), slot.getSlotNumber(), slot.getStatus());
    }
}
