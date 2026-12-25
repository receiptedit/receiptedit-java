package com.receiptedit;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Makes one kind of document: {@link ReceiptEditClient#receipts()} or
 * {@link ReceiptEditClient#invoices()}.
 */
public final class Documents {
    private final ReceiptEditClient client;
    private final String path;

    Documents(ReceiptEditClient client, String path) {
        this.client = client;
        this.path = path;
    }

    /**
     * Makes the document and returns the file bytes (PDF or PNG, or XML for XML e-invoices).
     * Needs an API key. The client makes a random Idempotency-Key and sends it on every attempt.
     *
     * <pre>{@code
     * ReceiptEditClient client = ReceiptEditClient.builder().apiKey("re_live_your_key").build();
     * Document doc = client.receipts().create(new ReceiptRequest()
     *     .seller(Party.named("Corner Cafe"))
     *     .items(Item.of("Latte", 2, 4.50))
     *     .taxRate(10.25));
     * Files.write(Path.of("receipt.pdf"), doc.getData());
     * }</pre>
     *
     * @param body a {@link ReceiptRequest}, an {@link InvoiceRequest} or your own body
     * @return the file and its headers
     * @throws ReceiptEditException on an API or network error
     */
    public Document create(DocumentBody body) {
        return create(body, null);
    }

    /**
     * Like {@link #create(DocumentBody)}, with your own Idempotency-Key.
     *
     * @param body the body
     * @param idempotencyKey any unique value up to 100 characters, for example your order number.
     *     The same key with the same body returns the same document for 24 hours and is not
     *     counted again. Null makes a random UUID.
     * @return the file and its headers
     * @throws ReceiptEditException on an API or network error
     */
    public Document create(DocumentBody body, String idempotencyKey) {
        String key = keyOrNew(idempotencyKey);
        ReceiptEditClient.Response r = send(body, "file", key);
        String type = r.header("Content-Type");
        return new Document(r.body, type == null ? "application/octet-stream" : type,
                fileName(r.header("Content-Disposition")), r.header("X-ReceiptEdit-Document-Id"),
                r.header("X-ReceiptEdit-Total"), toInt(r.header("X-RateLimit-Remaining-Month")),
                "true".equals(r.header("Idempotent-Replayed")), key);
    }

    /**
     * Makes the document and returns a download link that works for 24 hours. Needs an API key.
     *
     * @param body a {@link ReceiptRequest}, an {@link InvoiceRequest} or your own body
     * @return the link and totals
     * @throws ReceiptEditException on an API or network error
     */
    public DocumentLink createLink(DocumentBody body) {
        return createLink(body, null);
    }

    /**
     * Like {@link #createLink(DocumentBody)}, with your own Idempotency-Key.
     *
     * @param body the body
     * @param idempotencyKey your key, or null for a random UUID
     * @return the link and totals
     * @throws ReceiptEditException on an API or network error
     */
    public DocumentLink createLink(DocumentBody body, String idempotencyKey) {
        String key = keyOrNew(idempotencyKey);
        ReceiptEditClient.Response r = send(body, "link", key);
        return new DocumentLink(ReceiptEditClient.parse(r), r.header("X-ReceiptEdit-Document-Id"),
                toInt(r.header("X-RateLimit-Remaining-Month")), "true".equals(r.header("Idempotent-Replayed")), key);
    }

    /**
     * Works out the totals without making a file. It runs the same input checks as
     * {@link #create(DocumentBody)}, so it is a free way to test a body. No key needed and not
     * counted.
     *
     * @param body the body
     * @return the totals and each worked-out line
     * @throws ReceiptEditException on an API or network error
     */
    public Totals totals(DocumentBody body) {
        return new Totals(client.postJson(path + "/totals", body.toMap()));
    }

    private ReceiptEditClient.Response send(DocumentBody body, String output, String key) {
        if (!client.hasKey()) {
            throw new ReceiptEditException(401, ErrorCodes.KEY_REQUIRED,
                    "An API key is needed to make documents. Get a free key at https://receiptedit.com/account/developer.",
                    null, null, null, null, null);
        }
        Map<String, Object> fields = new LinkedHashMap<>(body.toMap());
        fields.put("output", output);
        // One key for every attempt of this call, so a retry never makes a second document.
        return client.send("POST", path, Json.write(fields), true, key);
    }

    private static String keyOrNew(String key) {
        return key == null || key.isEmpty() ? UUID.randomUUID().toString() : key;
    }

    static String fileName(String disposition) {
        if (disposition == null) {
            return null;
        }
        int start = disposition.indexOf("filename=\"");
        if (start < 0) {
            return null;
        }
        start += "filename=\"".length();
        int end = disposition.indexOf('"', start);
        return end > start ? disposition.substring(start, end) : null;
    }

    private static Integer toInt(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
