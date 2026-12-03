package vn.rikkei.helpdesk.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import vn.rikkei.helpdesk.common.BusinessException;

class TicketServiceReportingTest {

    private TicketRepository ticketRepository;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketRepository = Mockito.mock(TicketRepository.class);
        ticketService = new TicketService(ticketRepository);
    }

    @Test
    void assignmentMovesOpenToInProgressAndNormalizesAssignee() {
        Ticket ticket = ticket(1L, "OPEN", "LOW", 1);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        TicketResponse response = ticketService.assign(1L, new AssignTicketRequest(" CS5@HELPDESK.VN "));

        assertEquals("IN_PROGRESS", response.status());
        assertEquals("cs5@helpdesk.vn", response.assignee());
    }

    @Test
    void assignmentRejectsResolvedTicket() {
        Ticket ticket = ticket(1L, "RESOLVED", "LOW", 1);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> ticketService.assign(1L, new AssignTicketRequest("cs5@helpdesk.vn")));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("INVALID_STATE", exception.getCode());
    }

    @Test
    void assignmentOnInProgressTicketChangesAssigneeWithoutChangingStatus() {
        Ticket ticket = ticket(1L, "IN_PROGRESS", "HIGH", 1);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        TicketResponse response = ticketService.assign(1L, new AssignTicketRequest("CS6@HELPDESK.VN"));

        assertEquals("IN_PROGRESS", response.status());
        assertEquals("cs6@helpdesk.vn", response.assignee());
    }

    @Test
    void slaBreachesAreSortedByExcessThenIdAndExcludeNonBreaches() {
        Ticket high = ticket(5L, "OPEN", "HIGH", 30);
        Ticket urgent = ticket(2L, "IN_PROGRESS", "URGENT", 10);
        Ticket medium = ticket(1L, "OPEN", "MEDIUM", 30);
        when(ticketRepository.findByStatusIn(List.of("OPEN", "IN_PROGRESS")))
                .thenReturn(List.of(high, medium, urgent));

        List<SlaTicketResponse> breaches = ticketService.getSlaBreaches();

        assertEquals(List.of(2L, 5L), breaches.stream().map(SlaTicketResponse::id).toList());
        assertEquals(6, breaches.get(0).hoursOpen() - breaches.get(0).slaHours());
        assertEquals(6, breaches.get(1).hoursOpen() - breaches.get(1).slaHours());
    }

    @Test
    void statsAlwaysIncludesEveryStatusAndPriorityAtZero() {
        when(ticketRepository.findAll()).thenReturn(List.of());

        TicketStatsResponse stats = ticketService.getStats();

        assertEquals(0, stats.total());
        assertEquals(List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"),
                stats.byStatus().keySet().stream().toList());
        assertEquals(List.of("LOW", "MEDIUM", "HIGH", "URGENT"),
                stats.byPriority().keySet().stream().toList());
        assertFalse(stats.byStatus().containsValue(null));
        assertFalse(stats.byPriority().containsValue(null));
    }

    private Ticket ticket(Long id, String status, String priority, int hoursAgo) {
        Ticket ticket = new Ticket();
        ReflectionTestUtils.setField(ticket, "id", id);
        ticket.setStatus(status);
        ticket.setPriority(priority);
        ticket.setSubject("Test");
        ticket.setCreatedAt(LocalDateTime.now().minusHours(hoursAgo));
        return ticket;
    }
}
