package vn.rikkei.helpdesk.ticket;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.helpdesk.common.BadRequestException;
import vn.rikkei.helpdesk.common.BusinessException;
import vn.rikkei.helpdesk.common.PageResponse;
import vn.rikkei.helpdesk.common.ResourceNotFoundException;

@Service
@Transactional
public class TicketService {

    /** Các bước chuyển trạng thái được phép. */
    static final Map<String, List<String>> CHUYEN = Map.of(
            "OPEN", List.of("IN_PROGRESS"),
            "IN_PROGRESS", List.of("RESOLVED"),
            "RESOLVED", List.of("CLOSED", "IN_PROGRESS"),
            "CLOSED", List.of());

    private static final List<String> STATUSES = List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
    private static final List<String> PRIORITIES = List.of("LOW", "MEDIUM", "HIGH", "URGENT");
    private static final Map<String, Integer> SLA_HOURS = Map.of(
            "URGENT", 4, "HIGH", 24, "MEDIUM", 72, "LOW", 168);

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> search(String status, String priority, int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException("page phải >= 0, size từ 1 đến 50");
        }
        PageRequest p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")
                .and(Sort.by(Sort.Direction.DESC, "id")));
        return PageResponse.from(ticketRepository.search(status, priority, p).map(TicketResponse::from));
    }

    @Transactional(readOnly = true)
    public TicketResponse getById(Long id) {
        return TicketResponse.from(tim(id));
    }

    public TicketResponse create(CreateTicketRequest req) {
        Ticket t = new Ticket();
        t.setCustomerEmail(req.customerEmail().trim().toLowerCase());
        t.setSubject(req.subject().trim());
        t.setBody(req.body().trim());
        t.setPriority(req.priority() == null ? "MEDIUM" : req.priority());
        t.setStatus("OPEN");
        t.setCreatedAt(LocalDateTime.now().withNano(0));
        return TicketResponse.from(ticketRepository.save(t));
    }

    public TicketResponse changeStatus(Long id, String moi) {
        Ticket t = tim(id);
        if (!CHUYEN.get(t.getStatus()).contains(moi)) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_TRANSITION",
                    "Không chuyển được từ " + t.getStatus() + " sang " + moi);
        }
        t.setStatus(moi);
        if (moi.equals("RESOLVED")) {
            t.setResolvedAt(LocalDateTime.now().withNano(0));
        }
        if (moi.equals("IN_PROGRESS")) {
            t.setResolvedAt(null);
        }
        return TicketResponse.from(t);
    }

    public TicketResponse assign(Long id, AssignTicketRequest req) {
        Ticket t = tim(id);
        if ("OPEN".equals(t.getStatus())) {
            t.setStatus("IN_PROGRESS");
        } else if (!"IN_PROGRESS".equals(t.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_STATE",
                    "Chỉ có thể phân công yêu cầu đang mở hoặc đang xử lý");
        }
        t.setAssignee(req.assignee().trim().toLowerCase());
        return TicketResponse.from(t);
    }

    @Transactional(readOnly = true)
    public List<SlaTicketResponse> getSlaBreaches() {
        LocalDateTime now = LocalDateTime.now();
        return ticketRepository.findByStatusIn(List.of("OPEN", "IN_PROGRESS")).stream()
                .map(ticket -> {
                    int slaHours = SLA_HOURS.get(ticket.getPriority());
                    long hoursOpen = Duration.between(ticket.getCreatedAt(), now).toHours();
                    return new SlaTicketResponse(ticket.getId(), ticket.getSubject(), ticket.getPriority(),
                            ticket.getStatus(), ticket.getCreatedAt(), hoursOpen, slaHours);
                })
                .filter(ticket -> ticket.hoursOpen() > ticket.slaHours())
                .sorted(Comparator.comparingLong(
                                (SlaTicketResponse ticket) -> ticket.hoursOpen() - ticket.slaHours())
                        .reversed()
                        .thenComparing(SlaTicketResponse::id))
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketStatsResponse getStats() {
        List<Ticket> tickets = ticketRepository.findAll();
        Map<String, Long> byStatus = zeroCounts(STATUSES);
        Map<String, Long> byPriority = zeroCounts(PRIORITIES);
        for (Ticket ticket : tickets) {
            byStatus.computeIfPresent(ticket.getStatus(), (key, count) -> count + 1);
            byPriority.computeIfPresent(ticket.getPriority(), (key, count) -> count + 1);
        }
        return new TicketStatsResponse(tickets.size(), byStatus, byPriority);
    }

    private Map<String, Long> zeroCounts(List<String> keys) {
        Map<String, Long> counts = new LinkedHashMap<>();
        keys.forEach(key -> counts.put(key, 0L));
        return counts;
    }

    Ticket tim(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu hỗ trợ id=" + id));
    }
}
