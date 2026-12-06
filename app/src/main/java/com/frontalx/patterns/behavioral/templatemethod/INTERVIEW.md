# Template Method: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Template Method fixes the steps of an algorithm in one base-class method and lets subclasses fill in some of the steps.
- **Category:** Behavioral.
- **Everyday analogy:** building a house. The order is always foundation, walls, roof. Within that order, you choose brick or wooden walls.
- **Problem it solves:** several classes repeat the same steps, and their copies of the shared logic drift apart. In the repo, the PDF and CSV invoices must calculate GST the same way.
- **Roles:** Abstract class (`InvoiceGenerator`), Template method (`generate()`), Primitive operations (`writeHeader()`, `writeLineItem()`, `writeTotals()`), Hook (`writeFooter()`), Concrete classes (`PdfInvoiceGenerator`, `CsvInvoiceGenerator`), Client (`TemplateMethodPatternDemo`).
- **Demo numbers:** a ₹60,000 laptop plus 2 × ₹1,500 mice gives a ₹63,000 subtotal, ₹11,340 GST and a ₹74,340 grand total, the same in the PDF and the CSV.
- **Key modifiers:** `final` template method, `private` shared step, `protected` steps.
- **Hook vs abstract step:** an abstract step must be implemented, while a hook has a default and is optional. Only the PDF overrides `writeFooter()`.
- **Hollywood Principle:** "Don't call us, we'll call you." The base class calls the subclass, not the other way round.
- **Principles:** Don't Repeat Yourself, and Open/Closed (a new format is one new subclass).
- **Template Method vs Strategy:** inheritance and some steps, fixed when the object is created, versus composition and the whole algorithm, swappable at runtime.
- **Seen in:** `InputStream.read(byte[], int, int)`, `AbstractList`, `HttpServlet.service()`, `AbstractQueuedSynchronizer.acquire()`, Spring `AbstractApplicationContext.refresh()`.

## The 30-second answer

> "Template Method puts the steps of an algorithm in one method of a base class, and lets subclasses fill in the steps that vary. In my repo, every order gets a PDF invoice for the customer and a CSV for the accounts team. Both follow the same steps: total the items, add 18% GST, then write the header, the line items and the totals. `InvoiceGenerator.generate()` is the template method. It's `final`, it calculates GST itself, and it calls abstract methods like `writeHeader()`, which `PdfInvoiceGenerator` and `CsvInvoiceGenerator` implement. So both invoices show the same ₹74,340, and a new format is just one subclass. In Java, `HttpServlet.service()` works the same way: it fixes how a request is handled and calls your `doGet()` or `doPost()`."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and a picture of a house going up: foundation, walls, roof.

"Every house is built in the same order: foundation, then walls, then roof. You can't put the roof on first. Within that order you still have choices: brick walls or wooden walls, tiles or metal sheets on the roof. The order is fixed, and the details are yours. That's the Template Method pattern. A base class fixes the steps, and subclasses fill in the details."

### 2. The problem

