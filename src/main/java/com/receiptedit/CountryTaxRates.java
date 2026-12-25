package com.receiptedit;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The VAT, GST or sales tax rates of one country.
 */
public final class CountryTaxRates {
    private final Fields f;
    private final String code;
    private final String name;
    private final String taxName;
    private final String currency;
    private final Double standardRate;
    private final List<RateItem> reducedRates;
    private final List<RateItem> higherRates;
    private final List<RegionTaxRate> subdivisions;
    private final String registrationNumberLabel;
    private final String checkedOn;
    private final String attribution;

    CountryTaxRates(Object json) {
        this.f = new Fields(json);
        this.code = f.string("code");
        this.name = f.string("name");
        this.taxName = f.string("tax_name");
        this.currency = f.optString("currency");
        this.standardRate = f.optNumber("standard_rate");
        this.reducedRates = f.list("reduced_rates", RateItem::new);
        this.higherRates = f.list("higher_rates", RateItem::new);
        this.subdivisions = f.list("subdivisions", RegionTaxRate::new);
        this.registrationNumberLabel = f.optString("registration_number_label");
        this.checkedOn = f.string("checked_on");
        this.attribution = f.string("attribution");
    }

    /**
     * Two-letter country code.
     *
     * @return the value of code
     */
    public String getCode() {
        return code;
    }

    /**
     * Country name.
     *
     * @return the value of name
     */
    public String getName() {
        return name;
    }

    /**
     * {@code VAT}, {@code GST}, {@code GST/HST} and so on.
     *
     * @return the value of tax_name
     */
    public String getTaxName() {
        return taxName;
    }

    /**
     * Currency code.
     *
     * @return the value of currency
     */
    public Optional<String> getCurrency() {
        return Optional.ofNullable(currency);
    }

    /**
     * Standard rate in percent; empty with no national rate (US).
     *
     * @return the value of standard_rate
     */
    public Optional<Double> getStandardRate() {
        return Optional.ofNullable(standardRate);
    }

    /**
     * Reduced rates.
     *
     * @return the value of reduced_rates
     */
    public List<RateItem> getReducedRates() {
        return reducedRates;
    }

    /**
     * Higher rates.
     *
     * @return the value of higher_rates
     */
    public List<RateItem> getHigherRates() {
        return higherRates;
    }

    /**
     * Provinces or states with their rates.
     *
     * @return the value of subdivisions
     */
    public List<RegionTaxRate> getSubdivisions() {
        return subdivisions;
    }

    /**
     * Name of the tax number.
     *
     * @return the value of registration_number_label
     */
    public Optional<String> getRegistrationNumberLabel() {
        return Optional.ofNullable(registrationNumberLabel);
    }

    /**
     * Date the rates were checked.
     *
     * @return the value of checked_on
     */
    public String getCheckedOn() {
        return checkedOn;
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
        return "CountryTaxRates" + f.raw();
    }

    /**
     * A reduced or higher rate and what it applies to.
     */
    public static final class RateItem {
        private final Fields f;
        private final double rate;
        private final String appliesTo;

        RateItem(Object json) {
            this.f = new Fields(json);
            this.rate = f.number("rate");
            this.appliesTo = f.optString("applies_to");
        }

        /**
         * Rate in percent.
         *
         * @return the value of rate
         */
        public double getRate() {
            return rate;
        }

        /**
         * What the rate applies to.
         *
         * @return the value of applies_to
         */
        public Optional<String> getAppliesTo() {
            return Optional.ofNullable(appliesTo);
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
            return "RateItem" + f.raw();
        }
    }
}
