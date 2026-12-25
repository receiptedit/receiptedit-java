package com.receiptedit;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * An error from the ReceiptEdit API, or a network failure or timeout (status 0).
 *
 * <pre>{@code
 * try {
 *     client.salesTax().zip("00000");
 * } catch (ReceiptEditException e) {
 *     if (ErrorCodes.ZIP_NOT_FOUND.equals(e.getCode())) {
 *         System.out.println("unknown ZIP code");
 *     }
 * }
 * }</pre>
 */
public class ReceiptEditException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** The HTTP status, or 0. */
    private final int status;
    /** The API error code. */
    private final String code;
    /** The input field at fault, or null. */
    private final String field;
    private final transient List<EInvoiceIssue> details;
    /** The Retry-After wait, or null. */
    private final Duration retryAfter;
    /** The raw answer body. */
    private final byte[] body;

    /**
     * Makes an error. The client makes these; you rarely need to.
     *
     * @param status the HTTP status, or 0
     * @param code the error code, see {@link ErrorCodes}
     * @param message the human readable message
     * @param field the input field at fault, or null
     * @param details the failed e-invoice rules, or null
     * @param retryAfter the Retry-After wait, or null
     * @param body the raw answer body, or null
     * @param cause the underlying error, or null
     */
    public ReceiptEditException(int status, String code, String message, String field,
                                List<EInvoiceIssue> details, Duration retryAfter, byte[] body, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.code = code;
        this.field = field;
        this.details = details == null ? Collections.emptyList() : Collections.unmodifiableList(details);
        this.retryAfter = retryAfter;
        this.body = body == null ? new byte[0] : body.clone();
    }

    static ReceiptEditException input(String field, String message) {
        return new ReceiptEditException(0, ErrorCodes.INVALID_INPUT, message, field, null, null, null, null);
    }

    /**
     * The HTTP status, or 0 for network errors, timeouts and input the client refused before sending.
     *
     * @return the HTTP status
     */
    public int getStatus() {
        return status;
    }

    /**
     * The API error code, for example {@code INVALID_INPUT}, {@code RATE_LIMITED},
     * {@code STATE_NOT_FOUND} or {@code ZIP_NOT_FOUND}. See {@link ErrorCodes}.
     *
     * @return the error code
     */
    public String getCode() {
        return code;
    }

    /**
     * The input field at fault, for example {@code items[0].unit_price}.
     *
     * @return the field, if the API named one
     */
    public Optional<String> getField() {
        return Optional.ofNullable(field);
    }

    /**
     * Each official rule that failed, for {@code EINVOICE_RULES_FAILED}.
     *
     * @return the failed rules, possibly empty
     */
    public List<EInvoiceIssue> getDetails() {
        return details;
    }

    /**
     * The Retry-After header, when the answer had one.
     *
     * @return the wait the API asked for
     */
    public Optional<Duration> getRetryAfter() {
        return Optional.ofNullable(retryAfter);
    }

    /**
     * The raw answer body.
     *
     * @return a copy of the body bytes
     */
    public byte[] getBody() {
        return body.clone();
    }

    /**
     * True for {@code STATE_NOT_FOUND}, {@code ZIP_NOT_FOUND} and {@code NOT_FOUND}.
     *
     * @return whether this is a not found error
     */
    public boolean isNotFound() {
        return ErrorCodes.STATE_NOT_FOUND.equals(code) || ErrorCodes.ZIP_NOT_FOUND.equals(code)
                || ErrorCodes.NOT_FOUND.equals(code);
    }

    /**
     * True when the client retries this error: {@code 503 BUSY}, {@code 429 RATE_LIMITED} and
     * {@code 409 IDEMPOTENCY_IN_PROGRESS}.
     *
     * @return whether the client retries this error
     */
    public boolean isRetryable() {
        return (status == 503 && ErrorCodes.BUSY.equals(code))
                || (status == 429 && ErrorCodes.RATE_LIMITED.equals(code))
                || (status == 409 && ErrorCodes.IDEMPOTENCY_IN_PROGRESS.equals(code));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("receiptedit: ").append(code);
        if (status != 0) {
            sb.append(" (HTTP ").append(status).append(')');
        }
        if (getMessage() != null && !getMessage().isEmpty()) {
            sb.append(": ").append(getMessage());
        }
        if (field != null) {
            sb.append(" [field ").append(field).append(']');
        }
        return sb.toString();
    }

    /** Builds the error for a non-2xx answer. */
    static ReceiptEditException fromResponse(int status, String retryAfterHeader, byte[] body) {
        String code = "HTTP_" + status;
        String message = "Request failed with HTTP " + status;
        String field = null;
        List<EInvoiceIssue> details = null;
        try {
            Object parsed = Json.parse(new String(body, StandardCharsets.UTF_8));
            if (parsed instanceof Map) {
                Fields root = new Fields(parsed);
                Object error = root.raw().get("error");
                if (error instanceof String) {
                    // Sales tax 404s: {"error": "state_not_found" or "zip_not_found", "message": ...}
                    if (!((String) error).isEmpty()) {
                        code = ((String) error).toUpperCase(java.util.Locale.ROOT);
                    }
                    String m = root.optString("message");
                    if (m != null && !m.isEmpty()) {
                        message = m;
                    }
                } else if (error instanceof Map) {
                    Fields detail = new Fields(error);
                    String c = detail.optString("code");
                    if (c != null && !c.isEmpty()) {
                        code = c;
                    }
                    String m = detail.optString("message");
                    if (m != null && !m.isEmpty()) {
                        message = m;
                    }
                    String f = detail.optString("field");
                    if (f != null && !f.isEmpty()) {
                        field = f;
                    }
                    details = detail.list("details", EInvoiceIssue::new);
                }
            }
        } catch (IllegalArgumentException notJson) {
            // keep the HTTP_<status> code
        }
        return new ReceiptEditException(status, code, message, field, details,
                parseRetryAfter(retryAfterHeader, ZonedDateTime.now()), body, null);
    }

    /** Reads a Retry-After value: seconds, or an HTTP date. */
    static Duration parseRetryAfter(String value, ZonedDateTime now) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String v = value.trim();
        try {
            double seconds = Double.parseDouble(v);
            if (Double.isNaN(seconds) || Double.isInfinite(seconds)) {
                return null;
            }
            return Duration.ofMillis(Math.round(Math.max(0, seconds) * 1000));
        } catch (NumberFormatException notSeconds) {
            try {
                ZonedDateTime at = ZonedDateTime.parse(v, DateTimeFormatter.RFC_1123_DATE_TIME);
                Duration d = Duration.between(now, at);
                return d.isNegative() ? Duration.ZERO : d;
            } catch (DateTimeParseException notDate) {
                return null;
            }
        }
    }
}
