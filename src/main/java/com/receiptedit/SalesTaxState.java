package com.receiptedit;

import java.util.Map;
import java.util.Optional;

/**
 * The sales tax guide for one US state.
 */
public final class SalesTaxState {
    private final Fields f;
    private final String state;
    private final String stateCode;
    private final String slug;
    private final double stateSalesTaxPct;
    private final double avgCombinedSalesTaxPct;
    private final String ratesAsOf;
    private final String groceryTaxStatus;
    private final String officialSource;
    private final String attribution;

    SalesTaxState(Object json) {
        this.f = new Fields(json);
        this.state = f.string("state");
        this.stateCode = f.string("state_code");
        this.slug = f.string("slug");
        this.stateSalesTaxPct = f.number("state_sales_tax_pct");
        this.avgCombinedSalesTaxPct = f.number("avg_combined_sales_tax_pct");
        this.ratesAsOf = f.string("rates_as_of");
        this.groceryTaxStatus = f.optString("grocery_tax_status");
        this.officialSource = f.optString("official_source");
        this.attribution = f.string("attribution");
    }

    /**
     * State name.
     *
     * @return the value of state
     */
    public String getState() {
        return state;
    }

    /**
     * Two-letter code.
     *
     * @return the value of state_code
     */
    public String getStateCode() {
        return stateCode;
    }

    /**
     * Slug, for example {@code new-york}.
     *
     * @return the value of slug
     */
    public String getSlug() {
        return slug;
    }

    /**
     * State base rate in percent.
     *
     * @return the value of state_sales_tax_pct
     */
    public double getStateSalesTaxPct() {
        return stateSalesTaxPct;
    }

    /**
     * Population-weighted average combined rate in percent.
     *
     * @return the value of avg_combined_sales_tax_pct
     */
    public double getAvgCombinedSalesTaxPct() {
        return avgCombinedSalesTaxPct;
    }

    /**
     * Date of the rates.
     *
     * @return the value of rates_as_of
     */
    public String getRatesAsOf() {
        return ratesAsOf;
    }

    /**
     * {@code exempt}, {@code taxable} or {@code reduced}.
     *
     * @return the value of grocery_tax_status
     */
    public Optional<String> getGroceryTaxStatus() {
        return Optional.ofNullable(groceryTaxStatus);
    }

    /**
     * The state's tax office.
     *
     * @return the value of official_source
     */
    public Optional<String> getOfficialSource() {
        return Optional.ofNullable(officialSource);
    }

    /**
     * Required attribution text.
     *
     * @return the value of attribution
     */
    public String getAttribution() {
        return attribution;
    }

    /**
     * The full JSON answer, including fields this class does not name.
     *
     * @return the answer as a read-only map
     */
    public Map<String, Object> raw() {
        return f.raw();
    }

    @Override
    public String toString() {
        return "SalesTaxState" + f.raw();
    }
}
