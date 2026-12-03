# State Pattern

**Category:** Behavioral | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Let an object change its behavior when its internal state changes, by moving the behavior for each state into its own class. From the outside, the object seems to change its class.

## Problem

A document goes through an approval workflow: Draft → Review → Approved. What `next()` and `prev()` do depends on the current state. Approved can't move forward, and Draft can't move back. The obvious implementation is a `status` field plus a `switch` in every method. Each new state (for example, Rejected or Published) means editing every `switch`, and the rules for one state end up spread across many methods.

## Solution

Create one class per state, all implementing a `DocumentState` interface. The document (the *context*) holds a reference to its current state object and passes every call to it. Each state class decides what happens in that state, including which state comes next, and tells the context to switch.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Context | Holds the current state and delegates to it | `DocumentContext` (`nextState()`, `prevState()`, `printStatus()`) |
| State interface | The operations whose behavior depends on state | `DocumentState` (`next`, `prev`, `printStatus`) |
| Concrete states | Behavior for one state, plus its transitions | `DraftState`, `ReviewState`, `ApprovedState` |
| Client | Calls the context, never the states | `StatePatternDemo` |

## Example in this repo

Transitions:

| Current state | `next()` | `prev()` |
|---|---|---|
| `DraftState` (initial) | → `ReviewState` | Stays. Prints "Draft is the initial state." |
| `ReviewState` | → `ApprovedState` | → `DraftState` |
| `ApprovedState` | Stays. Prints "Document is already approved." | → `ReviewState` |

```
        next            next
Draft ───────▶ Review ───────▶ Approved
      ◀───────        ◀───────
        prev            prev
```

`DocumentContext` starts in `DraftState`. Each state receives the context as a parameter and calls `context.setState(...)` to move to the next state.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.behavioral.state.StatePatternDemo
```

Expected output (next, next, then prev):

```
Document is in Draft state.
Document is under Review.
Document is Approved.
Document is under Review.
```

## When to use

- An object behaves differently depending on its state, and it has several states.
- Code has large `if`/`switch` blocks on a status field that repeat across methods.
- Transitions follow clear rules: workflows, order lifecycles, connections, vending machines, traffic lights.

## When not to use

- There are only two or three states with simple behavior. A `switch` or an `enum` is easier to read.
- States rarely change and no new ones are expected.

## Real-world examples

- Order lifecycles: Placed → Paid → Shipped → Delivered, or Cancelled.
- Document and approval workflows, like this example.
- TCP connection states (Listen, Established, Closed), a classic example from the GoF book.
- Spring Statemachine, a library for building state machines with this structure.
