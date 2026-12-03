package vn.rikkei.helpdesk.ticket;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rikkei.helpdesk.common.PageResponse;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public PageResponse<TicketResponse> search(@RequestParam(required = false) String status,
                                               @RequestParam(required = false) String priority,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return ticketService.search(status, priority, page, size);
    }

    @GetMapping("/{id}")
    public TicketResponse getById(@PathVariable Long id) {
        return ticketService.getById(id);
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest req) {
        TicketResponse res = ticketService.create(req);
        return ResponseEntity.created(URI.create("/api/tickets/" + res.id())).body(res);
    }

    @PatchMapping("/{id}/status")
    public TicketResponse changeStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest req) {
        return ticketService.changeStatus(id, req.status());
    }

    @PostMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable Long id, @Valid @RequestBody AssignTicketRequest req) {
        return ticketService.assign(id, req);
    }

    @GetMapping("/sla-breaches")
    public List<SlaTicketResponse> slaBreaches() {
        return ticketService.getSlaBreaches();
    }

    @GetMapping("/stats")
    public TicketStatsResponse stats() {
        return ticketService.getStats();
    }
}
