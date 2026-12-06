# Template Method Pattern

**Category:** Behavioral | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Write the steps of an algorithm once, in a single method of a base class, and let subclasses supply some of those steps without being able to change their order or skip any of them.

## Problem

Every order gets two invoices: a PDF for the customer, and a CSV file that the accounts team imports into its accounting software. Both invoices follow the same steps. Add up the line items, add 18% GST, then write a header, one line per item and the totals. Only the way each step is written out differs.

If the two formats are written as separate classes, each one repeats the steps and the tax rule:

```java
// Without the pattern: each format has its own copy of the steps and the GST calculation
class PdfInvoiceGenerator {
    void generate(Invoice invoice) {
        double subtotal = 0;
        for (InvoiceItem item : invoice.getItems()) {
            subtotal += item.getAmount();
        }
        double gst = subtotal * 18 / 100;
        // ... write the PDF header, items and totals
    }
}

class CsvInvoiceGenerator {
    void generate(Invoice invoice) {
        double subtotal = 0;
        for (InvoiceItem item : invoice.getItems()) {
            subtotal += item.getAmount();
        }
        double gst = subtotal * 18 / 100;   // a second copy that must be kept in sync
        // ... write the CSV header, rows and totals
    }
}
```

The copies drift apart over time. When the tax rule or the rounding changes, someone updates the PDF class and forgets the CSV class, and the customer's invoice no longer matches the accounts team's books. Nothing stops the next format from skipping a step either, such as leaving out the GST line.

## Solution

Move the steps into one method of an abstract base class, `InvoiceGenerator.generate()`. This method is the *template method*. It calculates the totals itself, and for each step that depends on the format it calls an abstract method: `writeHeader()`, `writeLineItem()` and `writeTotals()`. Each format is a subclass that implements only those methods.

`generate()` is `final`, so a subclass can't change the order or skip a step. The subtotal calculation is `private` to the base class, so every format gets the same totals. A step that only some formats need is a *hook*: `writeFooter()` has an empty default, and a subclass overrides it only if it wants a footer.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Abstract class | Holds the template method and the shared steps, and declares the steps that vary | `InvoiceGenerator` |
| Template method | Calls the steps in a fixed order. Declared `final`. | `InvoiceGenerator.generate(invoice)` |
| Primitive operations | Abstract steps that every subclass must implement | `writeHeader()`, `writeLineItem()`, `writeTotals()` |
| Hook | An optional step with a default body, often empty, that subclasses may override | `writeFooter()` (does nothing by default) |
| Concrete classes | Implement the primitive operations, and override hooks when they need to | `PdfInvoiceGenerator`, `CsvInvoiceGenerator` |
| Client | Calls the template method on a concrete class | `TemplateMethodPatternDemo` |

`Invoice` and `InvoiceItem` are plain data classes that hold the invoice number, the customer's name and the line items.

## Example in this repo

The template method in `InvoiceGenerator`:

```java
public final void generate(Invoice invoice) {
    double subtotal = calculateSubtotal(invoice);   // shared step, private to the base class
    double gst = subtotal * GST_PERCENT / 100;
    double grandTotal = subtotal + gst;

    writeHeader(invoice);                           // primitive operations: each format writes its own
    for (InvoiceItem item : invoice.getItems()) {
        writeLineItem(item);
    }
    writeTotals(subtotal, gst, grandTotal);
    writeFooter();                                  // hook: does nothing unless a subclass overrides it
}
```

The demo creates one invoice and passes it to both generators. Invoice INV-1001 for Asha Verma has a ₹60,000 laptop and two wireless mice at ₹1,500 each:

| Step | Done by | Result |
|---|---|---|
| Subtotal | `InvoiceGenerator` | ₹60,000 + 2 × ₹1,500 = ₹63,000 |
| GST (18%) | `InvoiceGenerator` | ₹63,000 × 18 / 100 = ₹11,340 |
| Grand total | `InvoiceGenerator` | ₹63,000 + ₹11,340 = ₹74,340 |
| Header, line items and totals | `PdfInvoiceGenerator` or `CsvInvoiceGenerator` | Labelled PDF lines, or CSV rows |
| Footer (hook) | Only `PdfInvoiceGenerator` overrides it | A thank-you line on the PDF. The CSV file has no footer. |

