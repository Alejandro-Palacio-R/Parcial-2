package com.pool.ticket.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        Long userId,
        String userEmail,
        LocalDateTime entryTime,
        BigDecimal price,
        String status
) {
}
