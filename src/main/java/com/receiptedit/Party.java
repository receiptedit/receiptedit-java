package com.receiptedit;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A seller, buyer or ship-to address. Every field is optional, except that the seller needs a
 * name.
 *
 * <pre>{@code
 * Party seller = Party.named("Corner Cafe").address("88 Pike Street\nSeattle, WA 98101");
 * }</pre>
 */
public final class Party implements DocumentBody {
    private final Map<String, Object> fields = new LinkedHashMap<>();

    /** Makes an empty party. */
    public Party() {
    }

    /**
     * Makes a party with a name.
     *
     * @param name name of the business or person
     * @return the party
     */
    public static Party named(String name) {
        return new Party().name(name);
    }

    /**
     * Name of the business or person. For the seller, brand names from the ReceiptEdit catalog
     * are refused with {@code BRAND_NOT_ALLOWED}.
     *
     * @param name the name
     * @return this party
     */
    public Party name(String name) {
        return set("name", name);
    }

    /**
     * Up to 6 address lines, separated by {@code \n}.
     *
     * @param address the address
     * @return this party
     */
    public Party address(String address) {
        return set("address", address);
    }

    /**
     * Email address.
     *
     * @param email the email address
     * @return this party
     */
    public Party email(String email) {
        return set("email", email);
    }

    /**
     * Phone number.
     *
     * @param phone the phone number
     * @return this party
     */
    public Party phone(String phone) {
        return set("phone", phone);
    }

    /**
     * A VAT, GST, EIN or other tax number to print.
     *
     * @param taxId the tax number
     * @return this party
     */
    public Party taxId(String taxId) {
        return set("tax_id", taxId);
    }

    /**
     * Two-letter ISO 3166 country code, for example {@code US}.
     *
     * @param country the country code
     * @return this party
     */
    public Party country(String country) {
        return set("country", country);
    }

    /**
     * Sets any other party field from the API reference. A null value removes the field.
     *
     * @param field the API field name
     * @param value the value
     * @return this party
     */
    public Party set(String field, Object value) {
        if (value == null) {
            fields.remove(field);
        } else {
            fields.put(field, value);
        }
        return this;
    }

    @Override
    public Map<String, Object> toMap() {
        return new LinkedHashMap<>(fields);
    }
}
