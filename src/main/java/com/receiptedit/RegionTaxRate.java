package com.receiptedit;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The combined VAT, GST or sales tax rate of one province or state.
 */
public final class RegionTaxRate {
    private final Fields f;
    private final String code;
    private final String name;
    private final double combinedRate;
    private final List<Part> parts;
    private final Double avgCombinedRate;

    RegionTaxRate(Object json) {
        this.f = new Fields(json);
        this.code = f.string("code");
        this.name = f.string("name");
        this.combinedRate = f.number("combined_rate");
        this.parts = f.list("parts", Part::new);
        this.avgCombinedRate = f.optNumber("avg_combined_rate");
    }

    /**
     * Region code, for example {@code QC}.
     *
     * @return the value of code
     */
    public String getCode() {
        return code;
    }

    /**
     * Region name.
     *
     * @return the value of name
     */
    public String getName() {
        return name;
    }

    /**
     * Combined rate in percent.
     *
     * @return the value of combined_rate
     */
    public double getCombinedRate() {
        return combinedRate;
    }

    /**
     * The parts of the combined rate.
     *
     * @return the value of parts
     */
    public List<Part> getParts() {
        return parts;
    }

    /**
     * US only: population-weighted average with local taxes.
     *
     * @return the value of avg_combined_rate
     */
    public Optional<Double> getAvgCombinedRate() {
        return Optional.ofNullable(avgCombinedRate);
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
        return "RegionTaxRate" + f.raw();
    }

    /**
     * One part of a combined rate, for example GST 5 and QST 9.975.
     */
    public static final class Part {
        private final Fields f;
        private final String name;
        private final double rate;

        Part(Object json) {
            this.f = new Fields(json);
            this.name = f.string("name");
            this.rate = f.number("rate");
        }

        /**
         * Tax name.
         *
         * @return the value of name
         */
        public String getName() {
            return name;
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
         * The full JSON answer, including fields this class does not name.
         *
         * @return the answer as a read-only map
         */
        public Map<String, Object> raw() {
            return f.raw();
        }

        @Override
        public String toString() {
            return "Part" + f.raw();
        }
    }
}
