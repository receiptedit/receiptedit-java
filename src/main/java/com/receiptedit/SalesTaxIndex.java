package com.receiptedit;

import java.util.List;
import java.util.Map;

/**
 * All 50 US states with base and average combined sales tax rates.
 */
public final class SalesTaxIndex {
    private final Fields f;
    private final String ratesAsOf;
    private final String attribution;
    private final List<State> states;

    SalesTaxIndex(Object json) {
        this.f = new Fields(json);
        this.ratesAsOf = f.string("rates_as_of");
        this.attribution = f.string("attribution");
        this.states = f.list("states", State::new);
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
     * The states.
     *
     * @return the value of states
     */
    public List<State> getStates() {
        return states;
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
        return "SalesTaxIndex" + f.raw();
    }

    /**
     * One state in the list.
     */
    public static final class State {
        private final Fields f;
        private final String name;
        private final String code;
        private final String slug;
        private final double stateSalesTaxPct;
        private final double avgCombinedSalesTaxPct;

        State(Object json) {
            this.f = new Fields(json);
            this.name = f.string("name");
            this.code = f.string("code");
            this.slug = f.string("slug");
            this.stateSalesTaxPct = f.number("state_sales_tax_pct");
            this.avgCombinedSalesTaxPct = f.number("avg_combined_sales_tax_pct");
        }

        /**
         * State name.
         *
         * @return the value of name
         */
        public String getName() {
            return name;
        }

        /**
         * Two-letter code.
         *
         * @return the value of code
         */
        public String getCode() {
            return code;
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
         * The full JSON answer, including fields this class does not name.
         *
         * @return the answer as a read-only map
         */
        public Map<String, Object> raw() {
            return f.raw();
        }

        @Override
        public String toString() {
            return "State" + f.raw();
        }
    }
}
