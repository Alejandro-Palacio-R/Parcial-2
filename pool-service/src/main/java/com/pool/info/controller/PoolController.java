package com.pool.info.controller;

import com.pool.info.dto.PoolSlotResponse;
import com.pool.info.service.PoolScheduleService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pool")
public class PoolController {
    private final PoolScheduleService scheduleService;

    public PoolController(PoolScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/slots")
    List<PoolSlotResponse> slots() {
        return scheduleService.availableSlots();
    }
}
