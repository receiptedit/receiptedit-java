package com.receiptedit;

/**
 * The body for receipts: {@link Documents#create}, {@link Documents#createLink} and
 * {@link Documents#totals}.
 *
 * <pre>{@code
 * ReceiptRequest receipt = new ReceiptRequest()
 *     .seller(Party.named("Corner Cafe").address("88 Pike Street\nSeattle, WA 98101"))
 *     .items(Item.of("Latte", 2, 4.50), Item.of("Bagel", 1, 3.25))
 *     .taxRate(10.25)
 *     .paymentMethod("Card");
 * }</pre>
 */
public final class ReceiptRequest extends DocumentRequest<ReceiptRequest> {
    /** Makes an empty receipt body. */
    public ReceiptRequest() {
    }

    @Override
    protected ReceiptRequest self() {
        return this;
    }

    /**
     * Time, for example {@code 14:05}.
     *
     * @param time the time
     * @return this request
     */
    public ReceiptRequest time(String time) {
        return set("time", time);
    }

    /**
     * Tip.
     *
     * @param tip the tip amount
     * @return this request
     */
    public ReceiptRequest tip(double tip) {
        return set("tip", tip);
    }

    /**
     * Payment method, for example {@code Card} or {@code Cash}.
     *
     * @param paymentMethod the payment method
     * @return this request
     */
    public ReceiptRequest paymentMethod(String paymentMethod) {
        return set("payment_method", paymentMethod);
    }
}
