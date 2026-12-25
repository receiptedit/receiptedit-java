package com.receiptedit;

import java.util.Optional;

/** A made document as bytes, with the API's response headers. */
public final class Document {
    private final byte[] data;
    private final String contentType;
    private final String fileName;
    private final String documentId;
    private final String total;
    private final Integer remainingMonth;
    private final boolean replayed;
    private final String idempotencyKey;

    Document(byte[] data, String contentType, String fileName, String documentId, String total,
             Integer remainingMonth, boolean replayed, String idempotencyKey) {
        this.data = data;
        this.contentType = contentType;
        this.fileName = fileName;
        this.documentId = documentId;
        this.total = total;
        this.remainingMonth = remainingMonth;
        this.replayed = replayed;
        this.idempotencyKey = idempotencyKey;
    }

    /**
     * The file: PDF or PNG, or XML for XML e-invoices.
     *
     * @return a copy of the file bytes
     */
    public byte[] getData() {
        return data.clone();
    }

    /**
     * {@code application/pdf}, {@code image/png} or {@code application/xml}.
     *
     * @return the content type
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * The suggested file name, when the API sent one.
     *
     * @return the file name
     */
    public Optional<String> getFileName() {
        return Optional.ofNullable(fileName);
    }

    /**
     * The ID stamped into the file ({@code X-ReceiptEdit-Document-Id}).
     *
     * @return the document ID
     */
    public Optional<String> getDocumentId() {
        return Optional.ofNullable(documentId);
    }

    /**
     * The total and currency, for example {@code 9.92 USD} ({@code X-ReceiptEdit-Total}).
     *
     * @return the total
     */
    public Optional<String> getTotal() {
        return Optional.ofNullable(total);
    }

    /**
     * Documents left this month ({@code X-RateLimit-Remaining-Month}).
     *
     * @return the number left, when sent
     */
    public Optional<Integer> getRemainingMonth() {
        return Optional.ofNullable(remainingMonth);
    }

    /**
     * True when the answer is a stored copy for a repeated Idempotency-Key.
     *
     * @return whether the answer was replayed
     */
    public boolean isReplayed() {
        return replayed;
    }

    /**
     * The Idempotency-Key that was sent (yours, or one the client made).
     *
     * @return the key
     */
    public String getIdempotencyKey() {
        return idempotencyKey;
    }
}
