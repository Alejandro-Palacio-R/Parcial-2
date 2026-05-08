package com.pool.info.service;

import com.pool.info.dto.PoolSlotResponse;
import com.pool.info.repository.PoolSlotRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PoolScheduleService {
    private final PoolSlotRepository slots;

    public PoolScheduleService(PoolSlotRepository slots) {
        this.slots = slots;
    }

    public List<PoolSlotResponse> availableSlots() {
        return slots.findAllEnabled().stream()
                .map(slot -> new PoolSlotResponse(slot.time().toString(), slot.capacity()))
                .toList();
    }
}
