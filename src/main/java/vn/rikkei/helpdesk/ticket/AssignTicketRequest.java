package vn.rikkei.helpdesk.ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AssignTicketRequest(
        @NotBlank(message = "assignee là bắt buộc")
        @Email(message = "Email assignee không hợp lệ")
        String assignee) {
}
