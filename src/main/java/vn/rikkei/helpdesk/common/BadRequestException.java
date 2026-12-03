package vn.rikkei.helpdesk.common;

/** Tham số sai: trả 400 BAD_REQUEST. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
