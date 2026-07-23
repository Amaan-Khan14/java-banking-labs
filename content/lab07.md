# Lab 07 — Pluggable Fee Engine (Lambdas)

This lab introduces **lambda expressions** — Java's way of passing behaviour as data. You will build a fee engine where different customer tiers (Standard, VIP, Premium) get different pricing rules, all injected as lambdas.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/domain/Transaction.java \
  src/main/java/com/banking/labs/lambdas/Lab07_FeeEngine.java

# Run the application
java -cp out com.banking.labs.lambdas.Lab07_FeeEngine

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab07_FeeEngine_Test.java
java -cp out com.banking.tests.Lab07_FeeEngine_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.lambdas.Lab07_FeeEngine"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab07_FeeEngine_Test"
```

---

## 1. Project Overview

A bank charges different transaction fees based on customer tier:
- **Standard** customers pay 1% per transaction
- **VIP** customers pay 0% (free)
- **Premium** customers pay 0.5%

Traditionally, this would require `if/else` chains or separate strategy classes. Lambdas let you define each fee rule as a one-line expression and swap them at runtime — no new classes needed.

### Expected Output

```
=== Pluggable Fee Engine ===
--- Standard Customer (1.0% fee) ---
TXN-001 | Amount: 1000.00 | Fee: 10.00  | Net: 990.00
TXN-002 | Amount: 500.00  | Fee: 5.00   | Net: 495.00
--- VIP Customer (0.0% fee) ---
TXN-001 | Amount: 1000.00 | Fee: 0.00   | Net: 1000.00
TXN-002 | Amount: 500.00  | Fee: 0.00   | Net: 500.00
--- Premium Customer (0.5% fee) ---
TXN-001 | Amount: 1000.00 | Fee: 5.00   | Net: 995.00
TXN-002 | Amount: 500.00  | Fee: 2.50   | Net: 497.50
```

### What problem this solves

Hardcoding fee logic inside a class makes it rigid — every new tier or promotion requires code changes, testing, and redeployment. Lambdas make the fee rule **configurable**: you can load rules from a database, change them at runtime, or add new tiers without touching the engine.

### Concepts taught

- Functional interfaces (`@FunctionalInterface`)
- Lambda expression syntax (`parameter -> expression`)
- Passing behaviour as a method parameter
- The relationship between lambdas and interfaces
- Why lambdas work only with single-method interfaces

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    └── Transaction.java          ← (from Lab 05, complete)
└── lambdas/
     └── Lab07_FeeEngine.java      ← application (YOUR CODE)
```

### Architecture Diagram

```
┌──────────────────────────────────────────────────────────┐
│                    Lab07_FeeEngine                         │
│                                                           │
│  ┌─────────────────┐                                      │
│  │ FeeRule (interface)│  ← functional interface           │
│  │  double calc(double)│     (exactly ONE abstract method)│
│  └─────────────────┘                                      │
│          ▲         ▲         ▲                            │
│          │lambda   │lambda   │lambda                      │
│   ┌──────┴──┐ ┌────┴───┐ ┌───┴──────┐                    │
│   │Standard │ │  VIP   │ │ Premium  │                    │
│   │ a*0.01  │ │ a*0.00 │ │ a*0.005  │                    │
│   └─────────┘ └────────┘ └──────────┘                    │
│                                                           │
│  processTransactions(transactions, feeRule)               │
│  → applies whichever rule is passed in                    │
└──────────────────────────────────────────────────────────┘
```

---

## 3. Full Code Explanation

### Step 1 — The Functional Interface

A **functional interface** is an interface with exactly **one abstract method**. This is the key requirement for lambdas — Java uses the single method signature to match the lambda.

```java
@FunctionalInterface
public interface FeeRule {
    double calculateFee(double amount);
}
```

| Element | Purpose |
|---------|---------|
| `@FunctionalInterface` | Optional annotation — tells the compiler to enforce the one-method rule |
| `double calculateFee(double amount)` | The single abstract method — takes an amount, returns a fee |

This interface says: "any behaviour that takes a `double` and returns a `double` can be a `FeeRule`."

---

### Step 2 — Lambda Expressions

A lambda is a concise way to implement a functional interface inline:

