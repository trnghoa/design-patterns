# Design Patterns in Java: Gang of Four (GoF) examples

Runnable Java examples of 16 classic **Gang of Four (GoF) design patterns**: creational, structural and behavioral. Each pattern lives in its own package and uses a realistic scenario, such as property photos, floor plans, real estate listings and orders, instead of abstract `Foo` and `Bar` classes. Every pattern comes with a UML class diagram (Mermaid), a `*Demo` class you can run, and a JUnit test.

```mermaid
mindmap
  root((GoF design patterns))
    Creational
      Builder
      Factory Method
      Singleton
      Prototype
    Structural
      Composite
      Proxy
      Adapter
      Decorator
      Facade
      Flyweight
    Behavioral
      Strategy
      Observer
      Command
      Memento
      State
      Iterator
```

Each category folder has its own README with a one-line summary of every pattern, a class diagram, and an explanation of the code:

- [Creational design patterns](src/main/java/hoa/tran/patterns/creations/)
- [Structural design patterns](src/main/java/hoa/tran/patterns/structures/)
- [Behavioral design patterns](src/main/java/hoa/tran/patterns/behaviors/)

## Patterns

All packages are under `src/main/java/hoa/tran/patterns/`.

### Creational patterns

| Pattern | Package | Example | Demo |
|---|---|---|---|
| Builder | [`builder/`](src/main/java/hoa/tran/patterns/creations/builder/) | Configure picture and floor plan products step by step | `BuilderDemo` |
| Factory Method | [`factory/`](src/main/java/hoa/tran/patterns/creations/factory/) | A store lets each creator decide which product to make | `FactoryMethodDemo` |
| Singleton | [`singleton/`](src/main/java/hoa/tran/patterns/creations/singleton/) | One shared, thread-safe price list | `SingletonDemo` |
| Prototype | [`prototype/`](src/main/java/hoa/tran/patterns/creations/prototype/) | Copy and adjust registered photo-editing presets | `PrototypeDemo` |

### Structural patterns

| Pattern | Package | Example | Demo |
|---|---|---|---|
| Composite | [`composite/`](src/main/java/hoa/tran/patterns/structures/composite/) | Sum expenses over a company tree of employees and departments | `CompositeDemo` |
| Proxy | [`proxy/`](src/main/java/hoa/tran/patterns/structures/proxy/) | Caching proxy in front of a slow remote image storage | `ProxyDemo` |
| Adapter | [`adapter/`](src/main/java/hoa/tran/patterns/structures/adapter/) | Read US MLS records through the Danish listing interface | `AdapterDemo` |
| Decorator | [`decorator/`](src/main/java/hoa/tran/patterns/structures/decorator/) | Add a volume discount by wrapping an order | `DecoratorDemo` |
| Facade | [`facade/`](src/main/java/hoa/tran/patterns/structures/facade/) | One `placeOrder` call over inventory, payment, shipping and notification | `FacadeDemo` |
| Flyweight | [`flyweight/`](src/main/java/hoa/tran/patterns/structures/flyweight/) | 10,000 map pins sharing a few pin styles | `FlyweightDemo` |

The structural README also compares **Proxy vs Decorator**.

### Behavioral patterns

| Pattern | Package | Example | Demo |
|---|---|---|---|
| Strategy | [`strategy/`](src/main/java/hoa/tran/patterns/behaviors/strategy/) | Swap pricing (regular, percentage, voucher, buy X get Y) at checkout | `StrategyDemo` |
| Observer | [`observer/`](src/main/java/hoa/tran/patterns/behaviors/observer/) | Email, invoice and dashboard observers follow order status changes | `ObserverDemo` |
| Command | [`command/`](src/main/java/hoa/tran/patterns/behaviors/command/) | Stack, undo and redo discounts, vouchers and promotions on an order | `CommandDemo` |
| Memento | [`memento/`](src/main/java/hoa/tran/patterns/behaviors/memento/) | Snapshot and undo a property description editor | `MementoDemo` |
| State | [`state/`](src/main/java/hoa/tran/patterns/behaviors/state/) | A photo order moves through received, editing, quality check, delivered and cancelled | `StateDemo` |
| Iterator | [`iterator/`](src/main/java/hoa/tran/patterns/behaviors/iterator/) | Walk a listing catalog in full, filtered, or page by page | `IteratorDemo` |

The behavioral README also compares **Command vs Strategy**, which use the same pricing scenario.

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
├── Main.java                       placeholder entry point for ./gradlew run
└── hoa/tran/
    ├── patterns/
    │   ├── creations/              builder, factory, prototype, singleton
    │   ├── structures/             adapter, composite, decorator, facade, flyweight, proxy
    │   └── behaviors/              command, iterator, memento, observer, state, strategy
    └── exercises/                  LRUCache, SlidingWindowRateLimiter
src/test/java/hoa/tran/patterns/    one test per pattern
```

`exercises/` holds standalone coding exercises that are not part of the pattern catalog.

## Conventions

New Java files start with the file header and Javadoc block described in `.kiro/steering/java-file-header.md`.

## License

[MIT](LICENSE)
