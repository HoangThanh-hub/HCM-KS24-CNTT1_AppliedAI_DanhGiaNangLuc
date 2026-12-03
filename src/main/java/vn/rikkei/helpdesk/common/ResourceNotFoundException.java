package vn.rikkei.helpdesk.common;

/** Không tìm thấy bản ghi: trả 404 NOT_FOUND. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