```java
// WITHOUT lambda (anonymous class — verbose)
FeeRule standard = new FeeRule() {
    @Override
    public double calculateFee(double amount) {
        return amount * 0.01;
    }
};

// WITH lambda (same thing, one line)
FeeRule standard = amount -> amount * 0.01;
```

#### Lambda syntax breakdown

```
amount  ->  amount * 0.01
  │              │
  │              └── body: what to return
  │
  └── parameter: the input (type inferred as double)
```

| Lambda | Meaning |
|--------|---------|
| `amount -> amount * 0.01` | Standard: 1% fee |
| `amount -> 0.0` | VIP: no fee |
| `amount -> amount * 0.005` | Premium: 0.5% fee |

The compiler knows `amount` is a `double` because `FeeRule.calculateFee` takes a `double`. You don't need to write the type.

---

### Step 3 — Passing Behaviour as a Parameter

The real power: you can pass a lambda to a method just like any other value.

```java
static void processTransactions(List<Transaction> txns, FeeRule rule) {
    for (Transaction txn : txns) {
        double fee = rule.calculateFee(txn.getAmount());
        double net = txn.getAmount() - fee;
        System.out.printf("%s | Amount: %.2f | Fee: %-8.2f | Net: %.2f%n",
            txn.getTxnId(), txn.getAmount(), fee, net);
    }
}
```

Now you call the **same method** with different rules:

```java
processTransactions(transactions, amount -> amount * 0.01);   // Standard
processTransactions(transactions, amount -> 0.0);              // VIP
processTransactions(transactions, amount -> amount * 0.005);  // Premium
```

The method doesn't know or care which rule it gets. The behaviour is **injected**.

---

### Lab07_FeeEngine.java — The Application

```java
package com.banking.labs.lambdas;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.List;

public class Lab07_FeeEngine {

    // TODO 1: Define the FeeRule functional interface
    // It should have one method: double calculateFee(double amount)
    // Annotate it with @FunctionalInterface


    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "DEPOSIT", 500.00));

        System.out.println("=== Pluggable Fee Engine ===");

        // TODO 2: Create three FeeRule lambdas
        // standard: amount -> amount * 0.01      (1%)
        // vip:      amount -> 0.0                 (free)
        // premium:  amount -> amount * 0.005     (0.5%)


        // TODO 3: Process transactions with each rule
        // Call processTransactions() three times:
        //   - with standard rule, print "Standard Customer (1.0% fee)"
        //   - with vip rule, print "VIP Customer (0.0% fee)"
        //   - with premium rule, print "Premium Customer (0.5% fee)"
    }

    // TODO 4: Write the processTransactions method
    // static void processTransactions(List<Transaction> txns, FeeRule rule)
    // For each transaction:
    //   fee = rule.calculateFee(txn.getAmount())
    //   net = txn.getAmount() - fee
    //   Print: "TXN-001 | Amount: 1000.00 | Fee: 10.00     | Net: 990.00"
}
```

### Solution Walkthrough

**TODO 1 — Define the interface (inner interface or separate file):**

```java
@FunctionalInterface
interface FeeRule {
    double calculateFee(double amount);
}
```

**TODO 2 — Create lambdas:**

```java
FeeRule standard = amount -> amount * 0.01;
FeeRule vip      = amount -> 0.0;
FeeRule premium  = amount -> amount * 0.005;
```

**TODO 4 — The processing method:**

```java
static void processTransactions(List<Transaction> txns, FeeRule rule) {
    for (Transaction txn : txns) {
        double fee = rule.calculateFee(txn.getAmount());
        double net = txn.getAmount() - fee;
        System.out.printf("%s | Amount: %.2f | Fee: %-8.2f | Net: %.2f%n",
            txn.getTxnId(), txn.getAmount(), fee, net);
    }
}
```

**TODO 3 — Call with different rules:**

```java
System.out.println("--- Standard Customer (1.0% fee) ---");
processTransactions(transactions, standard);

System.out.println("--- VIP Customer (0.0% fee) ---");
processTransactions(transactions, vip);

System.out.println("--- Premium Customer (0.5% fee) ---");
processTransactions(transactions, premium);
```

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create FeeRule lambdas (no code executes yet — just definitions)
    │
    ▼
