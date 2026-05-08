package com.pool.info.repository;

import com.pool.info.domain.PoolSlot;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class PoolSlotRepository {
    private final List<PoolSlot> slots = List.of(
            new PoolSlot(LocalTime.of(8, 0), 30, true),
            new PoolSlot(LocalTime.of(10, 0), 30, true),
            new PoolSlot(LocalTime.of(12, 0), 25, true),
            new PoolSlot(LocalTime.of(14, 0), 25, true),
            new PoolSlot(LocalTime.of(16, 0), 20, true)
    );

    public List<PoolSlot> findAllEnabled() {
        return slots.stream()
                .filter(PoolSlot::enabled)
                .toList();
    }
}
