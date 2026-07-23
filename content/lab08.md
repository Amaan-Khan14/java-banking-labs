# Lab 08 — Transaction Analysis (Predicate + Function + Consumer)

This lab introduces Java's **built-in functional interfaces** from `java.util.function`. You will use `Predicate` to flag suspicious transactions, `Function` to categorise them, and `Consumer` to process them — all with lambdas.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/domain/Transaction.java \
  src/main/java/com/banking/labs/lambdas/Lab08_TransactionAnalysis.java

# Run the application
java -cp out com.banking.labs.lambdas.Lab08_TransactionAnalysis

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab08_TransactionAnalysis_Test.java
java -cp out com.banking.tests.Lab08_TransactionAnalysis_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.lambdas.Lab08_TransactionAnalysis"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab08_TransactionAnalysis_Test"
```

---

## 1. Project Overview

A bank's compliance team needs to:
1. **Print** all transactions for record-keeping (`Consumer`)
2. **Filter** transactions above a threshold for manual review (`Predicate`)
3. **Categorise** each transaction as LARGE/MEDIUM/SMALL for reporting (`Function`)

Java's `java.util.function` package provides standard functional interfaces for exactly these patterns — no need to define your own.

### Expected Output

```
=== Transaction Analysis ===
--- All Transactions (Consumer + forEach) ---
TXN-001 | ACC-001 | DEPOSIT    | 1500.00
TXN-002 | ACC-001 | WITHDRAWAL | 200.00
TXN-003 | ACC-002 | DEPOSIT    | 800.00
TXN-004 | ACC-001 | DEPOSIT    | 5000.00
TXN-005 | ACC-002 | WITHDRAWAL | 300.00
--- Suspicious Transactions (Predicate: amount > 1000) ---
[FLAGGED] TXN-001 | 1500.00
[FLAGGED] TXN-004 | 5000.00
--- Category Mapping (Function) ---
TXN-001 → LARGE DEPOSIT
TXN-002 → SMALL WITHDRAWAL
TXN-003 → MEDIUM DEPOSIT
TXN-004 → LARGE DEPOSIT
TXN-005 → SMALL WITHDRAWAL
```

### Concepts taught

- `Predicate<T>` — takes an input, returns `boolean` (filtering)
- `Function<T, R>` — takes an input, returns a different type (transformation)
- `Consumer<T>` — takes an input, returns nothing (side-effect)
- `Iterable.forEach()` with a `Consumer` lambda
- Combining multiple functional interfaces in one workflow

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    └── Transaction.java              ← (from Lab 05, complete)
└── lambdas/
     └── Lab08_TransactionAnalysis.java ← application (YOUR CODE)
```

### Architecture Diagram

```
┌──────────────────────────────────────────────────────────┐
│               Lab08_TransactionAnalysis                    │
│                                                           │
│  List<Transaction> transactions                          │
│                                                           │
│  ┌──────────────┐                                        │
│  │  Consumer     │  forEach(txn -> print(txn))            │
│  │  <Transaction>│  → prints every transaction            │
│  └──────────────┘                                        │
│                                                           │
│  ┌──────────────┐                                        │
│  │  Predicate    │  test(txn -> amount > 1000)            │
│  │  <Transaction>│  → returns true/false                  │
│  └──────────────┘                                        │
│                                                           │
│  ┌──────────────┐                                        │
│  │  Function     │  apply(txn -> "LARGE DEPOSIT")         │
│  │<Transaction,  │  → transforms txn → String             │
│  │    String>    │                                        │
│  └──────────────┘                                        │
└──────────────────────────────────────────────────────────┘
```

---

## 3. Full Code Explanation

### Java's Built-in Functional Interfaces

Instead of defining your own interfaces (like `FeeRule` in Lab 07), Java provides standard ones:

| Interface | Method | Takes | Returns | Use Case |
|-----------|--------|-------|---------|----------|
| `Predicate<T>` | `test(T)` | input | `boolean` | Filtering / matching |
| `Function<T, R>` | `apply(T)` | input | result `R` | Transformation |
| `Consumer<T>` | `accept(T)` | input | `void` | Side-effect (print, log) |
| `Supplier<T>` | `get()` | nothing | `T` | Lazy creation |

These are in `java.util.function` and are the backbone of the Java Streams API.

---

### Consumer — "consume and act"

