package vn.rikkei.helpdesk.ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AssignTicketRequest(
        @NotBlank(message = "Email người phụ trách không được để trống")
        @Email(message = "Email người phụ trách không đúng định dạng")
        String assignee) {
}
