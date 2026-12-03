package vn.rikkei.helpdesk.ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank(message = "customerEmail là bắt buộc") @Email(message = "Email không hợp lệ") String customerEmail,
        @NotBlank(message = "subject là bắt buộc") @Size(max = 200, message = "subject tối đa 200 ký tự") String subject,
        @NotBlank(message = "body là bắt buộc") @Size(max = 4000, message = "body tối đa 4000 ký tự") String body,
        @Pattern(regexp = "^(LOW|MEDIUM|HIGH|URGENT)$", message = "priority chỉ nhận LOW, MEDIUM, HIGH, URGENT") String priority) {
}