Both invoices show ₹74,340, because the calculation exists in only one place. A third format, such as the JSON used for GST e-invoicing, would be one new subclass with three methods. `InvoiceGenerator` wouldn't change.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.behavioral.templatemethod.TemplateMethodPatternDemo
```

Expected output:

```
=== PDF invoice for the customer ===
[PDF] TAX INVOICE INV-1001
[PDF] Billed to: Asha Verma
[PDF] Laptop x 1 @ ₹60000.0 = ₹60000.0
[PDF] Wireless mouse x 2 @ ₹1500.0 = ₹3000.0
[PDF] Subtotal: ₹63000.0
[PDF] GST (18%): ₹11340.0
[PDF] Grand total: ₹74340.0
[PDF] Thank you for shopping with us!

=== CSV invoice for the accounts team ===
invoice_number,INV-1001
customer,Asha Verma
item,quantity,unit_price,amount
Laptop,1,60000.0,60000.0
Wireless mouse,2,1500.0,3000.0
subtotal,,,63000.0
gst_18_percent,,,11340.0
grand_total,,,74340.0
```

The demo has no PDF library, so each `[PDF]` line stands in for a line drawn on the PDF page.

## Hooks and abstract steps

| | Abstract step (primitive operation) | Hook |
|---|---|---|
| Declared as | `protected abstract` | `protected`, with a default body (often empty) |
| Must a subclass override it? | Yes, or the subclass doesn't compile | No |
| Use it for | Steps that every variant does differently | Optional steps, or extra behavior at a fixed point |
| In this repo | `writeHeader()`, `writeLineItem()`, `writeTotals()` | `writeFooter()` |

A hook can also return a value that the template method checks. For example, `protected boolean includeGstBreakup() { return true; }` would let a subclass switch off the GST line without being able to reorder the other steps.

## Who calls whom

With ordinary inheritance, a subclass calls `super.method()` to reuse its parent's code. Template Method reverses that: the base class calls the subclass's methods. `PdfInvoiceGenerator` never calls `generate()` and never decides when its methods run. It only supplies the steps, and `InvoiceGenerator` calls them at the right moment. This is known as the Hollywood Principle: "Don't call us, we'll call you."

Three modifiers enforce it:

- `final` on `generate()`: a subclass can't override the template and change the order.
- `private` on `calculateSubtotal()`: a subclass can't change how the totals are calculated.
- `protected` on the steps: subclasses can implement them, and clients call `generate()` instead. In Java, `protected` also allows access from the same package, so this hides the steps only from code in other packages. `TemplateMethodPatternDemo` is in the same package and could technically call `writeHeader()` directly.

## When to use

- Several classes follow the same steps in the same order, and differ only in some of those steps.
- A rule must apply to every variant, such as tax calculation, validation, logging or closing a resource, and no subclass should be able to skip it.
- You're writing a framework or base class and want its users to plug code in at fixed points, such as `onStart()` or `beforeSave()`.

## When not to use

- The variants differ in their whole algorithm, not in a few steps. Use Strategy.
- The behavior must change at runtime. A subclass is chosen when the object is created and can't be swapped later.
- Behaviour varies in two independent ways, such as format (PDF, CSV) and delivery (email, SFTP upload). A subclass for every pair multiplies quickly: 2 formats × 2 channels is already 4 classes. Keep the template method for one dimension and pass the other in as a strategy object.
- Subclasses would need to know the base class's internals to work correctly. Deep hierarchies with many hooks are hard to follow and break when the base class changes.

## Real-world examples

- `java.io.InputStream`: `read(byte[], int, int)` is written once and calls the abstract single-byte `read()`, which each stream subclass supplies.
- `java.util.AbstractList`: implement `get(int)` and `size()`, and you get `indexOf()`, `iterator()`, `equals()` and `hashCode()` built on top of them.
- `javax.servlet.http.HttpServlet.service()`: reads the HTTP method and calls `doGet()`, `doPost()` and so on. Those methods are hooks. By default they send an error response, and a servlet overrides only the ones it supports.
- `java.util.concurrent.locks.AbstractQueuedSynchronizer`: `acquire()` is `final` and handles queuing and blocking threads. It calls `tryAcquire()`, which `ReentrantLock` overrides. `Semaphore` overrides the shared version, `tryAcquireShared()`.
- Spring `AbstractApplicationContext.refresh()`: runs the container's startup steps in a fixed order and calls hooks such as `postProcessBeanFactory()` and `onRefresh()`, which subclasses fill in.
- JUnit 3 `TestCase.runBare()`: always called `setUp()`, then the test, then `tearDown()`. JUnit 5 keeps that fixed order with `@BeforeEach` and `@AfterEach` annotations instead of overridden methods.
