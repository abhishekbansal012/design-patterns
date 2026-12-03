# Composite: Interview and Video Guide

Reference notes are in [README.md](README.md). This file is meant to be spoken. Use **Quick revision** as on-screen bullets or last-minute notes, and **Detailed explanation** as the script.

## Quick revision

- **One line:** Composite builds tree structures where a single item and a group of items share one interface.
- **Category:** Structural.
- **Use only for trees:** part-whole hierarchies.
- **Roles:** Component (`CatalogComponent`), Leaf (`Product`), Composite (`Category`), Client (`ECommerceCompositeDemo`).
- **How it works:** the composite does its own part, then calls the same method on each child. Recursion handles any depth.
- **Key line in the repo:** `List<CatalogComponent> components`. The list holds the interface, so it can contain products and categories.
- **Benefit:** no `instanceof` checks. The client calls one method on the root.
- **Design choice:** child methods only on the composite (type-safe, used here) or on the interface (transparent).
- **Seen in:** file systems, Swing `Container`, DOM `Node`, org charts, menus.
- **Natural extension:** `getPrice()`, where a category returns the sum of its children.

## The 30-second answer

> "Composite lets you treat a single object and a group of objects the same way, which is perfect for trees. In my repo, an e-commerce catalog has categories that contain products and other categories. Both `Product` and `Category` implement `CatalogComponent`, which has a `showDetails()` method. A product prints itself. A category prints its name, then calls `showDetails()` on each child, and the child might be another category. So one call on the root prints the whole catalog, however deep it is, and the client never checks whether something is a product or a category."

## Detailed explanation (video script)

### 1. Introduction

**Show:** the title and the catalog tree diagram from the README.

"Open any shopping site and you'll see a menu like Electronics, then Laptops, then a list of products. That's a tree. The Composite pattern is the standard way to model trees in object-oriented code, and once you see it you'll notice it everywhere: folders and files, UI layouts, org charts."

### 2. The problem

"We have a main catalog. Inside it are categories, Electronics and Clothing. Inside those are products, and real catalogs also have sub-categories inside categories.

Suppose we want to print the whole catalog. Without a pattern, the printing code would loop over the catalog, check whether each item is a category or a product, and if it's a category, loop over *its* items and check again. Every new level means more nested loops and more `instanceof` checks. The client has to understand the whole shape of the tree."

### 3. The idea

"Composite fixes this with one idea: give the single item and the group *the same interface*. A product knows how to show itself. A category knows how to show itself too, by printing its name and then asking each of its children to show themselves. The client just says 'show yourself' to the root. Whether something is a leaf or a branch is handled inside the objects, not by the caller."

### 4. Code walkthrough

**Show:** `CatalogComponent.java`.

"The *component* is `CatalogComponent`, an interface with one method, `showDetails()`. Everything in the tree implements it."

**Show:** `Product.java`.

"`Product` is the *leaf*. It has a name and a price, and `showDetails()` just prints them. It has no children."

**Show:** `Category.java`.

"`Category` is the *composite*. It has a name and a `List<CatalogComponent>`. Look at the type: it's a list of the *interface*, not a list of products. That one choice is what makes the pattern work, because a category can hold products *and* other categories.

It has `add` and `remove` for managing children. And here's `showDetails()`: it prints 'Category:' and its name, then loops over its children and calls `showDetails()` on each. If a child is a product, it prints itself. If a child is another category, the same logic repeats one level down. That's recursion, and it works for any depth without any extra code."

**Show:** `ECommerceCompositeDemo.java`, then run it.

"In the demo we build the tree from the bottom up. We create the laptop and phone and put them in Electronics. We create jeans and a T-shirt and put them in Clothing. Then we put both categories into Main Catalog. Finally, a single line, `mainCatalog.showDetails()`, prints the entire tree."

### 5. Extending the example: total price

**Show:** a short snippet that adds `double getPrice()` to the interface.

"Here's where Composite shines, and a great extension to mention in an interview. Suppose we want the total value of a category. Add `getPrice()` to `CatalogComponent`. `Product` returns its price. `Category` returns the sum of `getPrice()` over its children. Now `mainCatalog.getPrice()` returns 2070, the total of everything in the catalog. `electronics.getPrice()` returns 2000. Each class gets one small method, and the recursion does the rest."

### 6. A design decision: where do `add` and `remove` go?

"In this repo, `add` and `remove` exist only on `Category`. That's the *type-safe* version: the compiler won't let you add a child to a product. The other option is the *transparent* version, which puts `add` and `remove` on the interface so every node looks the same, and products throw an exception if you call them. The Gang of Four book discusses both. I prefer the type-safe version, because errors appear at compile time."

### 7. Where you've seen it

"Your file system is the classic example. A folder contains files and other folders, and you can ask either one for its size. In Java Swing, a `JPanel` is a `Container`, which is itself a `Component` and holds other components. HTML is a tree too: a `div` can hold text or other `div`s."

### 8. Wrap-up

"To summarize: one interface for leaves and containers, containers that pass calls down to their children, and a client that calls one method on the root. Use it whenever your data is a tree, and avoid it when the data is flat."

## Follow-up questions

**Q: How would you calculate the total price of a category?**
A: Add `double getPrice()` to `CatalogComponent`. `Product` returns its own price. `Category` returns the sum of its children's `getPrice()`. For the demo data, the main catalog totals 2070 and Electronics totals 2000.

**Q: Type-safe or transparent child management?**
A: Type-safe puts `add`/`remove` only on the composite, so misuse fails to compile, but clients need the concrete type to build the tree. Transparent puts them on the component, so every node looks the same, but leaves must throw at runtime. I prefer type-safe unless clients truly need to treat every node identically.

**Q: What happens with very deep trees?**
A: Each level adds a stack frame, so an extremely deep tree could cause a `StackOverflowError`. Real catalogs and UI trees are shallow, so it rarely matters. For very deep data, an iterative traversal with an explicit stack avoids the problem.

**Q: How do you stop a category from being added to itself, or creating a cycle?**
A: The current code doesn't. `add` could reject `this`, and for full safety, walk up a parent reference or search the subtree before adding. Otherwise a cycle turns `showDetails()` into infinite recursion.

**Q: Which other patterns combine well with Composite?**
A: Iterator, to walk the tree. Visitor, to add new operations like "export to CSV" without changing every node class. Decorator, which also wraps components behind the same interface.

**Q: How is Composite different from Decorator?**
A: Both rely on recursion through a shared interface. A composite has *many* children and combines their results. A decorator wraps exactly *one* object to add behavior to it.

## Often confused with

| Pattern | Difference |
|---|---|
| Decorator | Wraps one object to add behavior. Composite holds many children to form a tree. |
| Chain of Responsibility | Passes a request along a line of handlers until one handles it. Composite passes a call to *all* children. |
| Iterator | Walks over a structure. Often used *with* Composite, not instead of it. |
