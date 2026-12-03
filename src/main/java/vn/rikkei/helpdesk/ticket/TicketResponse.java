package vn.rikkei.helpdesk.ticket;

import java.time.LocalDateTime;

public record TicketResponse(Long id, String customerEmail, String subject, String body, String category,
                             String priority, String status, String assignee,
                             LocalDateTime createdAt, LocalDateTime resolvedAt) {

    public static TicketResponse from(Ticket t) {
        return new TicketResponse(t.getId(), t.getCustomerEmail(), t.getSubject(), t.getBody(), t.getCategory(),
                t.getPriority(), t.getStatus(), t.getAssignee(), t.getCreatedAt(), t.getResolvedAt());
    }
}
