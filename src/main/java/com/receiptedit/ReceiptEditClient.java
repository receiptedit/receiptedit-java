package com.receiptedit;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;

/**
 * A client for the ReceiptEdit API, the free receipt maker and invoice generator. Make one and
 * reuse it; it is safe to share between threads.
 *
 * <pre>{@code
 * ReceiptEditClient client = ReceiptEditClient.create();
 * ZipSalesTax tax = client.salesTax().zip("98101");
 * System.out.println(tax.getZip() + ": " + tax.getRatePct() + "%");
 * }</pre>
 */
public final class ReceiptEditClient {
    /** The version of this library. */
    public static final String VERSION = "1.0.0";
    /** The API host the client talks to by default. */
    public static final String DEFAULT_BASE_URL = "https://receiptedit.com";

    private static final String ACCEPT = "application/json, application/pdf, image/png, application/xml";

    private final String apiKey;
    private final String baseUrl;
    private final int maxRetries;
    private final Duration maxRetryDelay;
    private final Duration timeout;
    private final String userAgent;
    private final HttpClient http;

    private ReceiptEditClient(Builder b) {
        this.apiKey = b.apiKey;
        this.baseUrl = b.baseUrl;
        this.maxRetries = b.maxRetries;
        this.maxRetryDelay = b.maxRetryDelay;
        this.timeout = b.timeout;
        this.userAgent = b.userAgent;
        this.http = b.httpClient != null ? b.httpClient
                : HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
                        .connectTimeout(Duration.ofSeconds(30)).build();
    }

    /**
     * A client for https://receiptedit.com with the key in {@code RECEIPTEDIT_API_KEY}, if set.
     *
     * @return the client
     */
    public static ReceiptEditClient create() {
        return builder().build();
    }

    /**
     * Starts a builder with the default settings.
     *
     * @return the builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The API host the client talks to.
     *
     * @return the base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * The User-Agent the client sends.
     *
     * @return the User-Agent
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * Receipts: receipts, donation receipts and rent receipts.
     *
     * @return the receipt calls
     */
    public Documents receipts() {
        return new Documents(this, "/api/v1/receipts");
    }

    /**
     * Invoices: invoices, quotes, estimates, proforma invoices, credit notes, purchase orders and
     * packing slips.
     *
     * @return the invoice calls
     */
    public Documents invoices() {
        return new Documents(this, "/api/v1/invoices");
    }

    /**
     * US sales tax by ZIP code or state. No key needed.
     *
     * @return the sales tax calls
     */
    public SalesTax salesTax() {
        return new SalesTax(this);
    }

    /**
     * VAT, GST and sales tax rates by country and region. No key needed.
     *
     * @return the tax rate calls
     */
    public TaxRates taxRates() {
        return new TaxRates(this);
    }

    /**
     * Lists the receipt and invoice layouts, document types and languages. No key needed.
     *
     * @return the layouts
     * @throws ReceiptEditException on an API or network error
     */
    public Layouts layouts() {
        return new Layouts(getJson("/api/v1/layouts"));
    }

    boolean hasKey() {
        return apiKey != null;
    }

    Object getJson(String path) {
        return parse(send("GET", path, null, false, null));
    }

    Object postJson(String path, Object body) {
        return parse(send("POST", path, Json.write(body), false, null));
    }

