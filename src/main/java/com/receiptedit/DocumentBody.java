package com.receiptedit;

import java.util.Map;

/**
 * A request body for receipts and invoices: {@link ReceiptRequest}, {@link InvoiceRequest}, or
 * your own class that returns the API fields as a map.
 */
public interface DocumentBody {
    /**
     * The body as API field names and values (strings, numbers, booleans, maps and lists).
     *
     * @return the fields to send
     */
    Map<String, Object> toMap();
}
