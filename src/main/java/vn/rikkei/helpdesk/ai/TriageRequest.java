package vn.rikkei.helpdesk.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TriageRequest(
        @NotBlank(message = "Tiêu đề không được để trống")
        @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
        String subject,

        @NotBlank(message = "Nội dung không được để trống")
        @Size(max = 4000, message = "Nội dung tối đa 4000 ký tự")
        String body) {
}
