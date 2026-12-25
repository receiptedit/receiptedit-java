package com.receiptedit;

import java.util.List;
import java.util.Map;

/**
 * The answer of {@link Documents#totals}: the money totals and each worked-out line.
 */
public final class Totals {
    private final Fields f;
    private final String documentType;
    private final String currency;
    private final Summary totals;
    private final List<Line> lines;

    Totals(Object json) {
        this.f = new Fields(json);
        this.documentType = f.string("document_type");
        this.currency = f.string("currency");
        this.totals = new Summary(f.raw().get("totals"));
        this.lines = f.list("lines", Line::new);
    }

    /**
     * The document type.
     *
     * @return the value of document_type
     */
    public String getDocumentType() {
        return documentType;
    }

    /**
     * The currency code.
     *
     * @return the value of currency
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * The money totals.
     *
     * @return the value of totals
     */
    public Summary getTotals() {
        return totals;
    }

    /**
     * Each worked-out line.
     *
     * @return the value of lines
     */
    public List<Line> getLines() {
        return lines;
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
        return "Totals" + f.raw();
    }

    /**
     * One tax in a totals answer.
     */
    public static final class TaxAmount {
        private final Fields f;
        private final String label;
        private final double rate;
        private final double amount;
        private final double taxableAmount;

        TaxAmount(Object json) {
            this.f = new Fields(json);
            this.label = f.string("label");
            this.rate = f.number("rate");
            this.amount = f.number("amount");
            this.taxableAmount = f.number("taxable_amount");
        }

        /**
         * The label, for example {@code Tax}.
         *
         * @return the value of label
         */
        public String getLabel() {
            return label;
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
         * Tax amount.
         *
         * @return the value of amount
         */
        public double getAmount() {
            return amount;
        }

        /**
         * The amount the tax was worked out on.
         *
         * @return the value of taxable_amount
         */
        public double getTaxableAmount() {
            return taxableAmount;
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
            return "TaxAmount" + f.raw();
        }
    }

    /**
     * The money totals of a document.
     */
    public static final class Summary {
        private final Fields f;
        private final String currency;
        private final double subtotal;
        private final double discount;
        private final double tax;
        private final List<TaxAmount> taxes;
        private final double shipping;
        private final double tip;
        private final double total;
        private final double amountPaid;
        private final double balanceDue;

        Summary(Object json) {
            this.f = new Fields(json);
            this.currency = f.string("currency");
            this.subtotal = f.number("subtotal");
            this.discount = f.number("discount");
            this.tax = f.number("tax");
            this.taxes = f.list("taxes", TaxAmount::new);
            this.shipping = f.number("shipping");
            this.tip = f.number("tip");
            this.total = f.number("total");
            this.amountPaid = f.number("amount_paid");
            this.balanceDue = f.number("balance_due");
        }

        /**
         * The currency code.
         *
         * @return the value of currency
         */
        public String getCurrency() {
            return currency;
        }

        /**
         * Sum of the lines before tax.
         *
         * @return the value of subtotal
         */
        public double getSubtotal() {
            return subtotal;
        }

        /**
         * Total discount.
         *
         * @return the value of discount
         */
        public double getDiscount() {
            return discount;
        }

        /**
         * Total tax.
         *
         * @return the value of tax
         */
        public double getTax() {
            return tax;
        }

        /**
         * Each tax.
         *
         * @return the value of taxes
         */
        public List<TaxAmount> getTaxes() {
            return taxes;
        }

        /**
         * Shipping.
         *
         * @return the value of shipping
         */
        public double getShipping() {
            return shipping;
        }

        /**
         * Tip.
         *
         * @return the value of tip
         */
        public double getTip() {
            return tip;
        }

        /**
         * Grand total.
         *
         * @return the value of total
         */
        public double getTotal() {
            return total;
        }

        /**
         * Amount paid.
         *
         * @return the value of amount_paid
         */
        public double getAmountPaid() {
            return amountPaid;
        }

        /**
         * Amount still due.
         *
         * @return the value of balance_due
         */
        public double getBalanceDue() {
            return balanceDue;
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
            return "Summary" + f.raw();
        }
    }

    /**
     * One worked-out line in a totals answer.
     */
    public static final class Line {
        private final Fields f;
        private final String description;
        private final double quantity;
        private final double unitPrice;
        private final double amount;

        Line(Object json) {
            this.f = new Fields(json);
            this.description = f.string("description");
            this.quantity = f.number("quantity");
            this.unitPrice = f.number("unit_price");
            this.amount = f.number("amount");
        }

        /**
         * The description.
         *
         * @return the value of description
         */
        public String getDescription() {
            return description;
        }

        /**
         * The quantity.
         *
         * @return the value of quantity
         */
        public double getQuantity() {
            return quantity;
        }

        /**
         * The unit price.
         *
         * @return the value of unit_price
         */
        public double getUnitPrice() {
            return unitPrice;
        }

        /**
         * Line amount.
         *
         * @return the value of amount
         */
        public double getAmount() {
            return amount;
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
            return "Line" + f.raw();
        }
    }
}
