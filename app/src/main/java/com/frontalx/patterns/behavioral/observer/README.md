# Observer Behavioral Design Pattern
The Observer behavioral design pattern defines a one-to-many dependency between objects. When one object (the subject) changes state, all of its dependents (the observers) are notified and updated automatically.

## Key Concepts
### 1. Subject
Keeps a list of observers and provides methods to subscribe, unsubscribe, and notify them (`OrderSubject`).
### 2. Observer Interface
Defines the update method that every observer implements (`OrderObserver`).
### 3. Concrete Subject
Holds the state that observers care about and notifies them when it changes (`OrderTracker`).
### 4. Concrete Observers
React to updates in their own way (`EmailSubscriber`, `SMSSubscriber`, `WarehouseSubscriber`).

## How It Works
1. Observers subscribe to the subject.
2. When the subject's state changes, it calls `update()` on every subscribed observer.
3. The subject depends only on the observer interface, so new observers can be added without changing the subject.
4. Observers can unsubscribe at any time and stop receiving updates.

## Use cases
1. Order status notifications
   - When an order is shipped or cancelled, the customer gets an email and SMS, and the warehouse restocks cancelled items.
2. Stock price alerts
   - Traders subscribe to a stock and are alerted when its price changes.
3. Event listeners in UI frameworks
   - Buttons notify registered click listeners when pressed.
