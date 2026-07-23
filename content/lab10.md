# Lab 10 — Modern Java Refactor (Records + Switch + Text Blocks)

This lab shows how **modern Java features** (Java 16+) make code dramatically shorter and more readable. You will rewrite the `Transaction` class as a `record`, use `switch` expressions for categorisation, and generate formatted statements with text blocks.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/concurrency/Lab10_ModernRefactor.java

# Run the application
java -cp out com.banking.labs.concurrency.Lab10_ModernRefactor

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab10_ModernRefactor_Test.java
java -cp out com.banking.tests.Lab10_ModernRefactor_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.concurrency.Lab10_ModernRefactor"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab10_ModernRefactor_Test"
```

---

## 1. Project Overview

Throughout this course, you wrote a `Transaction` class with 4 fields, a constructor, and 4 getters — about 25 lines of boilerplate. Java 16 introduced **records**, which do all of that in **one line**.

This lab refactors previous code using three modern features:

| Feature | Added In | Replaces |
|---------|----------|----------|
| **Records** | Java 16 | Boilerplate data classes (constructor, getters, equals, hashCode, toString) |
| **Switch expressions** | Java 14 | Verbose switch-case statements with break |
| **Text blocks** | Java 15 | String concatenation with `\n` for multi-line text |

### Expected Output

```
=== Modern Java Refactor ===
--- Records (Java 16+) ---
TXN-001 | ACC-001 | DEPOSIT    | 1000.00
TXN-002 | ACC-001 | WITHDRAWAL | 200.00
TXN-003 | ACC-002 | DEPOSIT    | 500.00
Auto toString: TransactionRecord[txnId=TXN-001, accountNumber=ACC-001, type=DEPOSIT, amount=1000.0]
--- Switch Expression (Java 14+) ---
TXN-001 | DEPOSIT    -> CREDIT
TXN-002 | WITHDRAWAL -> DEBIT
TXN-003 | DEPOSIT    -> CREDIT
--- Text Blocks (Java 15+) ---
+------------------------------+
|     ACCOUNT STATEMENT        |
+------------------------------+
| Account : ACC-001            |
| Holder  : Alice              |
| Balance : 1300.00            |
+------------------------------+
| TXN-001  DEPOSIT     1000.00 |
| TXN-002  WITHDRAWAL   200.00 |
| TXN-003  DEPOSIT      500.00 |
+------------------------------+
```

### Concepts taught

- `record` — immutable data carrier with auto-generated methods
- Switch expressions with `->` arrow and `yield`
- Text blocks with `"""` for multi-line strings
- How modern Java reduces boilerplate while improving readability

---

## 2. Project Structure

```
com.banking.labs
└── concurrency/
     └── Lab10_ModernRefactor.java   ← application (YOUR CODE)
```

### Architecture Diagram

```
┌──────────────────────────────────────────────────────────┐
│                  Lab10_ModernRefactor                      │
│                                                           │
│  ┌────────────────────────────┐                           │
│  │ record TransactionRecord   │  ← 1 line = 25 lines old  │
│  │   (String txnId,           │     auto: constructor,    │
│  │    String accountNumber,   │     getters, equals,      │
│  │    String type,            │     hashCode, toString    │
│  │    double amount)          │                           │
│  └────────────────────────────┘                           │
│                                                           │
│  ┌────────────────────────────┐                           │
│  │ switch expression          │  ← concise, no break      │
│  │ case "DEPOSIT" -> "CREDIT" │     returns value         │
│  └────────────────────────────┘                           │
│                                                           │
│  ┌────────────────────────────┐                           │
│  │ text block                 │  ← multi-line string      │
│  │ """                        │     no \n concatenation   │
│  │   +------------------+     │                           │
│  │   | STATEMENT        |     │                           │
│  │   +------------------+     │                           │
│  │ """                        │                           │
│  └────────────────────────────┘                           │
└──────────────────────────────────────────────────────────┘
```

---

## 3. Full Code Explanation

### Records — The Old Way vs The New Way

**Before (Lab 05 — 25 lines):**

```java
public class Transaction {
    private String txnId;
    private String accountNumber;
    private String type;
    private double amount;

    public Transaction(String txnId, String accountNumber,
                       String type, double amount) {
        this.txnId = txnId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
    }

    public String getTxnId()         { return txnId; }
    public String getAccountNumber() { return accountNumber; }
    public String getType()          { return type; }
    public double getAmount()        { return amount; }
}
```

**After (Java 16 record — 1 line):**

```java
public record TransactionRecord(
    String txnId,
    String accountNumber,
    String type,
    double amount
) {}
```

That single line generates:
- A **canonical constructor** that assigns all fields
- **Accessor methods** (but named `txnId()`, not `getTxnId()`)
- `equals()` and `hashCode()` based on all fields
- `toString()` in the format `TransactionRecord[txnId=..., ...]`

#### Record rules

| Rule | Detail |
|------|--------|
| Immutable | Fields are implicitly `final` — cannot change after construction |
| Accessors | `record.amount()` — no `get` prefix, no parentheses for fields |
| Cannot extend | Records implicitly extend `java.lang.Record` — cannot extend other classes |
| Can implement | Records CAN implement interfaces |
| Compact constructor | You can add validation in a compact constructor |

#### Compact constructor (validation)

```java
public record TransactionRecord(String txnId, String accountNumber,
                                 String type, double amount) {
    // Compact constructor — runs before field assignment
    public TransactionRecord {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }
}
```

---

### Switch Expressions

**Before (traditional switch):**

```java
String direction;
switch (txn.getType()) {
    case "DEPOSIT":
        direction = "CREDIT";
        break;
    case "WITHDRAWAL":
        direction = "DEBIT";
        break;
    default:
        direction = "UNKNOWN";
        break;
}
```

**After (switch expression):**

```java
String direction = switch (txn.type()) {
    case "DEPOSIT" -> "CREDIT";
    case "WITHDRAWAL" -> "DEBIT";
    default -> "UNKNOWN";
};
```

| Feature | Old switch | New switch expression |
|---------|-----------|----------------------|
| Returns value | No (sets variable) | Yes (assign directly) |
| `break` needed | Yes (or fall-through) | No — arrow `->` prevents fall-through |
| Exhaustiveness | Optional | Required (must have `default` or all cases) |
| Multiple values | Separate cases | `case "A", "B" -> ...` |

---

### Text Blocks

**Before (concatenation nightmare):**

```java
String statement = "+------------------------------+\n" +
    "|     ACCOUNT STATEMENT        |\n" +
    "+------------------------------+\n" +
    "| Account : ACC-001            |\n";
```

**After (text block):**

```java
String statement = """
    +------------------------------+
    |     ACCOUNT STATEMENT        |
    +------------------------------+
    | Account : ACC-001            |
    """;
```

Text blocks:
- Start with `"""` followed by a newline
- End with `"""`
- Preserve formatting and newlines automatically
- The closing `"""` controls indentation (everything to the left is stripped)

#### Dynamic content with text blocks

```java
String line = "| %-8s %-11s %8.2f |".formatted(
    txn.txnId(), txn.type(), txn.amount());
