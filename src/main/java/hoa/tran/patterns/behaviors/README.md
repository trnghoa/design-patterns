# Behavioral Design Patterns in Java
1. Strategy pattern: Swap the way something is calculated without changing the code that uses it
2. Observer pattern: When one object changes, every object that subscribed to it is told automatically
3. Command pattern: Pack an action into an object, so it can be stored, logged, undone and redone
4. Memento pattern: Take a snapshot of an object's state so you can put it back later, without exposing what is inside
5. State pattern: An object changes what it does when its status changes, as if it became a different class
6. Iterator pattern: Walk through the items of a collection one by one, without knowing how the collection stores them

The diagrams below use [Mermaid](https://mermaid.js.org/syntax/classDiagram.html). They render on GitHub and in most Markdown previews.

How to read the arrows:

- `<|..` a class implements an interface
- `<|--` a class extends another class
- `o--` a class holds a reference to another class
- `..>` a class creates or uses another class

---

## 1. Strategy pattern

Code: [`strategy/`](strategy/)

```mermaid
classDiagram
    class PricingStrategy {
        <<interface>>
        +discountFor(product, quantity) BigDecimal
        +label() String
    }

    class RegularPrice {
        +discountFor(product, quantity) BigDecimal
    }

    class PercentageDiscount {
        -BigDecimal percent
        +discountFor(product, quantity) BigDecimal
    }

    class Voucher {
        -String code
        -BigDecimal amount
        -BigDecimal minimumSpend
        +discountFor(product, quantity) BigDecimal
    }

    class BuyXGetYFreePromotion {
        -int buy
        -int free
        +discountFor(product, quantity) BigDecimal
    }

    class Checkout {
        -PricingStrategy strategy
        +setStrategy(strategy)
        +total(product, quantity) BigDecimal
        +receipt(product, quantity) String
    }

    class Product {
        <<record>>
        +name() String
        +unitPrice() BigDecimal
    }

    PricingStrategy <|.. RegularPrice
    PricingStrategy <|.. PercentageDiscount
    PricingStrategy <|.. Voucher
    PricingStrategy <|.. BuyXGetYFreePromotion
    Checkout o-- PricingStrategy
    Checkout ..> Product : uses
```

**How it works**

Think of a cashier with a drawer of offer cards. The cashier always rings up the order the same way. The only thing that changes is which card the customer hands over: 10% off, a 20 EUR voucher, or "buy 3, get 1 free".

- `PricingStrategy` is the offer card. It answers one question: how much comes off this order?
- Each offer is its own small class:
  - `PercentageDiscount`: a share of the order, e.g. 10% of 60 EUR = 6 EUR off.
  - `Voucher`: a fixed amount, e.g. `WELCOME20` takes 20 EUR off, but only if the order is at least 50 EUR.
  - `BuyXGetYFreePromotion`: free units, e.g. buy 3 get 1 free makes 4 photos cost the same as 3.
  - `RegularPrice`: nothing off. It is the default, so `Checkout` never has to check for `null`.
- `Checkout` is the cashier. It holds one strategy and calls `discountFor()`. It has no `if` or `switch` on the kind of offer, and the strategy can be changed at any time with `setStrategy()`.
- `Checkout` also makes sure the discount is between zero and the order subtotal, so no strategy can make a total negative.
- To add a new offer, such as "free blue sky on orders over 100 EUR", you add one class that implements `PricingStrategy`. `Checkout` and the other offers do not change. `StrategyTest.newStrategyNeedsNoChangeToCheckout` shows this.

**When to use it:** there are several ways to do the same job (pricing, sorting, routing, retry rules), and you want to choose one at runtime instead of piling up `if/else` branches.

**Strategy vs Decorator:** the `structures/decorator` example also applies a discount. A decorator **wraps** an order, so you can stack several rules (discount, then tax, then shipping). A strategy **replaces** one step: the checkout uses exactly one pricing rule at a time. Use a decorator when rules add up, and a strategy when you pick one rule from several.

---

## 2. Observer pattern

Code: [`observer/`](observer/)

```mermaid
classDiagram
    class OrderObserver {
        <<interface>>
        +onStatusChanged(event)
    }

    class OrderTracker {
        -List~OrderObserver~ observers
        +subscribe(observer)
        +unsubscribe(observer)
        +updateStatus(orderId, customer, status)
    }

    class OrderEvent {
        <<record>>
        +orderId() String
        +customer() String
        +status() OrderStatus
    }

    class OrderStatus {
        <<enumeration>>
        RECEIVED
        IN_EDITING
        QUALITY_CHECK
        DELIVERED
    }

    class CustomerEmailNotifier {
        +onStatusChanged(event)
    }

    class InvoiceService {
        +onStatusChanged(event)
    }

    class ProductionDashboard {
        +onStatusChanged(event)
    }

    OrderObserver <|.. CustomerEmailNotifier
    OrderObserver <|.. InvoiceService
    OrderObserver <|.. ProductionDashboard
    OrderTracker o-- OrderObserver : notifies
    OrderTracker ..> OrderEvent : creates
    OrderEvent --> OrderStatus
```

**How it works**

Think of a newsletter. People who are interested sign up. When there is news, the publisher sends it to everyone on the list. The publisher doesn't need to know what each reader does with it, and readers can unsubscribe at any time.

- `OrderTracker` is the publisher (the "subject"). It keeps a list of observers and has `subscribe()` and `unsubscribe()`.
- When an order moves to a new status, `updateStatus()` creates an `OrderEvent` and sends it to every observer, in the order they subscribed.
- Each observer decides what to do with the event:
  - `CustomerEmailNotifier` emails the customer on every change.
  - `InvoiceService` ignores everything except `DELIVERED`, then creates an invoice.
  - `ProductionDashboard` keeps the latest status of each order.
  - The demo also subscribes a lambda that calls a client webhook on delivery. `OrderObserver` has one method, so a lambda works too.
- `OrderTracker` only knows the `OrderObserver` interface. To add something new, such as an SMS alert, you write one observer and subscribe it. The tracker does not change.
- The observer list is a `CopyOnWriteArrayList`, so an observer can unsubscribe itself while it is being notified. `ObserverTest.observerCanUnsubscribeWhileBeingNotified` checks this.

**When to use it:** one change has to trigger several unrelated reactions, and you don't want the code that makes the change to know about all of them.

**Watch out:**
- Observers run one after another in the same thread. A slow observer slows down every status update, and an observer that throws an exception stops the observers after it from being notified. Real systems often send events through a queue instead.
- An observer that is never unsubscribed stays in memory as long as the subject does.

**Where you see it:** Spring's `ApplicationEventPublisher` with `@EventListener`, and on AWS, EventBridge and SNS. Those are the same idea spread across services: HPP publishes "order complete" to EventBridge, and Auto-Job or E3 Order reacts without HPP calling them directly.

**Observer vs Strategy:** a strategy is **one** object that `Checkout` asks "how should I do this?". Observers are **many** objects that `OrderTracker` tells "this just happened". It does not wait for an answer from them.

---

## 3. Command pattern

Code: [`command/`](command/)

```mermaid
classDiagram
    class OrderCommand {
        <<interface>>
        +execute()
        +undo()
        +description() String
    }

    class ApplyAdjustmentCommand {
        <<abstract>>
        #Order order
        -Adjustment applied
        #amountToTakeOff()* BigDecimal
        +execute()
        +undo()
    }

    class ApplyDiscountCommand {
        -BigDecimal percent
        #amountToTakeOff() BigDecimal
    }

    class ApplyVoucherCommand {
        -String code
        -BigDecimal amount
        -BigDecimal minimumSpend
        +execute()
        #amountToTakeOff() BigDecimal
    }

    class ApplyPromotionCommand {
        -int buy
        -int free
        #amountToTakeOff() BigDecimal
    }

    class Order {
        -Product product
        -int quantity
        -List~Adjustment~ adjustments
        +subtotal() BigDecimal
        +total() BigDecimal
        ~addAdjustment(adjustment)
        ~removeAdjustment(adjustment)
    }

    class CheckoutSession {
        -Deque undoStack
        -Deque redoStack
        -List auditLog
        +apply(command)
        +undo() boolean
        +redo() boolean
    }

    OrderCommand <|.. ApplyAdjustmentCommand
    ApplyAdjustmentCommand <|-- ApplyDiscountCommand
    ApplyAdjustmentCommand <|-- ApplyVoucherCommand
    ApplyAdjustmentCommand <|-- ApplyPromotionCommand
    ApplyAdjustmentCommand o-- Order : changes
    CheckoutSession o-- OrderCommand : runs and stores
```

**How it works**

Think of a restaurant order slip. The waiter writes "1 soup, no onions" on a slip and hands it to the kitchen. The slip can wait in a queue, the kitchen can cook it later, and it can be crossed out if the guest changes their mind. The request has become a thing you can hold.

The pattern has four roles:

| Role | Class | What it does |
|---|---|---|
| Command | `OrderCommand` | `execute()`, `undo()`, `description()` |
| Concrete commands | `ApplyDiscountCommand`, `ApplyVoucherCommand`, `ApplyPromotionCommand` | Each one knows how much to take off |
| Receiver | `Order` | Holds the lines taken off. Knows how to add or remove a line, not what a voucher is |
| Invoker | `CheckoutSession` | Runs commands, keeps undo/redo stacks and an audit log. Doesn't know what any command does |

- The three commands share `ApplyAdjustmentCommand`. On `execute()` it asks the subclass how much to take off, adds that line to the order and remembers it. On `undo()` it removes that exact line.
- Commands **stack**. The demo applies all three to 8 photos: 120 EUR, minus 30 for the promotion (2 free), minus 20 for the voucher, minus 10% of the remaining 70 = 63 EUR.
- Order matters. The discount is taken from the total at the moment it runs, so "voucher then 10%" gives a different result from "10% then voucher".
- `undo()` removes the last command and `redo()` puts it back. Applying a new command clears the redo list, like in a text editor.
- A voucher below its minimum spend throws in `execute()`. `CheckoutSession` only records a command after it succeeds, so a refused voucher leaves no trace in the history.

**When to use it:** you need undo/redo, an audit trail of actions, or to queue, schedule or retry actions later.

**Where you see it:** a message on SQS is a command in serialised form, and HPP machine steps work the same way. A job request is created now and executed later by another service. Spring Batch steps and `Runnable` tasks given to an `ExecutorService` are also commands.

---

## Command vs Strategy

Both examples handle the same voucher, promotion and discount, so they are easy to compare.

| | Strategy (`strategy/`) | Command (`command/`) |
|---|---|---|
| Main question | **How** should this step be calculated? | **What** action should happen, and can I take it back? |
| What the object holds | Only a rule: "10% off", "buy 3 get 1" | A rule **plus** its target (`Order`) and what it changed (`applied`) |
| Who decides when it runs | `Checkout` calls it whenever it prices an order | `CheckoutSession` runs it once, when asked |
| How many at once | One at a time. `setStrategy()` replaces the previous one | Many. Each `apply()` adds one more line |
| Changes the order? | No. It only returns a number; `Checkout` does the rest | Yes. `execute()` adds a line to the `Order` |
| Undo / redo | Not needed. Pick a different strategy instead | Built in: `undo()` reverses exactly what `execute()` did |
| History / audit | None | `CheckoutSession.getAuditLog()` |
| Same input twice | Same answer every time | Result depends on what was applied before |

Same offers, different results:

```text
Strategy, 4 photos:  pick ONE offer        -> 60 EUR, 54 EUR (10%), 40 EUR (voucher) or 45 EUR (promotion)
Command,  8 photos:  promotion + voucher + 10%, step by step -> 120 -> 90 -> 70 -> 63 EUR, then undo -> 70 EUR
```

**How to choose:**

- Use **Strategy** when there are several ways to calculate one thing and you pick one, e.g. the pricing rule for a customer contract.
- Use **Command** when the user performs actions that must be remembered, undone or replayed, e.g. a customer adding and removing vouchers in a cart, with a record of what happened.

**They work well together.** A command can carry a strategy: an `ApplyOfferCommand(order, pricingStrategy)` would use the strategy to work out *how much* and the command to *apply it, log it and undo it*.
---

## 4. Memento pattern

Code: [`memento/`](memento/)

```mermaid
classDiagram
    class Editor {
        -String content
        +getContent() String
        +setContent(content)
        +type(text)
        +createState() EditorState
        +restore(state)
    }
    class EditorState {
        <<final>>
        -String content
        ~getContent() String
    }
    class History {
        -Editor editor
        -Deque~EditorState~ states
        +backup()
        +undo() boolean
        +size() int
    }
    Editor ..> EditorState : creates and reads
    History o-- EditorState : stores
    History o-- Editor : saves and restores
```

**How it works**

Think of saving a game. Before the hard level you press "save". The save file is a sealed box: you can keep it and load it later, but you don't edit what is inside. Only the game knows how to read it.

The pattern has three roles:

| Role | Class | What it does |
|---|---|---|
| Originator | `Editor` | Holds the real state. Creates a snapshot with `createState()` and puts one back with `restore()` |
| Memento | `EditorState` | The snapshot. Cannot be changed after it is created |
| Caretaker | `History` | Decides when to save and when to go back. Keeps the snapshots in a stack, never looks inside them |

- Before each change, the demo calls `history.backup()`. `History` asks the editor for a snapshot and pushes it on the stack.
- `history.undo()` pops the latest snapshot and hands it back to the editor. It returns `false` when there is nothing left, and the editor stays as it is.
- `EditorState` fields are `final`, so a snapshot stays exactly as it was. `MementoTest.snapshotIsNotAffectedByLaterEdits` checks this.
- `EditorState`'s constructor and `getContent()` are package-private. Code outside the `memento` package can hold a snapshot but cannot create one or read it. Inside the package Java can't hide it from `History`; making `EditorState` a nested class of `Editor` would close that gap.

**When to use it:** you need undo, a "reset to last saved", or a checkpoint you can roll back to, and the object's internals should stay private.

**Watch out:** each snapshot is a full copy of the state. For a large object (a big image, a long document) many snapshots use a lot of memory. Limit the history size, or store only what changed.

**Where you see it:** "Save draft" and Ctrl+Z in editors, database transactions that roll back to a savepoint, and Step Functions or Spring Batch checkpoints that let a job restart from the last saved step.

**Memento vs Command:** both give you undo, in different ways.

| | Command (`command/`) | Memento (`memento/`) |
|---|---|---|
| What is stored | The action, which knows how to reverse itself | A copy of the whole state before the change |
| How undo works | `undo()` runs the opposite of `execute()` | `restore()` puts the old copy back |
| Easy when | The reverse step is simple (remove the line you added) | The reverse step is hard, or changes are many and mixed |
| Memory | Small: one action at a time | Larger: one full copy per snapshot |

In the demo, replacing the whole text with `SOLD` is easy to undo with a memento. With a command you would have to remember the old text yourself, which is a memento inside a command. Many real editors combine them this way.

---

## 5. State pattern

Code: [`state/`](state/)

```mermaid
classDiagram
    class OrderState {
        <<interface>>
        +name() String
        +startEditing(order)
        +submitForReview(order)
        +approve(order)
        +reject(order, reason)
        +requestCorrection(order, reason)
        +cancel(order)
    }
    class PhotoOrder {
        -String id
        -OrderState state
        -int reworkCount
        -List~String~ history
        +startEditing()
        +submitForReview()
        +approve()
        +reject(reason)
        +requestCorrection(reason)
        +cancel()
        +status() String
        ~changeTo(next, note)
    }
    class ReceivedState
    class InEditingState
    class QualityCheckState
    class DeliveredState
    class CancelledState
    OrderState <|.. ReceivedState
    OrderState <|.. InEditingState
    OrderState <|.. QualityCheckState
    OrderState <|.. DeliveredState
    OrderState <|.. CancelledState
    PhotoOrder o-- OrderState : current state
```

The allowed moves:

```mermaid
stateDiagram-v2
    [*] --> RECEIVED
    RECEIVED --> IN_EDITING : startEditing
    RECEIVED --> CANCELLED : cancel
    IN_EDITING --> QUALITY_CHECK : submitForReview
    IN_EDITING --> CANCELLED : cancel
    QUALITY_CHECK --> DELIVERED : approve
    QUALITY_CHECK --> IN_EDITING : reject (rework +1)
    DELIVERED --> IN_EDITING : requestCorrection
    CANCELLED --> [*]
```

**How it works**

Think of a traffic light. The same button press, "next", does different things depending on the colour: green goes to yellow, yellow goes to red. Each colour knows its own next step, so the light itself doesn't need a big `if` on its colour.

- `PhotoOrder` is the context. Its methods (`approve()`, `cancel()`, ...) are the same whatever the status. Each one just hands the call to the current state object.
- `OrderState` is the state. Every action has a default that throws "Cannot approve an order that is RECEIVED". A state overrides only the actions it allows.
- Each status is its own small class, and it decides where the order goes next:
  - `ReceivedState`: can start editing or cancel.
  - `InEditingState`: can submit for review or cancel.
  - `QualityCheckState`: approve delivers; reject sends it back to editing and adds one rework. Cancel is refused because the work is almost done.
  - `DeliveredState`: only a correction request, which reopens editing.
  - `CancelledState`: final. It overrides nothing, so everything is refused.
- States move the order with `changeTo()`, which is package-private. Outside code can't jump an order straight to `DELIVERED`; it has to go through the allowed actions. Every move is written to the history.
- A refused action throws before anything changes, so the order and its history stay as they were. `StateTest.refusedActionExplainsWhyAndChangesNothing` checks this.
- To add a status, such as `ON_HOLD`, you add one class and change only the states that can move into or out of it. `PhotoOrder` doesn't change.

**When to use it:** an object has clear statuses, and what each action does depends on the status. The sign is the same `switch (status)` repeated in many methods.

**Watch out:** for 2 or 3 statuses with simple rules, an enum with a `switch` is easier to read. The pattern pays off when there are many statuses or the rules per status grow.

**Where you see it:** order and job lifecycles. HPP jobs and Retail Core orders move through statuses with rules about what is allowed in each. AWS Step Functions and Spring State Machine describe the same idea as configuration instead of classes.

**State vs Strategy:** the class diagrams look almost the same: a context holding one object behind an interface. The difference is who changes it.

| | Strategy (`strategy/`) | State (`state/`) |
|---|---|---|
| Who picks the object | The caller, with `setStrategy()` | The state objects themselves, with `changeTo()` |
| Do they know each other | No. Each strategy stands alone | Yes. Each state knows which states come next |
| What it models | Different ways to do one job | Different stages in an object's life |

**State vs Observer:** they fit together. The `observer/` example uses the same statuses. `OrderTracker` tells everyone that the status changed; the State pattern decides whether that change is allowed in the first place.

---

## 6. Iterator pattern

Code: [`iterator/`](iterator/)

```mermaid
classDiagram
    class Iterable~T~ {
        <<interface>>
        +iterator() Iterator~T~
    }
    class Iterator~T~ {
        <<interface>>
        +hasNext() boolean
        +next() T
    }
    class ListingCatalog {
        -Listing[] items
        -int size
        -int modCount
        +add(listing)
        +iterator() Iterator~Listing~
        +where(condition) Iterable~Listing~
        +pages(pageSize) Iterable~List~
    }
    class CatalogIterator {
        -int position
        -int expectedModCount
        +hasNext() boolean
        +next() Listing
    }
    class FilteringIterator~T~ {
        -Iterator~T~ source
        -Predicate~T~ condition
        +hasNext() boolean
        +next() T
    }
    class PageIterator~T~ {
        -Iterator~T~ source
        -int pageSize
        +hasNext() boolean
        +next() List~T~
    }
    Iterable <|.. ListingCatalog
    Iterator <|.. CatalogIterator
    Iterator <|.. FilteringIterator
    Iterator <|.. PageIterator
    ListingCatalog ..> CatalogIterator : creates
    CatalogIterator o-- ListingCatalog : reads
    FilteringIterator o-- Iterator : wraps
    PageIterator o-- Iterator : wraps
```

**How it works**

Think of a TV remote. You press "next channel" without knowing how the TV stores its channel list. The remote also remembers where you are, so you can stop and carry on later.

The pattern has two roles, and Java already has an interface for each:

| Role | Java interface | In this sample |
|---|---|---|
| Collection | `Iterable` | `ListingCatalog`. Hands out iterators |
| Iterator | `Iterator` | `CatalogIterator`, `FilteringIterator`, `PageIterator`. Each one walks the listings and remembers its position |

- `ListingCatalog` stores listings in a plain array that doubles in size when full. Nothing outside the package can see the array. Callers only get iterators, so the storage could change without touching any loop.
- Because the catalog implements `Iterable`, it works in a normal Java `for (Listing l : catalog)` loop. The compiler turns that loop into `hasNext()` and `next()` calls.
- The same catalog can be walked in different ways, and the loop looks the same each time:
  - `CatalogIterator`: every listing, in the order added.
  - `where(condition)`: only the matches, e.g. Copenhagen with 3 or more bedrooms. `FilteringIterator` skips the rest.
  - `pages(3)`: groups of 3, like a results page on a website. `PageIterator` collects them, and the last page may be shorter.
- `FilteringIterator` and `PageIterator` wrap any `Iterator`, not just the catalog's. That's the Decorator idea applied to iterators.
- Each iterator keeps its own position, so two loops over the same catalog don't disturb each other.
- `CatalogIterator` is fail-fast. If a listing is added during a loop, the next call throws `ConcurrentModificationException` instead of returning confusing results. `IteratorTest.addingDuringALoopIsDetected` checks this.
- `FilteringIterator.hasNext()` can only answer by looking ahead, so it finds the next match early and keeps it until `next()` is called. Calling `hasNext()` twice doesn't skip anything; `IteratorTest.hasNextCanBeCalledManyTimesWithoutSkipping` checks this.

**When to use it:** you have a collection with its own storage (a tree, a custom array, results fetched page by page from an API), and callers should be able to loop over it without knowing how it's stored. Also when you want several ways to walk the same data.

**Watch out:** in everyday Java you rarely write an iterator by hand. `List`, `Set` and `Map` already have them, and streams (`catalog.stream().filter(...)`) cover most filtering. Write your own when the storage is your own, or when items arrive lazily, one page at a time.

**Where you see it:** every Java collection and the for-each loop. `ResultSet.next()` in JDBC walks database rows. AWS SDK paginators (for example, listing S3 objects) hide the "fetch the next page" calls behind an iterator.

**Iterator vs Composite:** the `structures/composite` example builds a tree of departments and employees. An iterator is how you would walk that tree, depth-first or level by level, without the caller knowing it is a tree.
