# design-patterns

Small, runnable Java examples of the classic Gang of Four design patterns. Every pattern lives in its own package, uses a realistic scenario (property photos, floor plans, listings, orders), and comes with a `*Demo` class you can run plus a JUnit test.

Each category has a `Notes.md` with a one-line summary of every pattern, a Mermaid class diagram, and explanations of the code:

- [Creational patterns](src/main/java/hoa/tran/patterns/creations/Notes.md)
- [Structural patterns](src/main/java/hoa/tran/patterns/structures/Notes.md)
- [Behavioral patterns](src/main/java/hoa/tran/patterns/behaviors/Notes.md)

## Patterns

All packages are under `src/main/java/hoa/tran/patterns/`.

### Creational (`creations/`)

| Pattern | Package | Example | Demo |
|---|---|---|---|
| Builder | `builder/` | Configure picture and floor plan products step by step | `BuilderDemo` |
| Factory Method | `factory/` | A store lets each creator decide which product to make | `FactoryMethodDemo` |
| Singleton | `singleton/` | One shared, thread-safe price list | `SingletonDemo` |
| Prototype | `prototype/` | Copy and adjust registered photo-editing presets | `PrototypeDemo` |

### Structural (`structures/`)

| Pattern | Package | Example | Demo |
|---|---|---|---|
| Composite | `composite/` | Sum expenses over a company tree of employees and departments | `CompositeDemo` |
| Proxy | `proxy/` | Caching proxy in front of a slow remote image storage | `ProxyDemo` |
| Adapter | `adapter/` | Read US MLS records through the Danish listing interface | `AdapterDemo` |
| Decorator | `decorator/` | Add a volume discount by wrapping an order | `DecoratorDemo` |
| Facade | `facade/` | One `placeOrder` call over inventory, payment, shipping and notification | `FacadeDemo` |
| Flyweight | `flyweight/` | 10,000 map pins sharing a few pin styles | `FlyweightDemo` |

`structures/Notes.md` also compares **Proxy vs Decorator**.

### Behavioral (`behaviors/`)

| Pattern | Package | Example | Demo |
|---|---|---|---|
| Strategy | `strategy/` | Swap pricing (regular, percentage, voucher, buy X get Y) at checkout | `StrategyDemo` |
| Observer | `observer/` | Email, invoice and dashboard observers follow order status changes | `ObserverDemo` |
| Command | `command/` | Stack, undo and redo discounts, vouchers and promotions on an order | `CommandDemo` |
| Memento | `momento/` | Snapshot and undo a property description editor | `MomentoDemo` |
| State | `state/` | A photo order moves through received, editing, quality check, delivered and cancelled | `StateDemo` |
| Iterator | `iterator/` | Walk a listing catalog in full, filtered, or page by page | `IteratorDemo` |

`behaviors/Notes.md` also compares **Command vs Strategy**, which use the same pricing scenario.

## Requirements

- JDK 26 (the Gradle toolchain is set to Java 26; the foojay resolver downloads it if it is not installed)
- The Gradle wrapper is included (Gradle 9.9), so no local Gradle install is needed

Libraries: [Lombok](https://projectlombok.org/) 1.18.48 (compile time only) and JUnit Jupiter 6.0.1, declared in `gradle/libs.versions.toml`.

## Build and test

```bash
./gradlew build
```

```bash
./gradlew test
```

There is one test class per pattern under `src/test/java/hoa/tran/patterns/`, in the same package as the code it tests.

## Run a demo

Every `*Demo` class has its own `main` method. The easiest way is to run it from your IDE. From the command line, compile first and then start the demo with `java`:

```bash
./gradlew classes
```

```bash
java -cp build/classes/java/main hoa.tran.patterns.creations.singleton.SingletonDemo
```

Replace the class name with any other demo, for example `hoa.tran.patterns.behaviors.state.StateDemo`.

`./gradlew run` starts the default `Main` class, which is only a placeholder.

## Project layout

```
src/main/java/
├── Main.java                     placeholder entry point for ./gradlew run
├── LRUCache.java                 extra: LRU cache on LinkedHashMap
├── SlidingWindowRateLimiter.java extra: per-user sliding window rate limiter
└── hoa/tran/patterns/
    ├── creations/                builder, factory, prototype, singleton
    ├── structures/               adapter, composite, decorator, facade, flyweight, proxy
    └── behaviors/                command, iterator, momento, observer, state, strategy
src/test/java/hoa/tran/patterns/  one test per pattern
```

`LRUCache` and `SlidingWindowRateLimiter` are standalone exercises, not part of the pattern catalog.

## Conventions

New Java files start with the file header and Javadoc block described in `.kiro/steering/java-file-header.md`.