```

`String.formatted()` (added in Java 15) works like `String.format()` but as an instance method on the string template.

---

### Lab10_ModernRefactor.java — The Application

```java
package com.banking.labs.concurrency;

import java.util.List;

// TODO 1: Define TransactionRecord as a record
// Fields: String txnId, String accountNumber, String type, double amount


public class Lab10_ModernRefactor {

    public static void main(String[] args) {

        // Create transactions using the record
        List<TransactionRecord> transactions = List.of(
            new TransactionRecord("TXN-001", "ACC-001", "DEPOSIT", 1000.00),
            new TransactionRecord("TXN-002", "ACC-001", "WITHDRAWAL", 200.00),
            new TransactionRecord("TXN-003", "ACC-002", "DEPOSIT", 500.00)
        );

        System.out.println("=== Modern Java Refactor ===");

        // TODO 2: Print records using accessor methods
        // Remember: records use txnId() not getTxnId()
        // Also print toString() of the first record
        // Header: "--- Records (Java 16+) ---"


        System.out.println("--- Switch Expression (Java 14+) ---");

        // TODO 3: Use a switch expression to categorise each transaction
        // DEPOSIT -> "CREDIT", WITHDRAWAL -> "DEBIT"
        // Print: "TXN-001 | DEPOSIT    -> CREDIT"


        System.out.println("--- Text Blocks (Java 15+) ---");

        // TODO 4: Build a formatted statement using a text block
        // Header and footer are static text block lines
        // Transaction lines are dynamic (use formatted() or printf)
        //
        // Expected:
        // +------------------------------+
        // |     ACCOUNT STATEMENT        |
        // +------------------------------+
        // | Account : ACC-001            |
        // | Holder  : Alice              |
        // | Balance : 1300.00            |
        // +------------------------------+
        // | TXN-001  DEPOSIT     1000.00 |
        // | TXN-002  WITHDRAWAL   200.00 |
        // | TXN-003  DEPOSIT      500.00 |
        // +------------------------------+
        //
        // Balance = 1000 - 200 + 500 = 1300.00 (ACC-001 transactions only)
    }
}
```

### Solution Walkthrough

**TODO 1 — Define the record:**

```java
public record TransactionRecord(
    String txnId,
    String accountNumber,
    String type,
    double amount
) {}
```

**TODO 2 — Print records:**

```java
System.out.println("--- Records (Java 16+) ---");
for (TransactionRecord txn : transactions) {
    System.out.printf("%s | %s | %-10s | %.2f%n",
        txn.txnId(), txn.accountNumber(), txn.type(), txn.amount());
}
System.out.println("Auto toString: " + transactions.get(0));
```

**TODO 3 — Switch expression:**

```java
for (TransactionRecord txn : transactions) {
    String direction = switch (txn.type()) {
        case "DEPOSIT" -> "CREDIT";
        case "WITHDRAWAL" -> "DEBIT";
        default -> "UNKNOWN";
    };
    System.out.printf("%s | %-10s -> %s%n", txn.txnId(), txn.type(), direction);
}
```

**TODO 4 — Text block statement:**

```java
String header = """
    +------------------------------+
    |     ACCOUNT STATEMENT        |
    +------------------------------+
    | Account : ACC-001            |
    | Holder  : Alice              |
    | Balance : 1300.00            |
    +------------------------------+""";

