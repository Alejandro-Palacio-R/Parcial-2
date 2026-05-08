package com.pool.ticket.repository;

import com.pool.ticket.domain.Ticket;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserId(Long userId, Sort sort);
}
