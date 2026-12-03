# Behavioral Patterns

Behavioral patterns deal with **how objects behave and share responsibilities**: which object does what, and how they communicate. They usually replace long `if`/`switch` blocks or hard-wired calls with small objects that each handle one case.

| Pattern | Question it answers | Example in this repo | Docs |
|---|---|---|---|
| Observer | How do many objects react automatically when one object changes? | `OrderTracker` notifies email, SMS and warehouse subscribers when an order's status changes | [README](observer/README.md) · Interview guide not written yet |
| State | How does an object change its behavior when its state changes? | Document workflow: Draft → Review → Approved | [README](state/README.md) · [Interview](state/INTERVIEW.md) |
| Strategy | How do I choose or swap an algorithm at runtime? | Credit card and PayPal payments behind `PaymentStrategy` | [README](strategy/README.md) · [Interview](strategy/INTERVIEW.md) |

## State and Strategy

Both patterns have the same structure: a context object that holds an interface with several implementations. The difference is who changes the implementation.

| | Strategy | State |
|---|---|---|
| Who picks the implementation | The client | The state objects themselves, as part of a transition |
| Do implementations know about each other? | No | Yes, a state knows which state comes next |
| Typical question | "Which way should I do this?" | "What stage is this object in?" |
| Example in this repo | `PaymentContext` with `CreditCardPayment` or `PayPalPayment` | `DocumentContext` moving through `DraftState`, `ReviewState`, `ApprovedState` |
