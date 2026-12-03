package vn.rikkei.helpdesk.ticket;

import java.util.Map;

public record TicketStatsResponse(long total, Map<String, Long> byStatus, Map<String, Long> byPriority) {
}
