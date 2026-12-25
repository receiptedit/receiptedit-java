package com.receiptedit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.receiptedit.MockServer.Canned;
import com.receiptedit.MockServer.Recorded;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ReceiptEditClientTest {
    static final String ZIP_98101 = "{\"zip\":\"98101\",\"state\":\"Washington\",\"state_code\":\"WA\",\"rate_pct\":10.55,"
            + "\"zip5_rate_pct\":10.55,\"rates\":[{\"combined_rate_pct\":10.55,\"state_rate_pct\":6.5,\"county_rate_pct\":null,"
            + "\"city_rate_pct\":4.05,\"special_rate_pct\":null,\"jurisdiction\":\"SEATTLE\",\"share\":1}],\"mixed\":false,"
            + "\"accuracy\":\"zip_plus_4\",\"rates_as_of\":\"2026-12-19\",\"attribution\":\"Data by ReceiptEdit (https://receiptedit.com).\"}";

    static final String TOTALS = "{\"document_type\":\"receipt\",\"currency\":\"USD\",\"totals\":{\"subtotal\":9,\"tax\":0.92,"
            + "\"taxes\":[{\"label\":\"Tax\",\"rate\":10.25,\"amount\":0.92,\"taxable_amount\":9}],\"total\":9.92,"
            + "\"amount_paid\":9.92,\"balance_due\":0},\"lines\":[{\"description\":\"Latte\",\"quantity\":2,\"unit_price\":4.5,\"amount\":9}]}";

    static ReceiptEditClient client(MockServer server) {
        return ReceiptEditClient.builder().apiKey("re_live_test_key").baseUrl(server.url())
                .maxRetryDelay(Duration.ofSeconds(5)).build();
    }

    static ReceiptRequest cafe() {
        return new ReceiptRequest().seller(Party.named("Corner Cafe")).items(Item.of("Latte", 2, 4.5)).taxRate(10.25);
    }

    static Canned pdf() {
        return new Canned(200, "application/pdf", "%PDF-1.7 test".getBytes(StandardCharsets.UTF_8))
                .header("Content-Disposition", "attachment; filename=\"receipt-R-1.pdf\"")
                .header("X-ReceiptEdit-Document-Id", "doc_123")
                .header("X-ReceiptEdit-Total", "9.92 USD")
                .header("X-RateLimit-Remaining-Month", "299");
    }

    @Test
    void zipLookupIsAKeylessGet() throws Exception {
        try (MockServer server = new MockServer(Canned.json(200, ZIP_98101))) {
            ZipSalesTax tax = client(server).salesTax().zip(" 98101 ");
            assertEquals("WA", tax.getStateCode());
            assertEquals(10.55, tax.getRatePct());
            assertEquals(4.05, tax.getRates().get(0).getCityRatePct().orElseThrow());
            assertTrue(tax.getRates().get(0).getCountyRatePct().isEmpty());
            Recorded r = server.requests().get(0);
            assertEquals("GET", r.method);
            assertEquals("/api/v1/sales-tax/zip/98101", r.path);
            assertNull(r.header("Authorization"), "no key on free calls");
            assertTrue(r.header("Accept").contains("application/json"));
            assertEquals("receiptedit-java/1.0.0", r.header("User-Agent"));
        }
    }

    @Test
    void badZipIsRefusedBeforeSending() throws Exception {
        try (MockServer server = new MockServer()) {
            for (String bad : new String[] {"9810", "ABCDE", "98101-20"}) {
                ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> client(server).salesTax().zip(bad));
                assertEquals(ErrorCodes.INVALID_INPUT, e.getCode());
                assertEquals("zip", e.getField().orElseThrow());
                assertEquals(0, e.getStatus());
            }
            assertTrue(server.requests().isEmpty());
        }
    }

    @Test
    void zipNotFoundMapsToCode() throws Exception {
        try (MockServer server = new MockServer(Canned.json(404,
                "{\"error\":\"zip_not_found\",\"message\":\"Send a 5-digit US ZIP code, like 98101 or 98101-2034.\"}"))) {
            ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> client(server).salesTax().zip("00000"));
            assertEquals(404, e.getStatus());
            assertEquals(ErrorCodes.ZIP_NOT_FOUND, e.getCode());
            assertTrue(e.isNotFound());
            assertTrue(e.getMessage().startsWith("Send a 5-digit"));
            assertEquals(1, server.requests().size(), "404 is not retried");
        }
    }

    @Test
    void stateLookupAndNotFound() throws Exception {
        try (MockServer server = new MockServer(
                Canned.json(200, "{\"state\":\"New York\",\"state_code\":\"NY\",\"slug\":\"new-york\",\"state_sales_tax_pct\":4,\"top_cities\":[\"New York City\"]}"),
                Canned.json(404, "{\"error\":\"state_not_found\",\"message\":\"Unknown state slug 'atlantis'.\",\"valid_slugs\":[\"alabama\"]}"))) {
            ReceiptEditClient c = client(server);
            SalesTaxState ny = c.salesTax().state("New York");
            assertEquals("NY", ny.getStateCode());
            assertEquals(4.0, ny.getStateSalesTaxPct());
            ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> c.salesTax().state("Atlantis"));
            assertEquals(ErrorCodes.STATE_NOT_FOUND, e.getCode());
            assertEquals("/api/v1/sales-tax/new-york", server.requests().get(0).path);
            assertEquals("/api/v1/sales-tax/atlantis", server.requests().get(1).path);
        }
    }

    @Test
    void taxRatesCountryRegionAndList() throws Exception {
        try (MockServer server = new MockServer(
                Canned.json(200, "{\"code\":\"CA\",\"name\":\"Canada\",\"tax_name\":\"GST/HST\",\"standard_rate\":5,\"subdivisions\":[{\"code\":\"QC\",\"name\":\"Quebec\",\"combined_rate\":14.975,\"parts\":[{\"name\":\"GST\",\"rate\":5},{\"name\":\"QST\",\"rate\":9.975}]}]}"),
                Canned.json(200, "{\"country\":\"CA\",\"code\":\"PE\",\"name\":\"Prince Edward Island\",\"combined_rate\":15,\"parts\":[{\"name\":\"HST\",\"rate\":15}]}"),
                Canned.json(404, "{\"error\":{\"code\":\"NOT_FOUND\",\"message\":\"Send a two-letter country code, like GB, DE or CA.\"}}"),
                Canned.json(200, "{\"countries\":[{\"code\":\"DE\",\"name\":\"Germany\",\"tax_name\":\"VAT\",\"standard_rate\":19,\"has_subdivisions\":false}]}"))) {
            ReceiptEditClient c = client(server);
            CountryTaxRates ca = c.taxRates().country("ca");
            assertEquals(5.0, ca.getStandardRate().orElseThrow());
            assertEquals("QST", ca.getSubdivisions().get(0).getParts().get(1).getName());
            assertEquals(15.0, c.taxRates().region("CA", "Prince Edward Island").getCombinedRate());
            ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> c.taxRates().country("ZZ"));
            assertEquals(ErrorCodes.NOT_FOUND, e.getCode());
            assertEquals(19.0, c.taxRates().list().getCountries().get(0).getStandardRate().orElseThrow());
            List<Recorded> seen = server.requests();
            assertEquals("/api/v1/tax-rates/CA", seen.get(0).path);
            assertEquals("/api/v1/tax-rates/CA/Prince%20Edward%20Island", seen.get(1).path);
            assertEquals("/api/v1/tax-rates/ZZ", seen.get(2).path);
            assertEquals("/api/v1/tax-rates", seen.get(3).path);
            assertEquals("country", assertThrows(ReceiptEditException.class, () -> c.taxRates().country("Canada")).getField().orElseThrow());
        }
    }

    @Test
    void layoutsDecode() throws Exception {
        try (MockServer server = new MockServer(Canned.json(200,
                "{\"invoice\":[{\"id\":\"classic\",\"name\":\"Classic invoice\",\"description\":\"x\"}],\"receipt\":[{\"id\":\"thermal\",\"name\":\"Thermal receipt\",\"description\":\"y\"}],\"document_types\":{\"invoice\":[\"invoice\",\"quote\"]},\"languages\":[{\"code\":\"en\",\"name\":\"English\"}],\"new_field\":true}"))) {
            Layouts layouts = client(server).layouts();
            assertEquals("thermal", layouts.getReceipt().get(0).getId());
            assertEquals("English", layouts.getLanguages().get(0).getName());
            assertEquals(Boolean.TRUE, layouts.raw().get("new_field"));
        }
    }

    @Test
    void totalsPostsJsonWithoutKeyOrIdempotency() throws Exception {
        try (MockServer server = new MockServer(Canned.json(200, TOTALS))) {
            Totals totals = client(server).receipts().totals(cafe());
            assertEquals(9.92, totals.getTotals().getTotal());
            assertEquals(0.92, totals.getTotals().getTaxes().get(0).getAmount());
            assertEquals(9.0, totals.getLines().get(0).getAmount());
            Recorded r = server.requests().get(0);
            assertEquals("POST", r.method);
            assertEquals("/api/v1/receipts/totals", r.path);
            assertEquals("application/json", r.header("Content-Type"));
            assertNull(r.header("Authorization"));
            assertNull(r.header("Idempotency-Key"));
            assertEquals("{\"seller\":{\"name\":\"Corner Cafe\"},\"tax_rate\":10.25,\"items\":[{\"description\":\"Latte\",\"quantity\":2,\"unit_price\":4.5}]}",
                    new String(r.body, StandardCharsets.UTF_8));
        }
    }

    @Test
    void createReceiptReturnsFileAndHeaders() throws Exception {
        try (MockServer server = new MockServer(pdf())) {
            Document doc = client(server).receipts().create(cafe());
            assertArrayEquals("%PDF-1.7 test".getBytes(StandardCharsets.UTF_8), doc.getData());
            assertEquals("application/pdf", doc.getContentType());
            assertEquals("receipt-R-1.pdf", doc.getFileName().orElseThrow());
            assertEquals("doc_123", doc.getDocumentId().orElseThrow());
            assertEquals("9.92 USD", doc.getTotal().orElseThrow());
            assertEquals(299, doc.getRemainingMonth().orElseThrow());
            assertFalse(doc.isReplayed());
            Recorded r = server.requests().get(0);
            assertEquals("/api/v1/receipts", r.path);
            assertEquals("Bearer re_live_test_key", r.header("Authorization"));
            assertEquals(doc.getIdempotencyKey(), r.header("Idempotency-Key"));
            assertEquals(36, doc.getIdempotencyKey().length());
            assertEquals("file", r.json().get("output"));
        }
    }

    @Test
    void createInvoiceLinkWithExtraFieldsAndOwnKey() throws Exception {
        try (MockServer server = new MockServer(Canned.json(200,
                "{\"document_id\":\"6f1c\",\"download_url\":\"https://receiptedit.com/api/v1/documents/6f1c/file?t=x\",\"expires_at\":\"2026-12-26T10:00:00Z\",\"file_name\":\"invoice-INV-1.pdf\",\"format\":\"pdf\",\"totals\":{\"total\":1380,\"currency\":\"USD\"},\"remaining\":298}")
                .header("Idempotent-Replayed", "true"))) {
            Map<String, Object> einvoice = new LinkedHashMap<>();
            einvoice.put("format", "xrechnung");
            einvoice.put("buyer_reference", "991-01234-56");
            InvoiceRequest invoice = new InvoiceRequest().number("INV-1").seller(Party.named("Northwind Studio"))
                    .items(Item.of("Website design", 1, 1200)).set("einvoice", einvoice);
            DocumentLink link = client(server).invoices().createLink(invoice, "order-1042");
            assertEquals("6f1c", link.getDocumentId());
            assertEquals(298, link.getRemaining().orElseThrow());
            assertEquals(1380.0, link.getTotals().getTotal());
            assertTrue(link.isReplayed());
            assertEquals("order-1042", link.getIdempotencyKey());
            Recorded r = server.requests().get(0);
            assertEquals("/api/v1/invoices", r.path);
            assertEquals("order-1042", r.header("Idempotency-Key"));
            Map<String, Object> sent = r.json();
            assertEquals("link", sent.get("output"));
            assertEquals("INV-1", sent.get("number"));
            assertEquals(einvoice, sent.get("einvoice"));
        }
    }

    @Test
    void createNeedsAKey() throws Exception {
        try (MockServer server = new MockServer()) {
            ReceiptEditClient keyless = ReceiptEditClient.builder().apiKey("").baseUrl(server.url()).build();
            ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> keyless.receipts().create(cafe()));
            assertEquals(ErrorCodes.KEY_REQUIRED, e.getCode());
            assertEquals(401, e.getStatus());
            assertTrue(server.requests().isEmpty());
        }
    }

    @Test
    void retriesWithOneIdempotencyKey() throws Exception {
        try (MockServer server = new MockServer(
                Canned.json(503, "{\"error\":{\"code\":\"BUSY\",\"message\":\"Busy.\"}}").header("Retry-After", "0"),
                Canned.json(429, "{\"error\":{\"code\":\"RATE_LIMITED\",\"message\":\"10 a minute.\"}}").header("Retry-After", "0"),
                Canned.json(409, "{\"error\":{\"code\":\"IDEMPOTENCY_IN_PROGRESS\",\"message\":\"Still working.\"}}").header("Retry-After", "0"),
                pdf())) {
            ReceiptEditClient c = ReceiptEditClient.builder().apiKey("re_live_test_key").baseUrl(server.url()).maxRetries(3).build();
            Document doc = c.receipts().create(cafe());
            assertEquals("application/pdf", doc.getContentType());
            List<Recorded> seen = server.requests();
            assertEquals(4, seen.size());
            Set<String> keys = new HashSet<>();
            Set<String> bodies = new HashSet<>();
            for (Recorded r : seen) {
                keys.add(r.header("Idempotency-Key"));
                bodies.add(new String(r.body, StandardCharsets.UTF_8));
            }
            assertEquals(Set.of(doc.getIdempotencyKey()), keys);
            assertEquals(1, bodies.size(), "same body on every attempt");
        }
    }

    @Test
    void stopsAfterTwoRetries() throws Exception {
        Canned busy = Canned.json(503, "{\"error\":{\"code\":\"BUSY\",\"message\":\"Busy.\"}}").header("Retry-After", "0");
        try (MockServer server = new MockServer(busy, busy, busy)) {
            ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> client(server).receipts().create(cafe()));
            assertEquals(ErrorCodes.BUSY, e.getCode());
            assertTrue(e.isRetryable());
            assertEquals(3, server.requests().size(), "first try plus 2 retries");
        }
    }

    @Test
    void noRetryOnMonthlyLimitInputErrorsOrLongWaits() throws Exception {
        try (MockServer server = new MockServer(
                Canned.json(429, "{\"error\":{\"code\":\"MONTHLY_LIMIT\",\"message\":\"300 a month.\"}}").header("Retry-After", "0"),
                Canned.json(422, "{\"error\":{\"code\":\"EINVOICE_RULES_FAILED\",\"message\":\"Rules failed.\",\"field\":\"einvoice\",\"details\":[{\"rule\":\"BR-DE-15\",\"message\":\"Buyer reference missing\",\"location\":\"/Invoice\"}]}}"),
                Canned.json(429, "{\"error\":{\"code\":\"RATE_LIMITED\",\"message\":\"Wait.\"}}").header("Retry-After", "120"),
                new Canned(503, "text/html", "<html>Service Unavailable</html>".getBytes(StandardCharsets.UTF_8)))) {
            ReceiptEditClient c = client(server);
            assertEquals(ErrorCodes.MONTHLY_LIMIT, assertThrows(ReceiptEditException.class, () -> c.receipts().create(cafe())).getCode());

            ReceiptEditException rules = assertThrows(ReceiptEditException.class,
                    () -> c.invoices().create(new InvoiceRequest().seller(Party.named("X"))));
            assertEquals(ErrorCodes.EINVOICE_RULES_FAILED, rules.getCode());
            assertEquals("einvoice", rules.getField().orElseThrow());
            assertEquals("BR-DE-15", rules.getDetails().get(0).getRule().orElseThrow());

            ReceiptEditException limited = assertThrows(ReceiptEditException.class, () -> c.receipts().create(cafe()));
            assertEquals(ErrorCodes.RATE_LIMITED, limited.getCode());
            assertEquals(Duration.ofSeconds(120), limited.getRetryAfter().orElseThrow());

            ReceiptEditException html = assertThrows(ReceiptEditException.class, () -> c.receipts().totals(cafe()));
            assertEquals("HTTP_503", html.getCode());
            assertEquals("receiptedit: HTTP_503 (HTTP 503): Request failed with HTTP 503", html.toString());
            assertEquals(4, server.requests().size(), "one request each, no retries");
        }
    }

    @Test
    void badJsonAndNetworkErrors() throws Exception {
        try (MockServer server = new MockServer(Canned.json(200, "not json"))) {
            ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> client(server).layouts());
            assertEquals(ErrorCodes.INVALID_RESPONSE, e.getCode());
            assertEquals(200, e.getStatus());
        }
        int port;
        try (ServerSocket s = new ServerSocket(0)) {
            port = s.getLocalPort();
        }
        ReceiptEditClient c = ReceiptEditClient.builder().baseUrl("http://127.0.0.1:" + port).maxRetries(0).build();
        ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> c.salesTax().zip("98101"));
        assertEquals(ErrorCodes.NETWORK_ERROR, e.getCode());
        assertEquals(0, e.getStatus());
    }

    @Test
    void helpers() {
        ZonedDateTime now = ZonedDateTime.of(1994, 11, 6, 8, 49, 37, 0, ZoneOffset.UTC);
        assertEquals(Duration.ofSeconds(3), ReceiptEditException.parseRetryAfter("3", now));
        assertEquals(Duration.ofMillis(500), ReceiptEditException.parseRetryAfter("0.5", now));
        assertEquals(Duration.ofSeconds(10), ReceiptEditException.parseRetryAfter("Sun, 6 Nov 1994 08:49:47 GMT", now));
        assertNull(ReceiptEditException.parseRetryAfter("soon", now));
        assertEquals("%C3%8Ele%2Fx%20y", Paths.escape("\u00cele/x y"));
        assertEquals("a.pdf", Documents.fileName("attachment; filename=\"a.pdf\""));
        assertEquals("{\"a\":[1,2.5,true,null,\"x\\\"y\\n\"],\"b\":{}}",
                Json.write(Json.parse(" {\"a\": [1, 2.5, true, null, \"x\\\"y\\n\"], \"b\": {}} ")));
        assertThrows(IllegalArgumentException.class, () -> Json.parse("{\"a\":}"));
    }
}
