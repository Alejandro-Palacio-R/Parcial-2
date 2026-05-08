package com.pool.ticket.controller;

import com.pool.ticket.config.AuthPrincipal;
import com.pool.ticket.dto.CreateTicketRequest;
import com.pool.ticket.dto.TicketResponse;
import com.pool.ticket.service.TicketService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    TicketResponse buyTicket(@RequestBody CreateTicketRequest request, @AuthenticationPrincipal AuthPrincipal user) {
        return ticketService.buyTicket(request, user);
    }

    @GetMapping("/mine")
    List<TicketResponse> mine(
            @AuthenticationPrincipal AuthPrincipal user,
            @RequestParam(name = "sortBy", defaultValue = "entryTime") String sortBy,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        return ticketService.listOwnTickets(user, sortBy, direction);
    }

    @GetMapping("/admin/all")
    List<TicketResponse> all(
            @RequestParam(name = "sortBy", defaultValue = "entryTime") String sortBy,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        return ticketService.listAllTickets(sortBy, direction);
    }
}
