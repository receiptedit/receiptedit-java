package com.receiptedit;

import java.util.Locale;

/** VAT, GST and sales tax rates by country, and by province or state where rates differ. No key needed. */
public final class TaxRates {
    private final ReceiptEditClient client;

    TaxRates(ReceiptEditClient client) {
        this.client = client;
    }

    /**
     * Every country with its standard rate.
     *
     * @return the countries
     * @throws ReceiptEditException on an API or network error
     */
    public TaxRateIndex list() {
        return new TaxRateIndex(client.getJson("/api/v1/tax-rates"));
    }

    /**
     * The rates of one country by two-letter code, for example {@code "DE"} ({@code "UK"} works
     * for {@code GB}). An unknown code throws {@code NOT_FOUND}.
     *
     * @param country the two-letter country code
     * @return the country's rates
     * @throws ReceiptEditException on an API or network error
     */
    public CountryTaxRates country(String country) {
        return new CountryTaxRates(client.getJson("/api/v1/tax-rates/" + code(country)));
    }

    /**
     * The combined rate of one province or state by code or name, for example
     * {@code region("CA", "QC")} for Quebec.
     *
     * @param country the two-letter country code
     * @param region the province or state code or name
     * @return the region's rate
     * @throws ReceiptEditException on an API or network error
     */
    public RegionTaxRate region(String country, String region) {
        String code = code(country);
        String r = region == null ? "" : region.trim();
        if (r.isEmpty() || r.length() > 60) {
            throw ReceiptEditException.input("region", "region must be a province or state code or name, for example \"QC\".");
        }
        return new RegionTaxRate(client.getJson("/api/v1/tax-rates/" + code + "/" + Paths.escape(r)));
    }

    private static String code(String country) {
        String c = country == null ? "" : country.trim();
        if (!c.matches("[A-Za-z]{2}")) {
            throw ReceiptEditException.input("country", "country must be a two-letter code, for example \"DE\", \"GB\" or \"CA\".");
        }
        return c.toUpperCase(Locale.ROOT);
    }
}
