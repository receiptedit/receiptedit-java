package com.receiptedit;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The combined state and local sales tax for a US ZIP code.
 */
public final class ZipSalesTax {
    private final Fields f;
    private final String zip;
    private final String state;
    private final String stateCode;
    private final double ratePct;
    private final Double zip5RatePct;
    private final List<Rate> rates;
    private final boolean mixed;
    private final String accuracy;
    private final String ratesAsOf;
    private final String attribution;

    ZipSalesTax(Object json) {
        this.f = new Fields(json);
        this.zip = f.string("zip");
        this.state = f.string("state");
        this.stateCode = f.string("state_code");
        this.ratePct = f.number("rate_pct");
        this.zip5RatePct = f.optNumber("zip5_rate_pct");
        this.rates = f.list("rates", Rate::new);
        this.mixed = f.bool("mixed");
        this.accuracy = f.string("accuracy");
        this.ratesAsOf = f.string("rates_as_of");
        this.attribution = f.string("attribution");
    }

    /**
     * The ZIP code.
     *
     * @return the value of zip
     */
    public String getZip() {
        return zip;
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
     * Two-letter state code.
     *
     * @return the value of state_code
     */
    public String getStateCode() {
        return stateCode;
    }

    /**
     * The rate for most of the ZIP (largest share), in percent.
     *
     * @return the value of rate_pct
     */
    public double getRatePct() {
        return ratePct;
    }

    /**
     * The state's official rate for the 5-digit ZIP, when published.
     *
     * @return the value of zip5_rate_pct
     */
    public Optional<Double> getZip5RatePct() {
        return Optional.ofNullable(zip5RatePct);
    }

    /**
     * Each rate area.
     *
     * @return the value of rates
     */
    public List<Rate> getRates() {
        return rates;
    }

    /**
     * True when parts of the ZIP have different rates.
     *
     * @return the value of mixed
     */
    public boolean isMixed() {
        return mixed;
    }

    /**
     * {@code address}, {@code zip_plus_4}, {@code zip}, {@code estimate}, {@code estimate_partial}, {@code statewide} or {@code state_only}.
     *
     * @return the value of accuracy
     */
    public String getAccuracy() {
        return accuracy;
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
        return "ZipSalesTax" + f.raw();
    }

    /**
     * One rate area inside a ZIP code. Empty optionals mean the part does not apply.
     */
    public static final class Rate {
        private final Fields f;
        private final double combinedRatePct;
        private final double stateRatePct;
        private final Double countyRatePct;
        private final Double cityRatePct;
        private final Double specialRatePct;
        private final String jurisdiction;
        private final Double share;

        Rate(Object json) {
            this.f = new Fields(json);
            this.combinedRatePct = f.number("combined_rate_pct");
            this.stateRatePct = f.number("state_rate_pct");
            this.countyRatePct = f.optNumber("county_rate_pct");
            this.cityRatePct = f.optNumber("city_rate_pct");
            this.specialRatePct = f.optNumber("special_rate_pct");
            this.jurisdiction = f.string("jurisdiction");
            this.share = f.optNumber("share");
        }

        /**
         * Combined rate in percent.
         *
         * @return the value of combined_rate_pct
         */
        public double getCombinedRatePct() {
            return combinedRatePct;
        }

        /**
         * State part in percent.
         *
         * @return the value of state_rate_pct
         */
        public double getStateRatePct() {
            return stateRatePct;
        }

        /**
         * County part in percent.
         *
         * @return the value of county_rate_pct
         */
        public Optional<Double> getCountyRatePct() {
            return Optional.ofNullable(countyRatePct);
        }

        /**
         * City part in percent.
         *
         * @return the value of city_rate_pct
         */
        public Optional<Double> getCityRatePct() {
            return Optional.ofNullable(cityRatePct);
        }

        /**
         * Special district part in percent.
         *
         * @return the value of special_rate_pct
         */
        public Optional<Double> getSpecialRatePct() {
            return Optional.ofNullable(specialRatePct);
        }

        /**
         * The tax area.
         *
         * @return the value of jurisdiction
         */
        public String getJurisdiction() {
            return jurisdiction;
        }

        /**
         * Part of the ZIP (0 to 1) at this rate.
         *
         * @return the value of share
         */
        public Optional<Double> getShare() {
            return Optional.ofNullable(share);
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
            return "Rate" + f.raw();
        }
    }
}
