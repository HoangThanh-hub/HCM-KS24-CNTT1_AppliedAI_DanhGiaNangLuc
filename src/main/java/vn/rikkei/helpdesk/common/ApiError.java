package vn.rikkei.helpdesk.common;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Định dạng lỗi chung của toàn bộ API: status, error (mã lỗi), message, path, timestamp, details.
 * details chỉ có phần tử khi lỗi kiểm tra dữ liệu (mỗi phần tử: field + message).
 */
public record ApiError(int status, String error, String message, String path,
                       LocalDateTime timestamp, List<FieldViolation> details) {

    public record FieldViolation(String field, String message) {
    }

    public static ApiError of(int status, String error, String message, String path, List<FieldViolation> details) {
        return new ApiError(status, error, message, path, LocalDateTime.now(), details == null ? List.of() : details);
    }
}
