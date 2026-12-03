package vn.rikkei.helpdesk.ticket;

import java.time.LocalDateTime;

public record SlaTicketResponse(Long id, String subject, String priority, String status,
                                LocalDateTime createdAt, long hoursOpen, int slaHours) {
}
