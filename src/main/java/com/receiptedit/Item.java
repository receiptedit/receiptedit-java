package com.receiptedit;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One line of a receipt or invoice.
 *
 * <pre>{@code
 * Item latte = Item.of("Latte", 2, 4.50);
 * Item hours = Item.of("Design work", 10, 85).unit("hours").taxRate(0);
 * }</pre>
 */
public final class Item implements DocumentBody {
    private final Map<String, Object> fields = new LinkedHashMap<>();

    private Item() {
    }

    /**
     * A line with a description, quantity and unit price.
     *
     * @param description what was sold
     * @param quantity the quantity
     * @param unitPrice the price of one unit; 0 makes a free line
     * @return the line
     */
    public static Item of(String description, double quantity, double unitPrice) {
        Item item = new Item();
        item.fields.put("description", description);
        item.fields.put("quantity", quantity);
        item.fields.put("unit_price", unitPrice);
        return item;
    }

    /**
     * Unit name, for example {@code hours}.
     *
     * @param unit the unit name
     * @return this line
     */
    public Item unit(String unit) {
        return set("unit", unit);
    }

    /**
     * This line's tax rate in percent, when lines have different rates.
     *
     * @param taxRate the rate in percent
     * @return this line
     */
    public Item taxRate(double taxRate) {
        return set("tax_rate", taxRate);
    }

    /**
     * {@code false} leaves this line untaxed.
     *
     * @param taxable whether the line is taxed
     * @return this line
     */
    public Item taxable(boolean taxable) {
        return set("taxable", taxable);
    }

    /**
     * Money off this line.
     *
     * @param discount the discount amount
     * @return this line
     */
    public Item discount(double discount) {
        return set("discount", discount);
    }

    /**
     * Sets any other item field from the API reference. A null value removes the field.
     *
     * @param field the API field name
     * @param value the value
     * @return this line
     */
    public Item set(String field, Object value) {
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
