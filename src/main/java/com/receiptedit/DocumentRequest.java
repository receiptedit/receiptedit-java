package com.receiptedit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The fields receipts and invoices share. Use {@link ReceiptRequest} or {@link InvoiceRequest}.
 *
 * @param <T> the request type, so setters can be chained
 */
public abstract class DocumentRequest<T extends DocumentRequest<T>> implements DocumentBody {
    private final Map<String, Object> fields = new LinkedHashMap<>();
    private final List<Item> items = new ArrayList<>();

    /** Makes an empty request. */
    protected DocumentRequest() {
    }

    /**
     * This request, typed for chaining.
     *
     * @return this request
     */
    protected abstract T self();

    /**
     * The business that issues the document. Required.
     *
     * @param seller the seller
     * @return this request
     */
    public T seller(Party seller) {
        return set("seller", seller);
    }

    /**
     * The customer.
     *
     * @param buyer the buyer
     * @return this request
     */
    public T buyer(Party buyer) {
        return set("buyer", buyer);
    }

    /**
     * Adds lines.
     *
     * @param lines the lines to add
     * @return this request
     */
    public T items(Item... lines) {
        for (Item line : lines) {
            items.add(line);
        }
        return self();
    }

    /**
     * The document number.
     *
     * @param number the number
     * @return this request
     */
    public T number(String number) {
        return set("number", number);
    }

    /**
     * The date as {@code YYYY-MM-DD}.
     *
     * @param date the date
     * @return this request
     */
    public T date(String date) {
        return set("date", date);
    }

    /**
     * ISO 4217 currency code, for example {@code USD}.
     *
     * @param currency the currency code
     * @return this request
     */
    public T currency(String currency) {
        return set("currency", currency);
    }

    /**
     * The layout; see {@link ReceiptEditClient#layouts()}.
     *
     * @param layout the layout ID
     * @return this request
     */
    public T layout(String layout) {
        return set("layout", layout);
    }

    /**
     * {@code pdf} (default) or {@code png}.
     *
     * @param format the file format
     * @return this request
     */
    public T format(String format) {
        return set("format", format);
    }

    /**
     * The document type, for example {@code receipt} or {@code quote}.
     *
     * @param documentType the document type
     * @return this request
     */
    public T documentType(String documentType) {
        return set("document_type", documentType);
    }

    /**
     * Document language: en, es, fr, de, pt, it, nl, hi, ar, zh or ja.
     *
     * @param language the language code
     * @return this request
     */
    public T language(String language) {
        return set("language", language);
    }

    /**
     * Tax rate in percent.
     *
     * @param taxRate the rate
     * @return this request
     */
    public T taxRate(double taxRate) {
        return set("tax_rate", taxRate);
    }

    /**
     * Tax label, for example {@code Sales tax} or {@code VAT}.
     *
     * @param taxLabel the label
     * @return this request
     */
    public T taxLabel(String taxLabel) {
        return set("tax_label", taxLabel);
    }

    /**
     * True when unit prices already include tax.
     *
     * @param included whether prices include tax
     * @return this request
     */
    public T pricesIncludeTax(boolean included) {
        return set("prices_include_tax", included);
    }

    /**
     * Money off the whole document.
     *
     * @param discount the discount amount
     * @return this request
     */
    public T discount(double discount) {
        return set("discount", discount);
    }

    /**
     * Amount paid.
     *
     * @param amountPaid the amount
     * @return this request
     */
    public T amountPaid(double amountPaid) {
        return set("amount_paid", amountPaid);
    }

    /**
     * Notes printed at the bottom.
     *
     * @param notes the notes
     * @return this request
     */
    public T notes(String notes) {
        return set("notes", notes);
    }

    /**
     * Sets any other field from the API reference, for example {@code einvoice}. A null value
     * removes the field.
     *
     * @param field the API field name
     * @param value a string, number, boolean, map, list or {@link DocumentBody}
     * @return this request
     */
    public T set(String field, Object value) {
        if (value == null) {
            fields.remove(field);
        } else {
            fields.put(field, value);
        }
        return self();
    }

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> out = new LinkedHashMap<>(fields);
        if (!items.isEmpty() || !out.containsKey("items")) {
            List<Object> lines = new ArrayList<>();
            for (Item item : items) {
                lines.add(item.toMap());
            }
            out.put("items", lines);
        }
        return out;
    }
}
