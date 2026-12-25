package com.receiptedit;

import java.util.Map;
import java.util.Optional;

/**
 * One failed or warned rule in an e-invoice check.
 */
public final class EInvoiceIssue {
    private final Fields f;
    private final String rule;
    private final String message;
    private final String location;
    private final String field;

    EInvoiceIssue(Object json) {
        this.f = new Fields(json);
        this.rule = f.optString("rule");
        this.message = f.string("message");
        this.location = f.optString("location");
        this.field = f.optString("field");
    }

    /**
     * Rule ID, for example {@code BR-CO-15}.
     *
     * @return the value of rule
     */
    public Optional<String> getRule() {
        return Optional.ofNullable(rule);
    }

    /**
     * What is wrong.
     *
     * @return the value of message
     */
    public String getMessage() {
        return message;
    }

    /**
     * XPath of the element.
     *
     * @return the value of location
     */
    public Optional<String> getLocation() {
        return Optional.ofNullable(location);
    }

    /**
     * The input field at fault.
     *
     * @return the value of field
     */
    public Optional<String> getField() {
        return Optional.ofNullable(field);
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
        return "EInvoiceIssue" + f.raw();
    }
}