─── processTransactions(transactions, standard) ───
TXN-001: rule.calculateFee(1000.00) → 1000 * 0.01 = 10.00
         net = 1000 - 10 = 990.00
TXN-002: rule.calculateFee(500.00)  → 500 * 0.01 = 5.00
         net = 500 - 5 = 495.00
    │
    ▼
─── processTransactions(transactions, vip) ───
TXN-001: rule.calculateFee(1000.00) → 0.0
TXN-002: rule.calculateFee(500.00)  → 0.0
    │
    ▼
─── processTransactions(transactions, premium) ───
TXN-001: rule.calculateFee(1000.00) → 1000 * 0.005 = 5.00
TXN-002: rule.calculateFee(500.00)  → 500 * 0.005 = 2.50
    │
    ▼
Program exits
```

---

## 5. Key Learning Points

- A **functional interface** has exactly one abstract method — it is the target type for lambdas
- `@FunctionalInterface` is optional but recommended — it enforces the one-method rule at compile time
- Lambda syntax: `parameters -> body` — types are inferred from the interface
- Lambdas are not anonymous classes under the hood (they use `invokedynamic`) but behave similarly
- The key design shift: instead of **hardcoding** behaviour, you **inject** it as a parameter
- One method, many behaviours — swap the lambda, change the result

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Interface with 2+ abstract methods | Lambda cannot target it — `@FunctionalInterface` will reject it |
| Wrong parameter count in lambda | If the method takes 2 params, the lambda needs 2: `(a, b) -> ...` |
| Missing `return` in block lambdas | `(amount) -> { fee = amount * 0.01; }` — must `return` if using `{}` |
| Using a lambda where no functional interface exists | Java needs a target type — you cannot assign a lambda to `Object` |
| Confusing lambda with method reference | `amount -> amount * 0.01` is a lambda; `Math::abs` is a method reference |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `FeeRule` functional interface | Pricing strategy interface in a payment gateway |
| Lambda `amount -> amount * 0.01` | Fee configuration loaded from a database per customer tier |
| `processTransactions(list, rule)` | Transaction processor that applies the injected pricing rule |
| Swapping rules at runtime | A/B testing different fee structures without code changes |
| Behaviour injection | The **Strategy Pattern** implemented with lambdas instead of classes |

In production, fee rules are often stored as database expressions or rules-engine configurations. The lambda is the Java representation of that configurable logic.

---

## 8. Practice Exercises

### Warm-up

**Exercise 7.1**: Rewrite the `standard` lambda using an anonymous class (the old way). How many lines does it take? How many does the lambda save?

**Exercise 7.2**: What happens if you add a second method to `FeeRule`? Does the lambda still compile? Why or why not?

### Core

**Exercise 7.3**: Define `FeeRule`, create the three lambdas, and complete `processTransactions`. Run the test to verify.

**Exercise 7.4**: Add a fourth tier: `"Gold Customer (0.3% fee)"`. Create a lambda and process the transactions with it.

**Exercise 7.5**: Create a `FeeRule` that charges a flat fee: `amount -> amount > 500 ? 5.0 : 0.0` (flat 5.00 for transactions over 500, free otherwise). Process the transactions and observe the output.

### Challenge

**Exercise 7.6**: Modify `FeeRule` to take a `Transaction` instead of `double`: `double calculateFee(Transaction txn)`. Rewrite the lambdas to use `txn.getAmount()`. What advantage does this give?

**Exercise 7.7**: Create a `FeeRule` that combines two rules: first apply a percentage, then add a flat fee. Write: `amount -> amount * 0.01 + 2.0` (1% + flat 2.00). Is this composable?

**Exercise 7.8**: Instead of defining your own `FeeRule`, use Java's built-in `Function<Double, Double>`. Replace `FeeRule` with `Function<Double, Double>` throughout. What changes? What stays the same?

### Bonus

**Exercise 7.9**: Research method references. Can you rewrite `amount -> amount * 0.01` using a static method and `::` syntax? When is a method reference cleaner than a lambda?

**Exercise 7.10**: Research the `@FunctionalInterface` annotation. What happens if you remove it but keep one method? What happens if you keep it but add two methods?
