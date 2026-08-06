# Interview Prep — GoF Design Patterns Lab

Hands-on Spring Boot lab for technical interview prep. We evolve a single sample app from plain POJOs through all 23 Gang of Four patterns — one pattern per step, with code that shows **when it helps** and **when it hurts**.

## Sample domain: Coffee Shop

A small order system we can grow without changing the story:

| Concept   | Role                                      |
|-----------|-------------------------------------------|
| `Coffee`  | Drink with size, milk, extras              |
| `Order`   | Line items + total                         |
| `Customer`| Who placed the order                       |
| `Barista` | Prepares drinks (later: strategies, states) |

Starts as dumb data classes; patterns layer on as real pain appears (too many `if/else`, tight coupling, duplication).

## Project

```
gof-patterns-lab/   ← Spring Boot 4 + Java 17 + Web
```

```bash
cd gof-patterns-lab
./mvnw spring-boot:run
```

## Baseline (plain POJOs)

Branch **`pattern/00-baseline`** is Step 0 — domain POJOs, in-memory store, REST API, and intentional `if/else` pricing in `OrderService`. No GoF patterns yet.

Compare any pattern to it:

```bash
git diff pattern/00-baseline..pattern/01-factory-method
git diff pattern/00-baseline..pattern/14-command
# …or any pattern/NN-* branch
```

## Pattern roadmap (23 GoF)