System.out.println(header);

for (TransactionRecord txn : transactions) {
    if (txn.accountNumber().equals("ACC-001")) {
        System.out.printf("| %-8s %-11s %8.2f |%n",
            txn.txnId(), txn.type(), txn.amount());
    }
}

System.out.println("+------------------------------+");
```

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create 3 TransactionRecord objects (immutable)
    │
    ▼
─── Records demo ───
Print each using accessors (txnId(), type(), amount())
Print auto-generated toString()
    │
    ▼
─── Switch expression ───
TXN-001: switch("DEPOSIT") → "CREDIT"
TXN-002: switch("WITHDRAWAL") → "DEBIT"
TXN-003: switch("DEPOSIT") → "CREDIT"
    │
    ▼
─── Text block statement ───
Print header (multi-line text block)
Print ACC-001 transaction lines (dynamic)
Print footer
    │
    ▼
Program exits
```

---

## 5. Key Learning Points

- A `record` replaces an entire data class in one line — constructor, accessors, `equals`, `hashCode`, `toString` are auto-generated
- Records are **immutable** — fields are final, no setters
- Record accessors have no `get` prefix: `txn.amount()` not `txn.getAmount()`
- Switch expressions return a value directly with `->` — no `break` needed
- Text blocks (`"""`) handle multi-line strings without `\n` concatenation
- `String.formatted()` is the modern way to fill templates
- These features dramatically reduce boilerplate while improving readability

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Using `getTxnId()` on a record | Records use `txnId()` — no `get` prefix |
| Trying to modify a record field | Records are immutable — `final` fields, no setters |
| Forgetting `default` in switch expression | Switch expressions must be exhaustive — compiler error without default |
| Using `yield` where `->` works | `yield` is for block-bodied cases; `-> value` is for simple expressions |
| Incorrect text block indentation | The closing `"""` position controls how much indentation is stripped |
| Using `String.format()` instead of `formatted()` | Both work, but `formatted()` is the modern instance-method style |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `record TransactionRecord` | DTO (Data Transfer Object) for API responses |
| Immutability | Thread-safe data passing between services |
| Switch expression | Transaction routing logic in a payment processor |
| Text block | Email/SMS template generation for customer notifications |
| `toString()` auto-generation | Structured logging for audit trails |

Modern Java records are the standard way to model DTOs in Spring Boot applications, Kafka event payloads, and REST API responses. The immutability makes them inherently thread-safe — perfect for concurrent banking systems.

---

## 8. Practice Exercises

### Warm-up

**Exercise 10.1**: Compare the old `Transaction` class (25 lines) with the new `TransactionRecord` (1 line). What methods do you lose? What do you gain? Are any lost methods important?

**Exercise 10.2**: What happens when you call `transactions.get(0).toString()`? Why doesn't it print a memory address like regular objects?

### Core

**Exercise 10.3**: Define `TransactionRecord`, complete all TODOs. Run the test to verify.

**Exercise 10.4**: Add a compact constructor to `TransactionRecord` that throws an `IllegalArgumentException` if `amount` is negative. Test it by creating a transaction with amount -100.

**Exercise 10.5**: Add a `TRANSFER` type to the switch expression. What direction should it return? (Hint: it depends on whether you're sending or receiving.)

### Challenge

**Exercise 10.6**: Make `TransactionRecord` implement `Comparable<TransactionRecord>` (records can implement interfaces). Sort the transactions by amount using `transactions.stream().sorted().toList()`.

**Exercise 10.7**: Use a text block to generate an HTML email template for a transaction receipt. Include `<html>`, `<body>`, `<h1>`, and `<table>` tags. This is how notification services generate emails.

**Exercise 10.8**: Rewrite the statement using `String.formatted()` for ALL lines, including dynamic account info. Create a template text block with `%s` and `%.2f` placeholders.

### Bonus

**Exercise 10.9**: Research **sealed classes** (Java 17). Can you make `TransactionRecord` part of a sealed hierarchy? How does this work with pattern matching in switch expressions?

**Exercise 10.10**: Research **pattern matching for switch** (Java 21). How can you replace `instanceof` checks with a switch expression? Example: `switch (obj) { case TransactionRecord t -> ...; case Account a -> ...; }`.
