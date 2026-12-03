# State: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** State lets an object change its behavior when its internal state changes, by giving each state its own class.
- **Category:** Behavioral, because it is about how objects behave and share responsibilities.
- **Problem it solves:** a `status` field plus the same `switch` repeated in every method.
- **Roles:** Context (`DocumentContext`), State interface (`DocumentState`), Concrete states (`DraftState`, `ReviewState`, `ApprovedState`), Client (`StatePatternDemo`).
- **Flow in the repo:** Draft ⇄ Review ⇄ Approved. `next()` on Approved and `prev()` on Draft stay put.
- **Who changes the state:** the state objects call `context.setState(...)`. The client never does.
- **Benefit:** adding a state means adding a class. Each state's rules are in one place.
- **Principles:** Open/Closed and Single Responsibility.
- **State vs Strategy:** same structure. In State, the states switch themselves. In Strategy, the client picks the algorithm.
- **Seen in:** order lifecycles, approval workflows, TCP connections, Spring Statemachine.

## The 30-second answer

> "The State pattern lets an object change its behavior when its state changes, without big if-else blocks. In my repo, a document moves from Draft to Review to Approved. `DocumentContext` holds a current `DocumentState` object and delegates `next()` and `prev()` to it. Each state class knows its own rules. `DraftState.next()` moves to Review, `ApprovedState.next()` says it's already approved, and so on. The states themselves call `context.setState()` to move on. To add a Rejected state, I add one class and update the states that can lead to it. I don't touch a giant switch statement."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and the transition diagram from the README.

"Think about a traffic light, an order on Amazon, or a document waiting for approval. Each one has states, and what it does depends on which state it's in. The State pattern is a clean way to code that. We'll build a document approval workflow: Draft, Review, Approved."

### 2. The problem

**Show:** a short `switch (status)` snippet inside `next()` and inside `prev()`.

"The first approach most of us write is a `status` field and a `switch`. In `next()`, if the status is DRAFT, set it to REVIEW. If REVIEW, set it to APPROVED. If APPROVED, print 'already approved'. Then `prev()` has another `switch`, and `printStatus()` has a third.

Now the business adds a Rejected state. You have to find every `switch` and add a case. Miss one and you have a bug. And if you want to know everything about how 'Review' behaves, you have to read every method, because Review's rules are scattered."

### 3. The idea

"The State pattern turns this inside out. Instead of one class with a `switch` per method, we make one class *per state*. Each state class implements the same interface and contains the rules for that state only. The main object, called the *context*, holds a reference to its current state object and passes every call to it. When the state changes, the context swaps that object, and from then on it behaves differently. That's why the GoF book says the object appears to change its class."

### 4. Code walkthrough

**Show:** `DocumentState.java`.

"The *state interface*, `DocumentState`, has three methods: `next`, `prev` and `printStatus`. Notice that `next` and `prev` receive the `DocumentContext`. That lets a state tell the context to move to a different state."

**Show:** `DocumentContext.java`.

"The *context*, `DocumentContext`, has one field: the current state. It starts as `DraftState`. Its methods, `nextState`, `prevState` and `printStatus`, contain no logic at all. They just delegate to whatever the current state is. And `setState` lets a state replace itself."

**Show:** `DraftState.java`, `ReviewState.java`, `ApprovedState.java`.

"Now the three *concrete states*. `DraftState.next()` sets the context to a new `ReviewState`. `DraftState.prev()` can't go back, so it prints 'Draft is the initial state.'

`ReviewState` can go both ways: `next` moves to Approved, and `prev` goes back to Draft.

`ApprovedState.next()` prints 'Document is already approved', and its `prev` sends the document back to Review.

Each class reads like a small rulebook for one state. All the transitions are in the states, and the context doesn't know the workflow at all."

**Show:** `StatePatternDemo.java`, then run it.

"The demo creates a document and prints its status: Draft. Then `nextState`: under Review. `nextState` again: Approved. Then `prevState`: back to Review. The client only ever talked to the context. It never set a state directly, so it couldn't skip a step, for example by jumping from Draft straight to Approved."

### 5. Adding a new state

"Here's the real test of the design. Suppose a reviewer can reject a document. I'd add a `RejectedState` class with its own rules. Maybe `prev` sends it back to Draft for editing, and `next` does nothing. Then I'd add a `reject()` operation to the interface, which only `ReviewState` implements as a real transition. Existing classes change only where the new state is actually reachable."

### 6. State vs Strategy

"Interviewers love this question, because the two patterns have the same class diagram: a context holding an interface with several implementations. The difference is *who decides* and *whether the implementations know about each other*.

In Strategy, the *client* picks an algorithm, like paying by card or PayPal, and the strategies are independent. In State, the *states themselves* trigger transitions. `DraftState` knows that Review comes next. The state changes as a result of the object's own behavior, not because the client swapped it."

### 7. Trade-offs

"The benefits: no repeated conditionals, each state's rules in one class, and new states added by adding classes. The costs: more classes, and the transitions are spread across those classes, so it can be harder to see the whole workflow at a glance. That's why I keep a transition table or diagram in the README. For two or three simple states, an `enum` with a `switch` is usually clearer."

### 8. Wrap-up

"To summarize: one class per state, a context that delegates to the current state, and states that decide where to go next. Use it when an object's behavior depends on its state and the conditionals start repeating."

## Follow-up questions

**Q: State or Strategy?**
A: Same structure, different intent. In Strategy, the client chooses an algorithm, and the strategies don't know each other. In State, the states change the context's state themselves as part of their behavior, and they know which state comes next.

**Q: Who should own the transitions, the context or the states?**
A: Both work. In this repo the states own them, so each state is self-contained, but states then know about each other. If the context owns them, for example with a transition table, the workflow is visible in one place, but the context gets bigger. Pick based on whether you want the rules grouped per state or in one place.

**Q: Each transition creates a new state object. Is that a problem?**
A: These states have no fields, so one shared instance of each would work, for example as `static final` constants or as an `enum` that implements `DocumentState`. Creating new objects is fine for a demo but wasteful at scale.

**Q: Could you implement this with an enum?**
A: Yes. Each enum constant can override `next` and `prev`. That's compact and gives you shared instances for free. It works well when states have no per-instance data.

**Q: How would you persist the state in a database?**
A: Store a simple status code, such as `"REVIEW"`, in the database, not the state object. When loading the document, map the code back to the matching state object. An enum makes that mapping straightforward.

**Q: How would you handle invalid actions, such as `next()` on Approved?**
A: The demo prints a message. In production, I'd usually throw a specific exception, like `IllegalStateException`, so the caller knows the action was rejected, and return a clear error to the user.

## Often confused with

| Pattern | Difference |
|---|---|
| Strategy | Client chooses the algorithm. Strategies are independent and don't switch themselves. |
| Command | Wraps a *request* as an object (for undo, queues, logging), not a *state*. |
| Enum + `switch` | Fine for a few simple states. Becomes hard to maintain as states and operations grow. |
