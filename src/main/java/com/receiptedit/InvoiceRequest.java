package com.receiptedit;

/**
 * The body for invoices, quotes, estimates and the other invoice document types:
 * {@link Documents#create}, {@link Documents#createLink} and {@link Documents#totals}.
 *
 * <pre>{@code
 * InvoiceRequest invoice = new InvoiceRequest()
 *     .number("INV-1001")
 *     .dueDate("2027-01-24")
 *     .seller(Party.named("Northwind Studio"))
 *     .buyer(Party.named("Contoso Ltd"))
 *     .items(Item.of("Website design", 1, 1200))
 *     .taxRate(8.25);
 * }</pre>
 */
public final class InvoiceRequest extends DocumentRequest<InvoiceRequest> {
    /** Makes an empty invoice body. */
    public InvoiceRequest() {
    }

    @Override
    protected InvoiceRequest self() {
        return this;
    }

    /**
     * Due date as {@code YYYY-MM-DD}.
     *
     * @param dueDate the due date
     * @return this request
     */
    public InvoiceRequest dueDate(String dueDate) {
        return set("due_date", dueDate);
    }

    /**
     * Ship-to address.
     *
     * @param shipTo the address
     * @return this request
     */
    public InvoiceRequest shipTo(Party shipTo) {
        return set("ship_to", shipTo);
    }

    /**
     * Shipping charge.
     *
     * @param shipping the amount
     * @return this request
     */
    public InvoiceRequest shipping(double shipping) {
        return set("shipping", shipping);
    }

    /**
     * Payment terms.
     *
     * @param terms the terms
     * @return this request
     */
    public InvoiceRequest terms(String terms) {
        return set("terms", terms);
    }

    /**
     * Bank or payment details.
     *
     * @param paymentDetails the details
     * @return this request
     */
    public InvoiceRequest paymentDetails(String paymentDetails) {
        return set("payment_details", paymentDetails);
    }
}