```java
import java.util.function.Consumer;

Consumer<Transaction> printer = txn ->
    System.out.printf("%s | %s | %-10s | %.2f%n",
        txn.getTxnId(), txn.getAccountNumber(),
        txn.getType(), txn.getAmount());

// Use with forEach — built into every List
transactions.forEach(printer);
```

`forEach()` takes a `Consumer` and calls `accept()` on each element. This replaces the traditional `for` loop with a more declarative style.

---

### Predicate — "test and filter"

```java
import java.util.function.Predicate;

Predicate<Transaction> isSuspicious = txn -> txn.getAmount() > 1000.00;

// Manual filter (without Streams)
for (Transaction txn : transactions) {
    if (isSuspicious.test(txn)) {
        System.out.println("[FLAGGED] " + txn.getTxnId());
    }
}
```

`test()` returns `true` or `false`. You use it in `if` conditions to decide whether to process an item.

---

### Function — "transform input to output"

```java
import java.util.function.Function;

Function<Transaction, String> categoriser = txn -> {
    double amt = txn.getAmount();
    String size;
    if (amt >= 1000) size = "LARGE";
    else if (amt >= 500) size = "MEDIUM";
    else size = "SMALL";
    return size + " " + txn.getType();
};

// Apply transformation
for (Transaction txn : transactions) {
    String category = categoriser.apply(txn);
    System.out.println(txn.getTxnId() + " → " + category);
}
```

`apply()` takes one type and returns another. Here, `Transaction → String`.

---

### Lab08_TransactionAnalysis.java — The Application

```java
package com.banking.labs.lambdas;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Lab08_TransactionAnalysis {

    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1500.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 800.00));
        transactions.add(new Transaction("TXN-004", "ACC-001", "DEPOSIT", 5000.00));
        transactions.add(new Transaction("TXN-005", "ACC-002", "WITHDRAWAL", 300.00));

        System.out.println("=== Transaction Analysis ===");

        // TODO 1: Create a Consumer<Transaction> that prints each transaction
        // Format: "TXN-001 | ACC-001 | DEPOSIT    | 1500.00"
        // Then call transactions.forEach(printer)
        // Header: "--- All Transactions (Consumer + forEach) ---"


        System.out.println("--- Suspicious Transactions (Predicate: amount > 1000) ---");

        // TODO 2: Create a Predicate<Transaction> called "isSuspicious"
        // It should return true if txn.getAmount() > 1000.00
        // Loop through transactions, test each one with isSuspicious.test(txn)
        // If true, print: "[FLAGGED] TXN-001 | 1500.00"


        System.out.println("--- Category Mapping (Function) ---");

        // TODO 3: Create a Function<Transaction, String> called "categoriser"
        // It should return:
        //   "LARGE " + type   if amount >= 1000
        //   "MEDIUM " + type  if amount >= 500
        //   "SMALL " + type   otherwise
        // Loop through transactions, apply categoriser, print:
        //   "TXN-001 → LARGE DEPOSIT"
    }
}
```

### Solution Walkthrough

**TODO 1 — Consumer + forEach:**

```java
System.out.println("--- All Transactions (Consumer + forEach) ---");

Consumer<Transaction> printer = txn ->
    System.out.printf("%s | %s | %-10s | %.2f%n",
        txn.getTxnId(), txn.getAccountNumber(),
        txn.getType(), txn.getAmount());

transactions.forEach(printer);
```

**TODO 2 — Predicate filtering:**

```java
Predicate<Transaction> isSuspicious = txn -> txn.getAmount() > 1000.00;

for (Transaction txn : transactions) {
    if (isSuspicious.test(txn)) {
        System.out.printf("[FLAGGED] %s | %.2f%n",
            txn.getTxnId(), txn.getAmount());
    }
}
```

**TODO 3 — Function transformation:**

```java
Function<Transaction, String> categoriser = txn -> {
    double amt = txn.getAmount();
    String size = amt >= 1000 ? "LARGE" : amt >= 500 ? "MEDIUM" : "SMALL";
    return size + " " + txn.getType();
};

for (Transaction txn : transactions) {
    String category = categoriser.apply(txn);
    System.out.println(txn.getTxnId() + " → " + category);
}
```

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create 5 transactions (amounts: 1500, 200, 800, 5000, 300)
    │
    ▼
─── Consumer: forEach ───
transactions.forEach(printer)
  → accept(TXN-001) → prints
  → accept(TXN-002) → prints
  → ... all 5 printed
    │
    ▼