**Show:** the "Without the pattern" snippet from [README.md](README.md#problem), two classes that each have their own GST calculation.

"Our store sends two invoices for every order. The customer gets a PDF. The accounts team gets a CSV file that they import into their accounting software. Both invoices go through the same steps: add up the items, add 18% GST, then write a header, one line per item, and the totals.

Suppose we write `PdfInvoiceGenerator` and `CsvInvoiceGenerator` as two separate classes. Each has its own loop to add up the items and its own GST calculation. Then the tax rule changes, or we fix a rounding bug, and someone updates the PDF class but forgets the CSV one. Now the customer's invoice shows one total and the accounts team's books show another. And nothing stops the next developer from writing a format that leaves out the GST line completely."

### 3. The idea

"Template Method says: write the steps once, in one method of the base class. That method is called the *template method*. The steps that are the same for everyone, like calculating GST, are done right there. The steps that differ, like how to write a line item, are abstract methods that the template method calls. Each subclass implements only those. And the subclass never decides *when* its methods run. The base class calls them."

### 4. Code walkthrough

**Show:** `InvoiceGenerator.java`, the `generate()` method.

"Here's `InvoiceGenerator`, an abstract class. `generate()` is the template method. First it calculates the subtotal with a private method, then GST at 18%, then the grand total. Then it calls `writeHeader()`, `writeLineItem()` once for each item, `writeTotals()`, and finally `writeFooter()`.

Look at three modifiers. `generate()` is `final`, so no subclass can override it to change the order or skip GST. `calculateSubtotal()` is `private`, so no subclass can change how the totals are worked out. And the steps are `protected`, because subclasses fill them in and clients aren't meant to call them."

**Show:** the abstract method declarations and `writeFooter()`.

"There are two kinds of step. `writeHeader`, `writeLineItem` and `writeTotals` are abstract. The GoF book calls these *primitive operations*. Every subclass must implement them, or it won't compile. `writeFooter` is different: it has an empty body. That's a *hook*, an optional step with a default. A subclass overrides it only if it needs to."

**Show:** `PdfInvoiceGenerator.java`.

"`PdfInvoiceGenerator` implements the three steps. In a real app, this is where we'd call a PDF library. Here, each `println` with a `[PDF]` prefix stands for a line drawn on the page. It also overrides the hook, to end the invoice with 'Thank you for shopping with us!'"

**Show:** `CsvInvoiceGenerator.java`.

"`CsvInvoiceGenerator` implements the same three steps as comma-separated rows. It doesn't override `writeFooter()`, so it gets the default, which does nothing. An accounting import doesn't need a thank-you note."

**Show:** `TemplateMethodPatternDemo.java`, then run it.

"In the demo, I create one invoice, INV-1001 for Asha Verma: a ₹60,000 laptop and two wireless mice at ₹1,500 each. I pass the same invoice to both generators. Look at the output. The PDF shows a subtotal of ₹63,000, GST of ₹11,340 and a grand total of ₹74,340. The CSV shows exactly the same three numbers in a different format. They can't disagree, because the calculation exists in only one place. And only the PDF has a footer, because only the PDF overrode the hook."

### 5. Who calls whom

"Interviewers like this part. With normal inheritance, the subclass calls the parent, with `super.something()`. Template Method turns that around: the base class calls the subclass. `PdfInvoiceGenerator` never calls `generate()` and never decides the order. It only provides the pieces. This is called the Hollywood Principle: 'Don't call us, we'll call you.' Frameworks are built this way. You write `doGet()`, and the servlet container decides when to call it."

### 6. Adding a format

"Now the business needs a third format, say JSON for GST e-invoicing. I write one subclass with three methods. `InvoiceGenerator` doesn't change, and neither do the PDF and CSV classes. The new format gets the correct GST automatically, and it can't skip a step, because it doesn't control the steps. That's the Open/Closed Principle: open for extension, closed for modification."

### 7. Where you've seen it

**Show:** `HttpServlet.service()` calling `doGet()` and `doPost()`, and a small class extending `AbstractList`.

"`HttpServlet.service()` is a template method. It looks at the HTTP method and calls `doGet()`, `doPost()` and so on. Those are hooks: by default they send an error response, and you override only the ones your servlet supports. `AbstractList` is another example. Implement `get()` and `size()`, and you get `indexOf()`, `iterator()`, `equals()` and more, all built on your two methods. Inside `java.util.concurrent`, `AbstractQueuedSynchronizer.acquire()` is a final template method that calls `tryAcquire()`, and `ReentrantLock` supplies that step."

### 8. Template Method vs Strategy

"Be ready for this question. Both let you vary part of an algorithm. Template Method uses *inheritance*: the base class owns the steps, and you vary *some* of them by subclassing. The choice is made when you create the object, and it can't change later. Strategy uses *composition*: the whole algorithm is a separate object that you pass in, and you can swap it at runtime. In this repo, `PaymentContext` can switch from credit card to PayPal on the same object. A `PdfInvoiceGenerator` can never turn into a CSV generator."

### 9. Trade-offs

"The benefits: shared logic is written once, the order of steps is guaranteed, and a new variant only fills in what's different. The costs all come from inheritance. Subclasses are tied to the base class, so a change to the base class can break them. A Java class can extend only one parent. And if behavior varies in two directions, say format *and* delivery channel, you end up with a subclass for every combination. At that point, keep the template method for one direction and use a strategy object for the other."

### 10. Wrap-up

"To summarize: one `final` method in the base class fixes the steps. Shared steps live in the base class. Abstract steps must be filled in, and hooks may be. Whenever you see two classes copying the same sequence of steps with small differences, think Template Method."

## Follow-up questions

**Q: Why is the template method `final`?**
A: So subclasses can't change the order of the steps or skip one, such as the GST calculation. Without `final`, a subclass could override `generate()`, and the guarantee would be gone.

**Q: What's the difference between a hook and an abstract method?**
A: Every subclass must implement an abstract method. A hook has a default implementation, often empty, and a subclass overrides it only when it needs to. In the demo, `writeFooter()` is a hook: the PDF generator overrides it and the CSV generator doesn't.

**Q: Why an abstract class and not an interface with default methods?**
A: Interface methods can't be `final` or `protected`. Any implementing class could override a default template method, and any client could call the individual steps. An abstract class can make the template method `final`, the steps `protected` and the shared helpers `private`. Interfaces can have private methods since Java 9, but still no `final` or `protected` ones.

**Q: Does `protected` stop clients from calling the steps?**
A: Only clients in other packages. In Java, `protected` also gives access to every class in the same package. `TemplateMethodPatternDemo` is in the same package, so it could call `writeHeader()` directly. In a real codebase, the client usually lives in a different package.

**Q: What is the Hollywood Principle?**
A: "Don't call us, we'll call you." High-level code, such as a base class or a framework, calls low-level code, such as your subclass, at the right time, instead of the other way round. Template Method and most frameworks work this way.

**Q: How is Template Method related to Factory Method?**
A: A factory method is often one step inside a template method. For example, a template method could call an abstract `createExporter()` that each subclass implements to return its own object. Template Method is about the order of steps, and Factory Method is about which object gets created.

**Q: Spring has `JdbcTemplate`. Is that the Template Method pattern?**
A: It follows the same idea: a fixed workflow (get a connection, run the statement, translate exceptions, close everything) with a variable part in the middle. But it uses callbacks instead of subclasses. You pass in a `RowMapper` or a lambda instead of extending a class, which makes it closer to Strategy.

**Q: What if invoices vary by format and by delivery channel?**
A: With inheritance alone, you'd need a subclass for every pair: PDF by email, PDF by SFTP, CSV by email, CSV by SFTP. Keep the template method for the format, and pass the delivery channel in as a strategy object.

**Q: Can Template Method be done with lambdas?**
A: You can pass the varying steps in as functional interfaces, such as `generate(invoice, item -> ...)`. The design then uses composition instead of inheritance, so it's really Strategy or callbacks. That works well when only one or two small steps vary.

**Q: Is `double` a good type for money?**
A: Not in production. Use `BigDecimal` with an explicit rounding mode, or store amounts in paise as a `long`. The demo uses `double` to stay readable, and calculates GST as `subtotal * 18 / 100` so that the demo's figures come out exact.

## Often confused with

| Pattern | Difference |
|---|---|
| Strategy | Swaps the whole algorithm through composition, at runtime. Template Method varies some steps through inheritance, fixed when the object is created. |
| Factory Method | Varies which object gets created. It is often one step inside a template method. |
| Builder | A Builder's director also runs steps in a fixed order, but its goal is to construct an object, and the steps live on a separate builder object, not in subclasses. |
| Any abstract class | Not every abstract class is a Template Method. The pattern needs a concrete method in the base class that calls the abstract steps in a fixed order. |
