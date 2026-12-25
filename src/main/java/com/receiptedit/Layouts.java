package com.receiptedit;

import java.util.List;
import java.util.Map;

/**
 * The receipt and invoice layouts, document types and languages.
 */
public final class Layouts {
    private final Fields f;
    private final List<Layout> receipt;
    private final List<Layout> invoice;
    private final List<Language> languages;

    Layouts(Object json) {
        this.f = new Fields(json);
        this.receipt = f.list("receipt", Layout::new);
        this.invoice = f.list("invoice", Layout::new);
        this.languages = f.list("languages", Language::new);
    }

    /**
     * Receipt layouts.
     *
     * @return the value of receipt
     */
    public List<Layout> getReceipt() {
        return receipt;
    }

    /**
     * Invoice layouts.
     *
     * @return the value of invoice
     */
    public List<Layout> getInvoice() {
        return invoice;
    }

    /**
     * Languages.
     *
     * @return the value of languages
     */
    public List<Language> getLanguages() {
        return languages;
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
        return "Layouts" + f.raw();
    }

    /**
     * One receipt or invoice layout.
     */
    public static final class Layout {
        private final Fields f;
        private final String id;
        private final String name;
        private final String description;

        Layout(Object json) {
            this.f = new Fields(json);
            this.id = f.string("id");
            this.name = f.string("name");
            this.description = f.string("description");
        }

        /**
         * The ID to send as {@code layout}, for example {@code thermal}.
         *
         * @return the value of id
         */
        public String getId() {
            return id;
        }

        /**
         * Display name.
         *
         * @return the value of name
         */
        public String getName() {
            return name;
        }

        /**
         * Short description.
         *
         * @return the value of description
         */
        public String getDescription() {
            return description;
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
            return "Layout" + f.raw();
        }
    }

    /**
     * A document language the API can print.
     */
    public static final class Language {
        private final Fields f;
        private final String code;
        private final String name;

        Language(Object json) {
            this.f = new Fields(json);
            this.code = f.string("code");
            this.name = f.string("name");
        }

        /**
         * Language code, for example {@code en}.
         *
         * @return the value of code
         */
        public String getCode() {
            return code;
        }

        /**
         * Language name.
         *
         * @return the value of name
         */
        public String getName() {
            return name;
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
            return "Language" + f.raw();
        }
    }
}
