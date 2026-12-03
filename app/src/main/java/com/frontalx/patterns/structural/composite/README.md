# Composite Pattern

**Category:** Structural | **Interview and video guide:** [INTERVIEW.md](INTERVIEW.md)

## Intent

Arrange objects in a tree and let client code treat a single item and a group of items the same way, through one common interface.

## Problem

A product catalog is a tree. The main catalog contains categories, categories contain products, and categories can contain sub-categories. If the code that displays the catalog has to check "is this a product or a category?" at every level, it fills up with `instanceof` checks and nested loops, and it breaks as soon as the tree gets one level deeper.

## Solution

Give products and categories the same interface. A product (a *leaf*) implements the operation itself. A category (a *composite*) implements it by doing its own part and then calling the same operation on each child. The client calls the operation on the root, and recursion takes care of the rest, whatever the depth.

Use this pattern only when your data really is a tree.

## Structure

| Role | Responsibility | In this repo |
|---|---|---|
| Component | Common interface for leaves and composites | `CatalogComponent` (`showDetails()`) |
| Leaf | An item with no children. Does the work itself. | `Product` |
| Composite | Holds children (leaves or other composites) and passes the call to each | `Category` (`add`, `remove`, `showDetails`) |
| Client | Builds the tree and calls the operation on the root | `ECommerceCompositeDemo` |

## Example in this repo

```
Main Catalog            (Category)
├── Electronics         (Category)
│   ├── Laptop          (Product, 1200)
│   └── Smartphone      (Product, 800)
└── Clothing            (Category)
    ├── Jeans           (Product, 50)
    └── T-Shirt         (Product, 20)
```

`Category` keeps a `List<CatalogComponent>`. Because the list holds the interface type, a category can contain products and other categories alike. `Category.showDetails()` prints its own name and then calls `showDetails()` on every child. One call on `Main Catalog` prints the whole tree.

## Run the demo

From the repository root:

```sh
./gradlew run -PmainClass=com.frontalx.patterns.structural.composite.ECommerceCompositeDemo
```

Expected output:

```
Category: Main Catalog
Category: Electronics
Product: Laptop | Price: $1200.0
Product: Smartphone | Price: $800.0
Category: Clothing
Product: Jeans | Price: $50.0
Product: T-Shirt | Price: $20.0
```

## Where to put `add` and `remove`

| Design | Where child methods live | Trade-off |
|---|---|---|
| Type-safe (used here) | Only on `Category` | The compiler stops you from adding a child to a `Product`, but the client must know it holds a `Category` to add children. |
| Transparent | On `CatalogComponent` | Every node looks identical to the client, but `Product.add()` has to throw `UnsupportedOperationException`. |

## When to use

- The data is naturally a part-whole hierarchy: catalogs and categories, file systems, organization charts, UI component trees, menus, bills of materials.
- Clients should ignore the difference between one item and a group of items.
- Operations such as display, total price or search must run over the whole tree.

## When not to use

- The structure is flat or has a fixed depth. A simple list or map is clearer.
- Leaves and composites have very different operations, so a shared interface would be forced.

## Real-world examples

- File systems: a directory contains files and other directories, and "size" works on both.
- Java Swing and AWT: `java.awt.Container` extends `Component` and holds other `Component`s.
- HTML and XML DOM trees: `org.w3c.dom.Node` represents both elements and the text inside them.
- Organization charts, where a manager has reports who may also be managers.
