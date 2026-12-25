package com.receiptedit;

/**
 * Error codes the API and this client use. {@link ReceiptEditException#getCode()} can also hold
 * codes the API adds later, or {@code HTTP_<status>} when an answer had no code.
 */
public final class ErrorCodes {
    private ErrorCodes() {
    }

    /** The request body or a parameter is not valid. The exception names the field. */
    public static final String INVALID_INPUT = "INVALID_INPUT";
    /** The e-invoice part of an invoice body is not complete. */
    public static final String EINVOICE_INPUT = "EINVOICE_INPUT";
    /** A made e-invoice failed the official rules. See {@link ReceiptEditException#getDetails()}. */
    public static final String EINVOICE_RULES_FAILED = "EINVOICE_RULES_FAILED";
    /** The call needs an API key and none was set. */
    public static final String KEY_REQUIRED = "KEY_REQUIRED";
    /** The API key is not valid. */
    public static final String INVALID_KEY = "INVALID_KEY";
    /** The API key was blocked. */
    public static final String KEY_BLOCKED = "KEY_BLOCKED";
    /** The seller name is a brand from the ReceiptEdit catalog. */
    public static final String BRAND_NOT_ALLOWED = "BRAND_NOT_ALLOWED";
    /** The Idempotency-Key was used before with a different body. */
    public static final String IDEMPOTENCY_KEY_REUSED = "IDEMPOTENCY_KEY_REUSED";
    /** A call with the same Idempotency-Key is still running. Retried. */
    public static final String IDEMPOTENCY_IN_PROGRESS = "IDEMPOTENCY_IN_PROGRESS";
    /** The per-minute limit was hit. Retried. */
    public static final String RATE_LIMITED = "RATE_LIMITED";
    /** The monthly document limit was hit. Not retried. */
    public static final String MONTHLY_LIMIT = "MONTHLY_LIMIT";
    /** The server is busy. Retried. */
    public static final String BUSY = "BUSY";
    /** A sales tax state lookup found no such state. */
    public static final String STATE_NOT_FOUND = "STATE_NOT_FOUND";
    /** A sales tax ZIP lookup found no such ZIP code. */
    public static final String ZIP_NOT_FOUND = "ZIP_NOT_FOUND";
    /** A tax rate lookup found no such country or region. */
    public static final String NOT_FOUND = "NOT_FOUND";
    /** The API answered with something that is not the expected JSON. */
    public static final String INVALID_RESPONSE = "INVALID_RESPONSE";
    /** The request could not be sent or the answer could not be read. */
    public static final String NETWORK_ERROR = "NETWORK_ERROR";
    /** No answer came within the time limit. */
    public static final String TIMEOUT = "TIMEOUT";
}
