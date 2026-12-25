package com.receiptedit;

import java.util.Map;
import java.util.Optional;

/** The answer of {@link Documents#createLink}. The download URL works for 24 hours. */
public final class DocumentLink {
    private final Fields f;
    private final String documentId;
    private final Integer remaining;
    private final Totals.Summary totals;
    private final boolean replayed;
    private final String idempotencyKey;

    DocumentLink(Object json, String headerDocumentId, Integer headerRemaining, boolean replayed, String idempotencyKey) {
        this.f = new Fields(json);
        String id = f.string("document_id");
        this.documentId = id.isEmpty() && headerDocumentId != null ? headerDocumentId : id;
        Integer left = f.optInt("remaining");
        this.remaining = left != null ? left : headerRemaining;
        this.totals = new Totals.Summary(f.raw().get("totals"));
        this.replayed = replayed;
        this.idempotencyKey = idempotencyKey;
    }

    /**
     * The document ID.
     *
     * @return the document ID
     */
    public String getDocumentId() {
        return documentId;
    }

    /**
     * Link to the file, valid for 24 hours.
     *
     * @return the download URL
     */
    public String getDownloadUrl() {
        return f.string("download_url");
    }

    /**
     * A readable PDF copy, when the main file is an XML e-invoice.
     *
     * @return the PDF download URL
     */
    public Optional<String> getPdfDownloadUrl() {
        return Optional.ofNullable(f.optString("pdf_download_url"));
    }

    /**
     * When the link stops working (RFC 3339).
     *
     * @return the expiry time
     */
    public String getExpiresAt() {
        return f.string("expires_at");
    }

    /**
     * The suggested file name.
     *
     * @return the file name
     */
    public String getFileName() {
        return f.string("file_name");
    }

    /**
     * {@code pdf}, {@code png} or an e-invoice format.
     *
     * @return the format
     */
    public String getFormat() {
        return f.string("format");
    }

    /**
     * The document number used.
     *
     * @return the number
     */
    public Optional<String> getNumber() {
        return Optional.ofNullable(f.optString("number"));
    }

    /**
     * The money totals.
     *
     * @return the totals
     */
    public Totals.Summary getTotals() {
        return totals;
    }

    /**
     * Documents left this month, when the key has a monthly limit.
     *
     * @return the number left
     */
    public Optional<Integer> getRemaining() {
        return Optional.ofNullable(remaining);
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
     * The Idempotency-Key that was sent.
     *
     * @return the key
     */
    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    /**
     * The full JSON answer.
     *
     * @return the answer as a read-only map
     */
    public Map<String, Object> raw() {
        return f.raw();
    }
}
