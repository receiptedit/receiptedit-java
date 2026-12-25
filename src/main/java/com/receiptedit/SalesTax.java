package com.receiptedit;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * US sales tax by ZIP code or state, 2026 rates. No key needed. The data is free for any use with
 * a visible link to ReceiptEdit (https://receiptedit.com).
 */
public final class SalesTax {
    private static final Pattern ZIP = Pattern.compile("^\\d{5}(-?\\d{4})?$");
    private static final Pattern SEPARATORS = Pattern.compile("[\\s_]+");

    private final ReceiptEditClient client;

    SalesTax(ReceiptEditClient client) {
        this.client = client;
    }

    /**
     * The combined state and local rate for a US ZIP code, {@code "98101"} or
     * {@code "98101-2034"}. A badly formed ZIP is refused before any request
     * ({@code INVALID_INPUT}); an unknown ZIP throws {@code ZIP_NOT_FOUND}.
     *
     * <pre>{@code
     * ZipSalesTax tax = ReceiptEditClient.create().salesTax().zip("98101");
     * System.out.println(tax.getRatePct()); // 10.55
     * }</pre>
     *
     * @param zip the ZIP code
     * @return the rates for the ZIP
     * @throws ReceiptEditException on an API or network error
     */
    public ZipSalesTax zip(String zip) {
        String z = zip == null ? "" : zip.trim();
        if (!ZIP.matcher(z).matches()) {
            throw ReceiptEditException.input("zip",
                    "zip must be a 5-digit US ZIP code, for example \"98101\" or \"98101-2034\".");
        }
        return new ZipSalesTax(client.getJson("/api/v1/sales-tax/zip/" + Paths.escape(z)));
    }

    /**
     * One state by slug ({@code "new-york"}), name ({@code "New York"}) or two-letter code
     * ({@code "NY"}). An unknown state throws {@code STATE_NOT_FOUND}.
     *
     * @param state the state
     * @return the state's sales tax guide
     * @throws ReceiptEditException on an API or network error
     */
    public SalesTaxState state(String state) {
        String slug = state == null ? "" : SEPARATORS.matcher(state.trim().toLowerCase(Locale.ROOT)).replaceAll("-");
        if (slug.isEmpty()) {
            throw ReceiptEditException.input("state",
                    "state must be a state name, slug or two-letter code, for example \"california\", \"New York\" or \"TX\".");
        }
        return new SalesTaxState(client.getJson("/api/v1/sales-tax/" + Paths.escape(slug)));
    }

    /**
     * All 50 states with base and average combined rates.
     *
     * @return the states
     * @throws ReceiptEditException on an API or network error
     */
    public SalesTaxIndex list() {
        return new SalesTaxIndex(client.getJson("/api/v1/sales-tax"));
    }
}
