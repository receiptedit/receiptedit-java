/**
 * Receipt maker and invoice generator API client for ReceiptEdit (https://receiptedit.com/receipt-maker).
 *
 * <p>ReceiptEdit is a free receipt maker and invoice generator. This package is its official
 * Java client for the public API at https://receiptedit.com/developers:
 *
 * <ul>
 *   <li>Make receipts and invoices (also quotes, estimates, credit notes and more) as PDF or PNG
 *       files, or as 24-hour download links. Needs a free key from
 *       https://receiptedit.com/account/developer.</li>
 *   <li>Work out receipt and invoice totals for free.</li>
 *   <li>Look up 2026 US sales tax by ZIP code or state, and VAT, GST and sales tax rates by
 *       country. No key needed.</li>
 * </ul>
 *
 * <pre>{@code
 * ReceiptEditClient client = ReceiptEditClient.create();
 * ZipSalesTax tax = client.salesTax().zip("98101");
 *
 * ReceiptEditClient paid = ReceiptEditClient.builder().apiKey("re_live_your_key").build();
 * Document doc = paid.receipts().create(new ReceiptRequest()
 *     .seller(Party.named("Corner Cafe"))
 *     .items(Item.of("Latte", 2, 4.50))
 *     .taxRate(10.25));
 * }</pre>
 *
 * <p>The client retries {@code 503 BUSY}, {@code 429 RATE_LIMITED} and
 * {@code 409 IDEMPOTENCY_IN_PROGRESS} up to 2 times, waiting as long as {@code Retry-After} says,
 * and sends one {@code Idempotency-Key} on every attempt of a document call.
 */
package com.receiptedit;
