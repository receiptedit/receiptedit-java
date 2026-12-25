package com.receiptedit;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Every country with its standard VAT, GST or sales tax rate.
 */
public final class TaxRateIndex {
    private final Fields f;
    private final String readOn;
    private final String attribution;
    private final List<Country> countries;

    TaxRateIndex(Object json) {
        this.f = new Fields(json);
        this.readOn = f.string("read_on");
        this.attribution = f.string("attribution");
        this.countries = f.list("countries", Country::new);
    }

    /**
     * Date the rates were read.
     *
     * @return the value of read_on
     */
    public String getReadOn() {
        return readOn;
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
     * The countries.
     *
     * @return the value of countries
     */
    public List<Country> getCountries() {
        return countries;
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
        return "TaxRateIndex" + f.raw();
    }

    /**
     * One country in the list.
     */
    public static final class Country {
        private final Fields f;
        private final String code;
        private final String name;
        private final String taxName;
        private final Double standardRate;
        private final boolean hasSubdivisions;

        Country(Object json) {
            this.f = new Fields(json);
            this.code = f.string("code");
            this.name = f.string("name");
            this.taxName = f.string("tax_name");
            this.standardRate = f.optNumber("standard_rate");
            this.hasSubdivisions = f.bool("has_subdivisions");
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
         * Standard rate in percent; empty with no national rate.
         *
         * @return the value of standard_rate
         */
        public Optional<Double> getStandardRate() {
            return Optional.ofNullable(standardRate);
        }

        /**
         * True when provinces or states have their own rates.
         *
         * @return the value of has_subdivisions
         */
        public boolean isHasSubdivisions() {
            return hasSubdivisions;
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
            return "Country" + f.raw();
        }
    }
}