─── Predicate: filter ───
TXN-001: test(1500.00 > 1000) → true  → FLAGGED
TXN-002: test(200.00 > 1000)  → false → skip
TXN-003: test(800.00 > 1000)  → false → skip
TXN-004: test(5000.00 > 1000) → true  → FLAGGED
TXN-005: test(300.00 > 1000)  → false → skip
    │
    ▼
─── Function: categorise ───
TXN-001: apply(1500) → 1500>=1000 → "LARGE DEPOSIT"
TXN-002: apply(200)  → 200<500    → "SMALL WITHDRAWAL"
TXN-003: apply(800)  → 800>=500   → "MEDIUM DEPOSIT"
TXN-004: apply(5000) → 5000>=1000 → "LARGE DEPOSIT"
TXN-005: apply(300)  → 300<500    → "SMALL WITHDRAWAL"
    │
    ▼
Program exits
```

---

## 5. Key Learning Points

- `Predicate<T>` tests a condition: `test()` returns `boolean` — use for filtering
- `Function<T, R>` transforms: `apply()` takes type `T`, returns type `R` — use for mapping
- `Consumer<T>` acts: `accept()` takes `T`, returns `void` — use for side effects like printing
- `Iterable.forEach(Consumer)` replaces the `for` loop with a declarative style
- These three interfaces are the foundation of the Streams API
- Each has a single abstract method — they are all functional interfaces usable with lambdas

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Calling `test()` on a `Function` | `Function` has `apply()`, not `test()` — `test()` belongs to `Predicate` |
| Using `Consumer` where you need a return value | `Consumer` returns `void` — use `Function` if you need output |
| Forgetting `import java.util.function.*` | These interfaces are not in `java.lang` — must be imported |
| Writing `txn -> { return ... }` without semicolons | Block lambdas (`{}`) need `;` after each statement and `return` |
| Mixing up `apply()` and `accept()` | `Function.apply()` returns a value; `Consumer.accept()` returns void |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `Predicate<Transaction>` | AML (Anti-Money Laundering) rule: flag transactions above threshold |
| `Function<Transaction, String>` | Transaction categoriser for regulatory reporting (STR/CTR) |
| `Consumer<Transaction>` | Audit logger that records every transaction to a compliance system |
| `forEach()` | Batch processor that applies an operation to every item in a collection |
| `java.util.function` | Standard API used across Spring, Hibernate, and all modern Java frameworks |

In production AML systems, dozens of `Predicate` rules are chained together: amount thresholds, frequency checks, geography flags, pattern matching. Each rule is a lambda that can be enabled/disabled without code changes.

---

## 8. Practice Exercises

### Warm-up

**Exercise 8.1**: Match each functional interface to its use case:
- (a) Filter transactions above 1000
- (b) Convert a transaction to a summary string
- (c) Log each transaction to a file

**Exercise 8.2**: What does `Consumer.accept()` return? Why can't you chain it like `Function`?

### Core

**Exercise 8.3**: Complete all 3 TODOs. Run the test to verify your output matches exactly.

**Exercise 8.4**: Create a second `Predicate` called `isWithdrawal` that tests if the type is "WITHDRAWAL". Loop and print only withdrawals. How many are there?

**Exercise 8.5**: Change the `isSuspicious` threshold from 1000 to 500. How many transactions are now flagged?

### Challenge

**Exercise 8.6**: Combine two predicates using `Predicate.and()`: create `isLargeDeposit` that checks both `amount > 1000` AND `type == "DEPOSIT"`. How many match?

**Exercise 8.7**: Create a `Function<Transaction, String>` called `riskAssessor` that returns "HIGH RISK" for amounts >= 5000, "MEDIUM RISK" for >= 1000, and "LOW RISK" otherwise. Print the risk for each transaction.

**Exercise 8.8**: Chain a `Function` and a `Consumer`: first categorise each transaction with the `categoriser`, then print the result. Use `Function.andThen()` to compose them. Hint: `categoriser.andThen(System.out::println)`.

### Bonus

**Exercise 8.9**: Research `BiFunction<T, U, R>`. How is it different from `Function`? Can you create a function that takes a `Transaction` AND a threshold `double`, and returns whether it's suspicious?

**Exercise 8.10**: Research the Streams API: `transactions.stream().filter(isSuspicious).forEach(printer)`. How does this replace the manual loop? What are the advantages?
