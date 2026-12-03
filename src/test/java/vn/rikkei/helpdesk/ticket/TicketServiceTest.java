package vn.rikkei.helpdesk.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import vn.rikkei.helpdesk.common.BusinessException;

class TicketServiceTest {

    private TicketRepository ticketRepository;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketRepository = org.mockito.Mockito.mock(TicketRepository.class);
        ticketService = new TicketService(ticketRepository);
    }

    @Test
    void searchSortsNewestFirstAndUsesDescendingIdAsTieBreaker() {
        when(ticketRepository.search(eq(null), eq(null), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        ticketService.search(null, null, 0, 10);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(ticketRepository).search(eq(null), eq(null), pageable.capture());
        assertEquals(List.of("createdAt:DESC", "id:DESC"),
                pageable.getValue().getSort().stream()
                        .map(order -> order.getProperty() + ":" + order.getDirection())
                        .toList());
    }

    @Test
    void openTicketCannotBeClosedDirectly() {
        Ticket ticket = ticketWithStatus("OPEN");
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> ticketService.changeStatus(1L, "CLOSED"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("INVALID_TRANSITION", exception.getCode());
        assertEquals("OPEN", ticket.getStatus());
    }

    @Test
    void resolvingSetsResolvedAtAndReopeningClearsIt() {
        Ticket ticket = ticketWithStatus("IN_PROGRESS");
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        ticketService.changeStatus(1L, "RESOLVED");

        LocalDateTime resolvedAt = ticket.getResolvedAt();
        assertEquals("RESOLVED", ticket.getStatus());
        org.junit.jupiter.api.Assertions.assertNotNull(resolvedAt);

        ticketService.changeStatus(1L, "IN_PROGRESS");

        assertEquals("IN_PROGRESS", ticket.getStatus());
        assertNull(ticket.getResolvedAt());
    }

    private Ticket ticketWithStatus(String status) {
        Ticket ticket = new Ticket();
        ticket.setStatus(status);
        return ticket;
    }
}