Reference: [GeeksforGeeks — GoF Design Patterns](https://www.geeksforgeeks.org/system-design/gang-of-four-gof-design-patterns/)

### Creational (5)
| # | Pattern          | Coffee-shop hook                          | Status |
|---|------------------|-------------------------------------------|--------|
| 1 | Factory Method   | Subclasses pick `Espresso` vs `Latte`     | ✅ `pattern/01-factory-method` |
| 2 | Abstract Factory | Takeaway vs dine-in serving kits          | ✅ `pattern/02-abstract-factory` |
| 3 | Singleton        | One `OrderNumberGenerator`                | ✅ `pattern/03-singleton` |
| 4 | Prototype        | Clone a “usual” order                     | ✅ `pattern/04-prototype` |
| 5 | Builder          | Custom drink step-by-step                 | ✅ `pattern/05-builder` |

### Step 1 notes — Factory Method (simple factory form)

- **Before:** `OrderService.calculatePrice()` branched on drink name.
- **After:** `DrinkFactory` creates a concrete `Drink` subclass; each product owns its pricing. Order path stays dumb.
- **Useful when:** construction/pricing rules differ per type and you want them off the service.
- **Hurts when:** few stable types — a switch in the service may be enough; you still touch the factory when adding a drink.
- **Honest label:** this is the common “simple factory” shape. Full GoF Factory Method (one Creator subclass per product) is overkill here — the creators would just wrap `new`.
- **Interview line:** “I extract product types so each owns its rules; I only add Creator subclasses when instantiation itself varies in a meaningful way.”

### Step 2 notes — Abstract Factory

**Problem:** takeaway and dine-in need different but *matching* extras. A paper cup belongs with a stamp card; a ceramic mug belongs with table QR. Separate `if`s in `OrderService` make it easy to mix them.

**Solution:** one factory per style that creates the whole family.

```
ServingKitFactory          ← abstract factory (contract)
├── createCup()
└── createLoyaltyPerk()

TakeawayKitFactory         → paper + lid, stamp-card +1
DineInKitFactory           → ceramic no lid, table-qr +2
```

`OrderService` never `new`s products. It asks for a factory by `serviceStyle`, then uses what that factory returns — family stays consistent by construction.

| | Factory Method (`DrinkFactory`) | Abstract Factory (`ServingKitFactory`) |
|--|--|--|
| Creates | **one** product type (`Drink`) | **a family** (`Cup` + `LoyaltyPerk`) |
| Answers | “Which drink?” | “Which matching *set*?” |

- **Useful when:** products must stay consistent as a set (UI kits, cloud provider SDKs, service-mode extras).
- **Hurts when:** only one product type, or families don’t really exist — a single factory/switch is enough.
- **Interview line:** “Abstract Factory gives a consistent family for a variant so the client can’t mix families; skip it if you only need one product.”

### Step 3 notes — Singleton

- **Idea:** `OrderNumberGenerator.getInstance()` is the only sequence in the JVM; `InMemoryStore` uses it for new order ids.
- **Useful when:** one shared resource must exist (config cache, id sequence, connection broker) and you don’t have a DI container.
- **Hurts when:** hidden global state, painful tests, parallel suites sharing mutable sequence. Prefer Spring `@Component` (singleton scope) in real apps.
- **Interview line:** “Singleton guarantees one instance; in Spring the container already does that — hand-roll it only when you need a classic JVM-wide instance outside DI.”

### Step 4 notes — Prototype

**Problem:** “Order again” shouldn’t rebuild the order from scratch (look up coffees, re-price, re-pick kit). You already have a configured object.

**Solution:** the order *is* the prototype. `copyAsNew()` clones customer, items, total, cup/perk into a fresh `NEW` order with `id == null`; the store assigns a new singleton id.

```
existing Order (READY, id=1)
        │
        ▼ copyAsNew()
new Order (NEW, id=null, same items)
        │
        ▼ saveOrder()
persisted Order (NEW, id=101)
```

`POST /api/orders/{id}/reorder` → `getOrder` → `copyAsNew` → `saveOrder`.

- **Useful when:** templates / “order again” / costly setup where you want a variation of an existing object.
- **Hurts when:** deep object graphs with shared mutable refs (shallow copy bugs); a simple mapper is often clearer.
- **vs Factory:** Factory builds from parameters; Prototype copies an already-built example.
- **Interview line:** “Prototype clones a configured object instead of rebuilding it; use it for templates, not as a substitute for a constructor.”

### Step 5 notes — Builder

**Problem:** a custom drink has many optional knobs (size, milk, shots, syrup). A telescoping constructor (`new Custom(size, milk, shots, syrup, …)`) is unreadable.

**Solution:** `CustomDrinkBuilder` sets fields fluently, then `build()` computes price and returns an immutable `CustomDrink`.

```
new CustomDrinkBuilder()
  .size("large").milk("oat").shots(3).syrup(true)
  .build()  →  CustomDrink(price=18.00)
```

`POST /api/orders/custom` wires those steps from the JSON body.

- **Useful when:** many optional construction steps; you want a readable recipe.
- **Hurts when:** only 1–2 fields — a constructor/record is enough.
- **Interview line:** “Builder assembles a complex object step by step; skip it when a constructor is clearer.”

### Structural (7)
| # | Pattern   | Coffee-shop hook              | Status |
|---|-----------|-------------------------------|--------|
| 6 | Adapter     | Legacy POS → our `Order` API  | ✅ `pattern/06-adapter` |
| 7 | Bridge      | Drink abstraction vs brewer   | ✅ `pattern/07-bridge` |
| 8 | Composite   | Combo = drink + pastry tree   | ✅ `pattern/08-composite` |
| 9 | Decorator   | Extra shot / oat milk layers  | ✅ `pattern/09-decorator` |
| 10| Facade      | `CoffeeShopFacade.quickOrder()` | ✅ `pattern/10-facade` |
| 11| Flyweight   | Shared `Size` / `MilkType`    | ✅ `pattern/11-flyweight` |
| 12| Proxy       | Lazy-loaded menu              | ✅ `pattern/12-proxy` |

### Step 6 notes — Adapter

**Problem:** the old POS speaks `cust` / `skuQty` / `mode`. Our API wants `CreateOrderRequest`. We can’t change the POS.

**Solution:** `LegacyPosOrderAdapter` translates the foreign ticket into our DTO; `placeOrder` stays untouched.

```
LegacyPosTicket  →  LegacyPosOrderAdapter  →  CreateOrderRequest  →  placeOrder
```

- **Useful when:** incompatible third-party/legacy interface you don’t own.
- **Hurts when:** you own both sides — fix the DTO instead of keeping an adapter forever.
- **Interview line:** “Adapter translates an incompatible interface into one your code already uses; don’t keep it if you can fix the source.”

### Step 7 notes — Bridge

You have **two knobs** that shouldn’t be glued together:

1. **How it’s served** — hot or iced  
2. **How it’s made** — espresso machine or pour-over  

Without Bridge, every combo needs its own class (`HotEspresso`, `IcedPourOver`, …). Add another machine → class explosion.

**Bridge** = one object holds the other. `HotBeverage` / `IcedBeverage` hold a `Brewer`. Mix freely:

```
Iced + EspressoMachine  →  iced latte from espresso machine
Hot  + PourOver         →  hot mocha from pour-over
```

`POST /api/brew` with `serving` + `machine`.

- **Skip when:** only one machine forever — extra indirection for nothing.
- **vs Adapter:** Adapter fixes incompatible interfaces; Bridge splits one design so two axes evolve separately.
- **Interview line:** “Bridge decouples what you serve from how you brew so you don’t multiply subclasses.”

### Step 8 notes — Composite

**Simple idea:** a combo is just “stuff you can price” — same as a single item.

- `MenuItem` = one thing (leaf)
- `MenuCombo` = bag of `MenuComponent`s (can nest combos)
- Both expose `name()` + `price()` — client doesn’t care which

```
Power Pack
├── Breakfast Deal
│   ├── Latte 14.00
│   └── Croissant 8.00
└── Extra Espresso 8.50
→ 30.50
```

`GET /api/combos`, `POST /api/orders/combo`.

- **Useful when:** tree of parts (file system, UI widgets, meal combos).
- **Hurts when:** flat list only — no need for a tree API.
- **Interview line:** “Composite lets you treat a single item and a group of items the same way.”

### Step 9 notes — Decorator

**Simple idea:** wrap a drink in layers. Each layer adds description + cost; the core stays a `PricedDrink`.

```
Syrup( OatMilk( ExtraShot( SimpleCoffee ) ) )
→ "Coffee + shot + oat milk + syrup" = 14.50
```

`POST /api/orders/decorated` with `addons: ["shot","oat","syrup"]`.

- **Useful when:** optional extras stack in any order without subclass explosion.
- **Hurts when:** order of wrappers matters in confusing ways, or you need many queries into “what’s inside”.
- **vs Builder:** Builder constructs once; Decorator adds behavior around an existing object.
- **Interview line:** “Decorator stacks extras around an object without changing its class.”

### Step 10 notes — Facade

**Simple idea:** the customer doesn't care about DrinkFactory, ServingKitFactory, or the store — they just want a latte.

```
Client  →  CoffeeShopFacade.quickOrder(1, 2)  →  OrderSubsystem  →  factory + kits + store
```

`POST /api/orders/quick` with `{"customerId":1,"coffeeId":2}`.

- **Useful when:** a subsystem has many moving parts and you want one simple front door.
- **Hurts when:** the facade becomes a god object that knows everything — keep it thin.
- **Interview line:** “Facade gives clients one simple method over a messy subsystem; it doesn't add business rules.”

### Step 11 notes — Flyweight

**Simple idea:** share heavy *intrinsic* state across many drinks — not just the label.

**Honest caveat:** Java already dedupes string *literals* in the constant pool, and `String.intern()` can dedupe dynamic strings. If your flyweight only wraps a `String`, you're probably reinventing the wheel — use an `enum` or plain strings.

Here the flyweight is **`Size(name, surcharge)`** and **`MilkType(name, surcharge)`** — name *plus* pricing rule bundled once, not duplicated across every builder call:

```
1000 custom drinks  →  1 shared Size("medium", 0.00) object
                      →  not 1000 switch/if chains on "medium"
```

`DrinkAttributePool` caches those objects. `GET /api/flyweight/stats` shows how many distinct flyweights exist.

- **Useful when:** intrinsic state is heavier than a string (glyphs, textures, pricing rules, config blobs).
- **Hurts when:** it's just strings or enums — JVM/enum already handle that.
- **Interview line:** “Flyweight shares immutable intrinsic state; if it's only a string, Java's pool or an enum is enough.”

### Step 12 notes — Proxy

**Simple idea:** stand-in object with the same interface; client doesn't know (or care) if it's the real thing.

Here: `LazyCoffeeMenuProxy` implements `CoffeeMenu` but only hits `RealCoffeeMenu` (DB) on first `list()` call.

```
GET /menu/status  →  loaded: false   (app started, nobody opened menu yet)
GET /coffees      →  loads + caches
GET /menu/status  →  loaded: true, itemCount: 5
```

- **Useful when:** lazy init, access control, logging, remote calls — same interface as real object.
- **Hurts when:** no extra behavior needed — call the real object directly.
- **vs Decorator:** Decorator adds behavior; Proxy controls *access* to the real object.
- **Interview line:** “Proxy stands in for something expensive or protected and loads/acts only when needed.”

### Behavioral (11)
| # | Pattern              | Coffee-shop hook           | Status |
|---|----------------------|----------------------------|--------|
| 13| Chain of Responsibility | Discount rules chain    | ✅ `pattern/13-chain-of-responsibility` |
| 14| Command              | Undoable “add item”        | ✅ `pattern/14-command` |
| 15| Interpreter          | Mini “size+shots” grammar  | ✅ `pattern/15-interpreter` |
| 16| Iterator             | Walk order line items      | ✅ `pattern/16-iterator` |
| 17| Mediator             | Order hub vs barista/cash  | ✅ `pattern/17-mediator` |
| 18| Memento              | Undo order edits           | ✅ `pattern/18-memento` |
| 19| Observer             | Order status notifications | ✅ `pattern/19-observer` |
| 20| State                | Order: NEW → PAID → READY  | ✅ `pattern/20-state` |
| 21| Strategy             | Card / cash / wallet pay   | ✅ `pattern/21-strategy` |
| 22| Template Method      | Brew algorithm skeleton    | ✅ `pattern/22-template-method` |
| 23| Visitor              | Tax / nutrition on items   | ✅ `pattern/23-visitor` |

### Step 13 notes — Chain of Responsibility

**Problem:** discount rules grow (`if total > 25`, `if loyalty customer`, …) and every new promo edits the same method.

**Solution:** each rule is a handler; they link into a chain. `DiscountChain` walks the chain before saving an order.

```
Order subtotal  →  LargeOrder (10% if ≥25)  →  Loyalty (5% for customer #1)  →  final total
```

Example — Ana (customer #1), 30 RON order:
```
30.00  →  −10% large  →  27.00  →  −5% loyalty  →  25.65
order.discountApplied = "Large order 10%, Loyalty 5%"
```

- **Useful when:** several independent rules, optional handlers, or you want to add/remove promos without touching core checkout.
- **Hurts when:** one fixed rule — a plain `if` is clearer; long chains are hard to reason about and order-dependent.
- **vs Strategy:** Strategy picks *one* algorithm; chain lets *many* handlers each take a turn.
- **Interview line:** “Each handler decides whether to act and passes the request along — good for layered validation or discounts.”

### Step 14 notes — Command

**Problem:** the cashier adds items one by one and needs **undo** without scattering `add`/`remove` logic across the UI.

**Solution:** each “add item” is a `Command` object with `execute()` and `undo()`. `OrderCommandInvoker` runs commands and keeps an undo stack.

```
POST /orders/draft          →  start empty draft
POST /orders/draft/items    →  AddItemCommand.execute()
POST /orders/draft/undo     →  pop stack, command.undo()
POST /orders/draft/commit   →  persist final order
```

Example flow:
```
add Latte   →  total 14
add Mocha   →  total 30
undo        →  back to 14 (Mocha removed)
commit      →  saved order with 1 item
```

- **Useful when:** undo/redo, macro actions, queueing or logging operations, decoupling UI from domain logic.
- **Hurts when:** simple CRUD with no undo — extra classes for little gain.
- **vs Memento (next):** Command stores *how* to reverse an action; Memento snapshots *state*.
- **Interview line:** “Encapsulate an action as an object so you can execute, queue, log, or undo it.”

### Step 15 notes — Interpreter

**Problem:** cashiers type shorthand (`L2`, `medium+1`) and you need structured size/shots without a pile of `split`/`switch` in the controller.

**Solution:** `DrinkSpecInterpreter` parses a tiny grammar into a `DrinkSpec`, then the custom-drink builder builds the order.

```
"L2"        →  size=large, shots=2
"medium+1"  →  size=medium, shots=1
POST /orders/interpreted  { "spec": "L2", "customerId": 1, ... }
```

- **Useful when:** a small domain language users type repeatedly.
- **Hurts when:** JSON fields are enough — don’t invent a grammar for two parameters.
- **Interview line:** “Interpreter turns a mini-language into objects; skip it if a DTO already expresses the same data.”

### Step 16 notes — Iterator

**Problem:** receipt printing shouldn’t care how the order stores its list.

**Solution:** `OrderItemIterator` walks line items; `ReceiptPrinter` uses only `hasNext`/`next`.

```
GET /orders/{id}/receipt  →  text lines via iterator + total
```

- **Useful when:** custom traversal (skip, filter, nested structures) or hiding collection internals.
- **Hurts when:** a plain `for` over `List` is clearer — Java already has iterators.
- **Interview line:** “Iterator provides sequential access without exposing the underlying collection.”

### Step 17 notes — Mediator

**Problem:** cashier and barista shouldn’t call each other’s APIs — status chaos.

**Solution:** `OrderFloorMediator` is the hub; `CashierStation` / `BaristaStation` only talk to it.

```
Cashier.pay → Mediator.markPaid → PAID
Barista.prepare → Mediator → PREPARING
Barista.ready → Mediator → READY
```

- **Useful when:** many colleagues interact and you want one place for workflow rules.
- **Hurts when:** only two objects — direct calls are simpler; god-mediator risk.
- **Interview line:** “Mediator centralizes colleague communication so they stay loosely coupled.”

### Step 18 notes — Memento

**Problem:** Command undoes the *last action*; sometimes you need to restore a full draft *snapshot*.

**Solution:** `OrderMemento` captures items+total; caretaker stacks checkpoints before each edit.

```
POST /orders/memento-draft/items  →  save memento, then add
POST /orders/memento-draft/undo   →  restore previous snapshot
```

- **Useful when:** undo needs prior full state (editors, wizards), not reverse of one operation.
- **Hurts when:** Command undo is enough — mementos cost memory.
- **vs Command:** Command stores *how* to reverse; Memento stores *what* the state was.
- **Interview line:** “Memento snapshots state so you can restore without breaking encapsulation.”

### Step 19 notes — Observer

**Problem:** when status changes, customer SMS and kitchen board both need to know — without hard-wiring them into the state machine forever.

**Solution:** `OrderStatusPublisher` notifies `CustomerNotifier` and `KitchenDisplay`.

```
status NEW→PAID  →  observers fire
GET /notifications  →  drain event log
```

- **Useful when:** multiple listeners, open/closed for new subscribers.
- **Hurts when:** one caller — just invoke it; watch notification storms.
- **Interview line:** “Observer broadcasts state changes to interested listeners without tight coupling.”

### Step 20 notes — State

**Problem:** `if (status == NEW) … else if (PAID)` grows and invalid jumps slip through.

**Solution:** each status is an `OrderState` object; illegal transitions throw.

```
NEW → pay → PAID → prepare → PREPARING → ready → READY → complete → COMPLETED
POST /orders/{id}/advance  { "action": "prepare" }
```

- **Useful when:** behavior depends heavily on current status with clear allowed moves.
- **Hurts when:** two statuses and one transition — an enum + switch is enough.
- **Interview line:** “State puts per-status behavior in objects so transitions stay explicit and safe.”

### Step 21 notes — Strategy

**Problem:** card vs cash vs wallet payment logic shouldn’t live in one `if/else` forever.

**Solution:** `PaymentStrategy` implementations; `PaymentProcessor` picks by name.

```
POST /orders/{id}/pay  { "method": "CARD" }  →  note + NEW→PAID via State
```

- **Useful when:** interchangeable algorithms selected at runtime.
- **Hurts when:** one payment path — strategy classes are ceremony.
- **vs State:** Strategy picks *how* to do something; State is *where* you are in a lifecycle.
- **Interview line:** “Strategy swaps algorithms behind a common interface — pick one at runtime.”

### Step 22 notes — Template Method

**Problem:** espresso and filter brew share the same steps (grind → extract → finish) with different details.

**Solution:** abstract `BrewRecipe.brew()` is `final`; subclasses fill in the steps.

```
POST /brew/recipe  { "drinkName": "Latte", "style": "ESPRESSO" }
```

- **Useful when:** shared algorithm skeleton, varying steps (same class hierarchy).
- **Hurts when:** steps diverge totally — composition/Strategy fits better.
- **vs Strategy:** Template Method uses inheritance; Strategy uses composition.
- **Interview line:** “Template Method defines the skeleton in a base class; subclasses override the steps.”

### Step 23 notes — Visitor

**Problem:** tax and nutrition walks over menu items without stuffing both into every item class.

**Solution:** items `accept(visitor)`; `TaxVisitor` / `NutritionVisitor` accumulate results.

```
GET /analytics/menu
GET /analytics/orders/{id}
```

- **Useful when:** many unrelated operations over a stable object structure.
- **Hurts when:** the element hierarchy changes often — every visitor breaks; or you only have one operation.
- **Interview line:** “Visitor adds operations to a structure without changing the element classes.”

## How we work each pattern

1. **Before** — Show the smell (messy code in `baseline/` or a tagged commit).
2. **Pattern** — Minimal refactor; keep it interview-sized.
3. **After** — What improved (extensibility, SRP, testability).
4. **Downsides** — Indirection, overkill, testing cost, “pattern for pattern’s sake”.
5. **Interview line** — One sentence + when you’d skip it.

## Client tailoring

Each client/niche gets a branch or subfolder later (e.g. fintech → payment patterns first). The coffee shop stays the default teaching story.
