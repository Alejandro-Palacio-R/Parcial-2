package com.pool.ticket.service;

import com.pool.ticket.config.AuthPrincipal;
import com.pool.ticket.domain.Ticket;
import com.pool.ticket.dto.CreateTicketRequest;
import com.pool.ticket.dto.TicketResponse;
import com.pool.ticket.repository.TicketRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TicketService {
    private static final BigDecimal PUBLIC_POOL_PRICE = new BigDecimal("12000.00");
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "userEmail", "entryTime", "price", "status");

    private final TicketRepository tickets;

    public TicketService(TicketRepository tickets) {
        this.tickets = tickets;
    }

    public TicketResponse buyTicket(CreateTicketRequest request, AuthPrincipal user) {
        LocalDateTime entryTime = parseEntryTime(request.entryTime());
        if (entryTime.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entry time must be in the future");
        }
        return toResponse(tickets.save(new Ticket(user.userId(), user.email(), entryTime, PUBLIC_POOL_PRICE)));
    }

    public List<TicketResponse> listOwnTickets(AuthPrincipal user, String sortBy, String direction) {
        return tickets.findByUserId(user.userId(), sort(sortBy, direction)).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TicketResponse> listAllTickets(String sortBy, String direction) {
        return tickets.findAll(sort(sortBy, direction)).stream()
                .map(this::toResponse)
                .toList();
    }

    private LocalDateTime parseEntryTime(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "entryTime must use ISO format yyyy-MM-ddTHH:mm:ss");
        }
    }

    private Sort sort(String sortBy, String direction) {
        String field = sortBy == null || sortBy.isBlank() ? "entryTime" : sortBy;
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported sort field");
        }
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(sortDirection, field);
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getUserId(),
                ticket.getUserEmail(),
                ticket.getEntryTime(),
                ticket.getPrice(),
                ticket.getStatus().name()
        );
    }
}
