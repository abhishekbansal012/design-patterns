# Behavioral Patterns

Behavioral patterns deal with **how objects behave and share responsibilities**: which object does what, and how they communicate. They usually replace long `if`/`switch` blocks or hard-wired calls with small objects that each handle one case.

| Pattern | Question it answers | Example in this repo | Docs |
|---|---|---|---|
| Observer | How do many objects react automatically when one object changes? | `OrderTracker` notifies email, SMS and warehouse subscribers when an order's status changes | [README](observer/README.md) · Interview guide not written yet |
| State | How does an object change its behavior when its state changes? | Document workflow: Draft → Review → Approved | [README](state/README.md) · [Interview](state/INTERVIEW.md) |
| Strategy | How do I choose or swap an algorithm at runtime? | Credit card and PayPal payments behind `PaymentStrategy` | [README](strategy/README.md) · [Interview](strategy/INTERVIEW.md) |
| Template Method | How do several classes follow the same steps while each fills in its own details? | PDF and CSV invoices share `InvoiceGenerator.generate()`, which calculates 18% GST once for both | [README](templatemethod/README.md) · [Interview](templatemethod/INTERVIEW.md) |

## State and Strategy

Both patterns have the same structure: a context object that holds an interface with several implementations. The difference is who changes the implementation.

| | Strategy | State |
|---|---|---|
| Who picks the implementation | The client | The state objects themselves, as part of a transition |
| Do implementations know about each other? | No | Yes, a state knows which state comes next |
| Typical question | "Which way should I do this?" | "What stage is this object in?" |
| Example in this repo | `PaymentContext` with `CreditCardPayment` or `PayPalPayment` | `DocumentContext` moving through `DraftState`, `ReviewState`, `ApprovedState` |

## Strategy and Template Method

Both patterns let you vary part of an algorithm. The difference is how the varying part is supplied.

| | Strategy | Template Method |
|---|---|---|
| Mechanism | Composition: the context holds a strategy object | Inheritance: a subclass overrides some steps |
| What varies | The whole algorithm | Some steps. The base class keeps the order and the shared steps. |
| When the choice is made | At runtime, and it can be swapped later | When the object is created, and it can't change afterwards |
| Example in this repo | `PaymentContext` switches from `CreditCardPayment` to `PayPalPayment` | `PdfInvoiceGenerator` and `CsvInvoiceGenerator` fill in the steps of `InvoiceGenerator.generate()` |
