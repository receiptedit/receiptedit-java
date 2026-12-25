package com.receiptedit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Live tests against the real API. They only call free, no-key endpoints and make no documents.
 * Run them with {@code RECEIPTEDIT_LIVE=1 mvn test -Dtest=LiveTest}. RECEIPTEDIT_BASE_URL changes
 * the host. The document test also needs RECEIPTEDIT_TEST_KEY.
 */
@EnabledIfEnvironmentVariable(named = "RECEIPTEDIT_LIVE", matches = "1")
class LiveTest {
    static String base() {
        String b = System.getenv("RECEIPTEDIT_BASE_URL");
        return b == null || b.isEmpty() ? ReceiptEditClient.DEFAULT_BASE_URL : b;
    }

    static ReceiptEditClient live() {
        return ReceiptEditClient.builder().apiKey("").baseUrl(base()).userAgent("receiptedit-java-live-test")
                .maxRetryDelay(Duration.ofSeconds(20)).build();
    }

    static ReceiptRequest cafe() {
        return new ReceiptRequest().seller(Party.named("Corner Cafe")).items(Item.of("Latte", 2, 4.5)).taxRate(10.25);
    }

    @AfterEach
    void pause() throws InterruptedException {
        Thread.sleep(1500);
    }

    @Test
    void salesTaxZip98101() throws InterruptedException {
        ZipSalesTax tax = live().salesTax().zip("98101");
        assertEquals("98101", tax.getZip());
        assertEquals("WA", tax.getStateCode());
        assertTrue(tax.getRatePct() > 6.5);
        assertFalse(tax.getRates().isEmpty());
        Thread.sleep(1500);
        ReceiptEditException e = assertThrows(ReceiptEditException.class, () -> live().salesTax().zip("00000"));
        assertEquals(ErrorCodes.ZIP_NOT_FOUND, e.getCode());
        assertEquals(404, e.getStatus());
    }

    @Test
    void salesTaxState() throws InterruptedException {
        SalesTaxState ny = live().salesTax().state("New York");
        assertEquals("new-york", ny.getSlug());
        assertEquals("NY", ny.getStateCode());
        Thread.sleep(1500);
        SalesTaxState tx = live().salesTax().state("TX");
        assertEquals("Texas", tx.getState());
        assertEquals(6.25, tx.getStateSalesTaxPct());
        Thread.sleep(1500);
        assertEquals(ErrorCodes.STATE_NOT_FOUND,
                assertThrows(ReceiptEditException.class, () -> live().salesTax().state("Atlantis")).getCode());
    }

    @Test
    void layouts() {
        Layouts layouts = live().layouts();
        assertTrue(layouts.getReceipt().stream().anyMatch(l -> l.getId().equals("thermal")));
        assertTrue(layouts.getInvoice().stream().anyMatch(l -> l.getId().equals("classic")));
    }

    @Test
    void totals() {
        Totals totals = live().receipts().totals(cafe());
        assertEquals(9.0, totals.getTotals().getSubtotal());
        assertEquals(0.92, totals.getTotals().getTax());
        assertEquals(9.92, totals.getTotals().getTotal());
    }

    @Test
    void taxRates() throws InterruptedException {
        CountryTaxRates ca = live().taxRates().country("CA");
        assertEquals("GST/HST", ca.getTaxName());
        assertEquals(5.0, ca.getStandardRate().orElseThrow());
        Thread.sleep(1500);
        assertEquals(14.975, live().taxRates().region("CA", "QC").getCombinedRate());
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "RECEIPTEDIT_TEST_KEY", matches = ".+")
    void createReceiptWithTestKey() {
        ReceiptEditClient c = ReceiptEditClient.builder().apiKey(System.getenv("RECEIPTEDIT_TEST_KEY")).baseUrl(base()).build();
        Document doc = c.receipts().create(cafe());
        assertTrue(new String(doc.getData(), 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF"));
    }
}