    static Object parse(Response r) {
        try {
            return Json.parse(new String(r.body, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            throw new ReceiptEditException(r.status, ErrorCodes.INVALID_RESPONSE,
                    "the API answer is not the expected JSON: " + e.getMessage(), null, null, null, r.body, e);
        }
    }

    static final class Response {
        final int status;
        final HttpResponse<byte[]> raw;
        final byte[] body;

        Response(HttpResponse<byte[]> raw) {
            this.raw = raw;
            this.status = raw.statusCode();
            this.body = raw.body() == null ? new byte[0] : raw.body();
        }

        String header(String name) {
            return raw.headers().firstValue(name).orElse(null);
        }
    }

    /**
     * Sends the request, retrying BUSY, per-minute limits, idempotency conflicts and network
     * errors. The same body and Idempotency-Key go out on every attempt.
     */
    Response send(String method, String path, String jsonBody, boolean auth, String idempotencyKey) {
        HttpRequest.Builder rb = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Accept", ACCEPT)
                .header("User-Agent", userAgent);
        if (timeout != null) {
            rb.timeout(timeout);
        }
        if (jsonBody != null) {
            rb.header("Content-Type", "application/json");
            rb.method(method, HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));
        } else {
            rb.method(method, HttpRequest.BodyPublishers.noBody());
        }
        if (auth && apiKey != null) {
            rb.header("Authorization", "Bearer " + apiKey);
        }
        if (idempotencyKey != null) {
            rb.header("Idempotency-Key", idempotencyKey);
        }
        HttpRequest request = rb.build();

        for (int attempt = 0; ; attempt++) {
            Response response;
            try {
                response = new Response(http.send(request, HttpResponse.BodyHandlers.ofByteArray()));
            } catch (HttpTimeoutException e) {
                if (attempt < maxRetries) {
                    sleep(backoff(attempt));
                    continue;
                }
                throw new ReceiptEditException(0, ErrorCodes.TIMEOUT, "no answer within " + timeout,
                        null, null, null, null, e);
            } catch (IOException e) {
                if (attempt < maxRetries) {
                    sleep(backoff(attempt));
                    continue;
                }
                throw new ReceiptEditException(0, ErrorCodes.NETWORK_ERROR, "network error: " + e,
                        null, null, null, null, e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ReceiptEditException(0, ErrorCodes.NETWORK_ERROR, "interrupted", null, null, null, null, e);
            }
            if (response.status >= 200 && response.status < 300) {
                return response;
            }
            ReceiptEditException error = ReceiptEditException.fromResponse(
                    response.status, response.header("Retry-After"), response.body);
            Duration wait = error.getRetryAfter().orElse(Duration.ofSeconds(1));
            if (attempt < maxRetries && error.isRetryable() && wait.compareTo(maxRetryDelay) <= 0) {
                sleep(wait);
                continue;
            }
            throw error;
        }
    }

    private Duration backoff(int attempt) {
        Duration wait = Duration.ofSeconds(1L << Math.min(attempt, 6));
        return wait.compareTo(maxRetryDelay) > 0 ? maxRetryDelay : wait;
    }

    private static void sleep(Duration d) {
        if (d.isZero() || d.isNegative()) {
            return;
        }
        try {
            Thread.sleep(d.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ReceiptEditException(0, ErrorCodes.NETWORK_ERROR, "interrupted", null, null, null, null, e);
        }
    }

    /** Settings for a {@link ReceiptEditClient}. Start with {@link ReceiptEditClient#builder()}. */
    public static final class Builder {
        private String apiKey;
        private String baseUrl = DEFAULT_BASE_URL;
        private int maxRetries = 2;
        private Duration maxRetryDelay = Duration.ofSeconds(60);
        private Duration timeout = Duration.ofSeconds(60);
        private String userAgent = "receiptedit-java/" + VERSION;
        private HttpClient httpClient;

        private Builder() {
            Map<String, String> env = System.getenv();
            apiKey(env.get("RECEIPTEDIT_API_KEY"));
        }

        /**
         * Sets the API key. Get a free key at https://receiptedit.com/account/developer. Without
         * it the builder uses {@code RECEIPTEDIT_API_KEY} from the environment, if set. Calls that
         * need no key work without one.
         *
         * @param apiKey the key, or null or empty for none
         * @return this builder
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey == null || apiKey.trim().isEmpty() ? null : apiKey.trim();
            return this;
        }

        /**
         * Sets the API host. The default is https://receiptedit.com.
         *
         * @param baseUrl the base URL
         * @return this builder
         */
        public Builder baseUrl(String baseUrl) {
            String url = Objects.requireNonNull(baseUrl, "baseUrl").trim();
            while (url.endsWith("/")) {
                url = url.substring(0, url.length() - 1);
            }
            if (!url.isEmpty()) {
                this.baseUrl = url;
            }
            return this;
        }

        /**
         * Sets how many times a call is retried on BUSY, per-minute limits, idempotency conflicts
         * and network errors. The default is 2.
         *
         * @param maxRetries the number of retries
         * @return this builder
         */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = Math.max(0, maxRetries);
            return this;
        }

        /**
         * Sets the longest wait before a retry. When the API asks for a longer wait
         * (Retry-After), the error is thrown instead. The default is 60 seconds.
         *
         * @param maxRetryDelay the longest wait
         * @return this builder
         */
        public Builder maxRetryDelay(Duration maxRetryDelay) {
            this.maxRetryDelay = Objects.requireNonNull(maxRetryDelay, "maxRetryDelay");
            return this;
        }

        /**
         * Sets the time limit for each attempt. The default is 60 seconds; null turns it off.
         *
         * @param timeout the time limit
         * @return this builder
         */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Puts your app name in front of the User-Agent, for example
         * {@code my-shop/2.1 receiptedit-java/1.0.0}.
         *
         * @param product your app name and version
         * @return this builder
         */
        public Builder userAgent(String product) {
            if (product != null && !product.trim().isEmpty()) {
                this.userAgent = product.trim() + " " + this.userAgent;
            }
            return this;
        }

        /**
         * Sets the {@link HttpClient} to use, for example one with a proxy.
         *
         * @param httpClient the HTTP client
         * @return this builder
         */
        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        /**
         * Makes the client.
         *
         * @return the client
         */
        public ReceiptEditClient build() {
            return new ReceiptEditClient(this);
        }
    }
}
