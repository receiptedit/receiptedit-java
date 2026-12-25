# ReceiptEdit for Java

ReceiptEdit is a free receipt maker and invoice generator. This is its official Java client.

[![Maven Central](https://img.shields.io/maven-central/v/com.receiptedit/receiptedit.svg)](https://central.sonatype.com/artifact/com.receiptedit/receiptedit)

With the [ReceiptEdit API](https://receiptedit.com/developers) you can:

- Make receipts (also donation and rent receipts) as PDF or PNG.
- Make invoices, quotes, estimates, proforma invoices, credit notes, purchase orders and packing slips.
- Work out receipt and invoice totals for free.
- Look up 2026 US sales tax by ZIP code or state, and VAT, GST and sales tax rates by country. No key needed.

Java 11 or newer, built on `java.net.http`, no dependencies.

## Install

Maven:

```xml
<dependency>
  <groupId>com.receiptedit</groupId>
  <artifactId>receiptedit</artifactId>
  <version>1.0.0</version>
</dependency>
```

Gradle:

```groovy
implementation 'com.receiptedit:receiptedit:1.0.0'
```

## Sales tax by ZIP code (no key)

```java
import com.receiptedit.*;

ReceiptEditClient client = ReceiptEditClient.create();

ZipSalesTax tax = client.salesTax().zip("98101");
System.out.println(tax.getZip() + " " + tax.getStateCode() + ": " + tax.getRatePct() + "%"); // 98101 WA: 10.55%

SalesTaxState texas = client.salesTax().state("TX");
System.out.println(texas.getState() + " state rate: " + texas.getStateSalesTaxPct() + "%");

RegionTaxRate quebec = client.taxRates().region("CA", "QC");
System.out.println("Quebec GST + QST: " + quebec.getCombinedRate() + "%");
```

Sales tax data is free for any use with a visible link to ReceiptEdit (https://receiptedit.com).

## Make a receipt

Making documents needs a free key from https://receiptedit.com/account/developer. Pass it to the builder or set `RECEIPTEDIT_API_KEY`.

```java
import com.receiptedit.*;
import java.nio.file.Files;
import java.nio.file.Path;

ReceiptEditClient client = ReceiptEditClient.builder().apiKey("re_live_your_key").build();

ReceiptRequest receipt = new ReceiptRequest()
    .seller(Party.named("Corner Cafe").address("88 Pike Street\nSeattle, WA 98101"))
    .items(Item.of("Latte", 2, 4.50), Item.of("Bagel", 1, 3.25))
    .taxRate(10.25)
    .paymentMethod("Card");

// Free check of the totals first (no key, not counted).
Totals totals = client.receipts().totals(receipt);
System.out.println("total " + totals.getTotals().getTotal());

// The PDF itself.
Document doc = client.receipts().create(receipt);
Files.write(Path.of("receipt.pdf"), doc.getData());

// Or a download link that works for 24 hours.
DocumentLink link = client.receipts().createLink(receipt);
System.out.println(link.getDownloadUrl());
```

Invoices work the same way with `client.invoices()` and `InvoiceRequest`. Fields this library does not name can be set with `set("field", value)`, for example `invoice.set("einvoice", Map.of("format", "xrechnung", "buyer_reference", "991-01234-56"))`. Every answer also has `raw()` with the full JSON as a map.

## Errors and retries

Every call throws the unchecked `ReceiptEditException` with `getStatus()`, `getCode()`, `getMessage()`, `getField()` and `getDetails()`. Unknown ZIP codes and states give `ZIP_NOT_FOUND` and `STATE_NOT_FOUND`.

```java
try {
    client.salesTax().zip("00000");
} catch (ReceiptEditException e) {
    if (ErrorCodes.ZIP_NOT_FOUND.equals(e.getCode())) {
        System.out.println("unknown ZIP");
    }
}
```

The client retries `503 BUSY`, `429 RATE_LIMITED` and `409 IDEMPOTENCY_IN_PROGRESS` up to 2 times, waiting as long as `Retry-After` says. Every document call sends one `Idempotency-Key` (yours, via `create(body, key)`, or a random UUID) on every attempt, so a retry never makes a second document. The monthly limit and input errors are not retried.

## Tests

```sh
mvn verify                                   # mock server tests, no network
RECEIPTEDIT_LIVE=1 mvn test -Dtest=LiveTest  # free no-key endpoints on receiptedit.com
```

## Links

- Receipt maker: https://receiptedit.com/receipt-maker
- Invoice generator: https://receiptedit.com/invoice-generator
- API docs: https://receiptedit.com/developers
- OpenAPI spec: https://receiptedit.com/api/v1/openapi.json

## License

MIT. Copyright ReceiptEdit.
