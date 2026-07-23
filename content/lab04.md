# Lab 04 — Programming to Interfaces (Default Methods)

This lab shows what happens when the bank decides to **program to interfaces, not concrete classes**. You will store accounts purely as their contract type (`InterestBearing[]`) and discover how `default` methods let you evolve interfaces without breaking existing code.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/domain/Account.java \
  src/main/java/com/banking/labs/domain/InterestBearing.java \
  src/main/java/com/banking/labs/domain/Taxable.java \
  src/main/java/com/banking/labs/domain/SavingsAccount.java \
  src/main/java/com/banking/labs/domain/CurrentAccount.java \
  src/main/java/com/banking/labs/domain/FixedDepositAccount.java \
  src/main/java/com/banking/labs/interfaces/Lab04_ProcessContracts.java

# Run the application
java -cp out com.banking.labs.interfaces.Lab04_ProcessContracts

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab04_ProcessContracts_Test.java
java -cp out com.banking.tests.Lab04_ProcessContracts_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.interfaces.Lab04_ProcessContracts"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab04_ProcessContracts_Test"
```

---

## 1. Project Overview

In Lab 03 you used `instanceof` to check each account's capabilities. That works, but it is messy — the application code still knows about concrete types.

This lab goes further: the bank's interest-processing pipeline works **exclusively** with the `InterestBearing` interface. It does not know (or care) whether an account is a `SavingsAccount` or `FixedDepositAccount`. You will also add a `default` method to the interface and see how all implementations automatically inherit it.

### Expected Output

```
=== Interest Processing Pipeline ===
ACC-001 | Alice   | Monthly: 45.00   | Yearly: 540.00
ACC-003 | Carol   | Monthly: 220.00  | Yearly: 2640.00
------------------------------
Total yearly projection: 3180.00
------------------------------
=== After applying interest ===
ACC-001 | Alice   | New balance: 1045.00
ACC-003 | Carol   | New balance: 4220.00
```

### Concepts taught

- Programming to an interface type (not a concrete class)
- Storing objects in interface-typed arrays
- `default` methods in interfaces (Java 8+)
- Default methods that call abstract methods
- Backward-compatible interface evolution

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    ├── Account.java                ← (from Lab 03, complete)
│    ├── InterestBearing.java        ← UPDATED: add default method
│    ├── Taxable.java                ← (from Lab 03, complete)
│    ├── SavingsAccount.java         ← (from Lab 03, complete)
│    ├── CurrentAccount.java         ← (from Lab 03, complete)
│    └── FixedDepositAccount.java    ← (from Lab 03, complete)
└── interfaces/
     └── Lab04_ProcessContracts.java ← application (YOUR CODE)
```

> The domain classes are the same as Lab 03. The only change is adding a `default` method to `InterestBearing`.

### Architecture Diagram

```
┌──────────────────────────────────────────────────┐
│         Lab04_ProcessContracts                   │
│                                                  │
│  InterestBearing[] eligible = {                  │
│      savings,    ← stored as InterestBearing     │
│      fixed       ← stored as InterestBearing     │
│  };                                              │
│                                                  │
│  The app NEVER references SavingsAccount         │
│  or FixedDepositAccount by name.                 │
│  It only knows the InterestBearing contract.     │
└──────────────────────────────────────────────────┘

InterestBearing interface:
┌─────────────────────────────────────┐
│  double calculateInterest()          │  ← abstract (must implement)
│  void applyInterest()                │  ← abstract (must implement)
│  default double estimateYearly()     │  ← default (free implementation)
│      return calculateInterest() * 12 │
└─────────────────────────────────────┘
```

---

## 3. Full Code Explanation

### InterestBearing.java — Updated with Default Method

```java
package com.banking.labs.domain;

public interface InterestBearing {

    double calculateInterest();
    void applyInterest();

    // TODO: Add a default method called estimateYearlyInterest()
    // It should return calculateInterest() * 12
    // This method has a body — a default implementation
    // Every class that implements InterestBearing gets this for free
}
```

#### What is a default method?

```java
default double estimateYearlyInterest() {
    return calculateInterest() * 12;
}
```

| Feature | Abstract method | Default method |
|---------|----------------|----------------|
| Has body? | No | Yes |
| Must implement? | Yes | No (optional override) |
| Keyword | None needed | `default` |
| Can call other interface methods? | Yes | Yes |

The key insight: `estimateYearlyInterest()` calls `calculateInterest()` — an abstract method. At runtime, the JVM dispatches to the concrete class's implementation. The default method provides the **structure**; the class provides the **data**.

#### Why default methods exist

Before Java 8, adding a method to an interface broke every class that implemented it. Default methods solve this: you add a method with a body, and existing implementations automatically inherit it without any code changes.

---

### Programming to the Interface

```java
// BAD: The app knows about concrete types
SavingsAccount savings = new SavingsAccount(...);
savings.calculateInterest();

// GOOD: The app knows only the contract
InterestBearing account = new SavingsAccount(...);
account.calculateInterest();
```

When you declare a variable as `InterestBearing`, you can only call methods defined on that interface. You cannot call `getBalance()` or `deposit()` — those belong to `Account`, not `InterestBearing`.

This is intentional. It keeps the processing code **decoupled** from the concrete implementation.

---

### Lab04_ProcessContracts.java — The Application

```java
package com.banking.labs.interfaces;

import com.banking.labs.domain.*;

public class Lab04_ProcessContracts {

    public static void main(String[] args) {

        SavingsAccount savings = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
        CurrentAccount current = new CurrentAccount("ACC-002", "Bob", 500.00, 50.00);
        FixedDepositAccount fixed = new FixedDepositAccount("ACC-003", "Carol", 4000.00, 5.5);

        // TODO 1: Create an InterestBearing[] array
        // Store ONLY savings and fixed (current does NOT implement InterestBearing)
        // InterestBearing[] eligible = { savings, fixed };


        System.out.println("=== Interest Processing Pipeline ===");

        double totalYearly = 0;

        // TODO 2: Loop through the InterestBearing[] array
        // For each account, call:
        //   - calculateInterest()    (abstract method)
        //   - estimateYearlyInterest()  (default method)
        // Print: "ACC-001 | Alice   | Monthly: 45.00   | Yearly: 540.00"
        //
        // HINT: You need the account number and holder name.
        //       Cast to Account to access getAccountNumber() and getHolderName().


        System.out.println("------------------------------");
        System.out.printf("Total yearly projection: %.2f%n", totalYearly);
        System.out.println("------------------------------");

        // TODO 3: Apply interest to each account
        // Call applyInterest(), then print the new balance
        // Print: "ACC-001 | Alice   | New balance: 1045.00"
    }
}
```

### Solution Walkthrough

**TODO 1 — Interface-typed array:**

```java
InterestBearing[] eligible = { savings, fixed };
```

Both `savings` and `fixed` implement `InterestBearing`, so they can be stored in an `InterestBearing[]`. `current` cannot — it would cause a compile error if you tried.

**TODO 2 — Using abstract + default methods:**

```java
for (InterestBearing ib : eligible) {
    Account acc = (Account) ib;  // safe: all InterestBearing objects are Accounts
    double monthly = ib.calculateInterest();
    double yearly = ib.estimateYearlyInterest();

    System.out.printf("%s | %-7s | Monthly: %-8.2f | Yearly: %.2f%n",
        acc.getAccountNumber(), acc.getHolderName(), monthly, yearly);

    totalYearly += yearly;
}
```

Notice: `calculateInterest()` returns different values for `savings` (45.00) and `fixed` (220.00) — polymorphism through the interface. But `estimateYearlyInterest()` is the same default method for both — inherited from the interface.

**TODO 3 — Apply interest:**

```java
System.out.println("=== After applying interest ===");
for (InterestBearing ib : eligible) {
    ib.applyInterest();
    Account acc = (Account) ib;
    System.out.printf("%s | %-7s | New balance: %.2f%n",
        acc.getAccountNumber(), acc.getHolderName(), acc.getBalance());
}
```

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create 3 accounts (only 2 are InterestBearing)
    │
    ▼
Store eligible accounts in InterestBearing[] { savings, fixed }
    │
    ▼
─── Loop 1: Report ───
savings.calculateInterest()        → 1000 * 0.045 = 45.00
savings.estimateYearlyInterest()   → 45.00 * 12 = 540.00  (default method)
fixed.calculateInterest()          → 4000 * 0.055 = 220.00
fixed.estimateYearlyInterest()     → 220.00 * 12 = 2640.00 (default method)
    │
    ▼
Total yearly: 540.00 + 2640.00 = 3180.00
    │
    ▼
─── Loop 2: Apply ───
savings.applyInterest()  → balance: 1000 → 1045.00
fixed.applyInterest()    → balance: 4000 → 4220.00
    │
    ▼
Print new balances
```

---

## 5. Key Learning Points

- Declare variables and arrays using interface types to decouple code from concrete classes
- You can only call interface methods on an interface-typed reference (cast to access more)
- `default` methods provide implementation inside the interface itself
- Default methods can call abstract methods — the JVM dispatches to the concrete class at runtime
- Default methods enable backward-compatible interface evolution (add methods without breaking existing code)
- A class can override a default method if it wants custom behaviour

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Calling `getBalance()` on `InterestBearing` ref | Not an interface method — must cast to `Account` first |
| Storing `current` in `InterestBearing[]` | Compile error — `CurrentAccount` does not implement `InterestBearing` |
| Forgetting `default` keyword | Compiler thinks it's an abstract method and demands a `;` |
| Not realising default method calls abstract method | The default method works because the concrete class provides `calculateInterest()` |
| Adding `abstract` keyword to default method | `default` and `abstract` are mutually exclusive |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `InterestBearing[]` pipeline | Interest accrual batch job that processes any interest-eligible product |
| Programming to interface | Microservice that accepts any `PaymentMethod` (card, UPI, wire) without knowing specifics |
| Default method `estimateYearlyInterest()` | Regulatory reporting formula added after products launched — no code changes needed in products |
| Backward compatibility | Adding new compliance checks without redeploying every product module |

The `default` method feature is how Java's own `Collection` interface gained `stream()` and `forEach()` in Java 8 without breaking every `List` and `Set` implementation in existence.

---

## 8. Practice Exercises

### Warm-up

**Exercise 4.1**: What methods can you call on a variable typed as `InterestBearing`? List them. Now list what you **cannot** call without casting.

**Exercise 4.2**: If you add a new `default` method to `InterestBearing`, do `SavingsAccount` and `FixedDepositAccount` need to change? Why or why not?

### Core

**Exercise 4.3**: Add the `estimateYearlyInterest()` default method to `InterestBearing`. Complete all TODOs in the application. Run the test to verify.

**Exercise 4.4**: Override `estimateYearlyInterest()` in `FixedDepositAccount` to return `calculateInterest() * 12 * 0.9` (10% early-withdrawal penalty on yearly projection). How does the output change?

**Exercise 4.5**: Add another default method to `InterestBearing`: `default String getInterestSummary()` that returns a formatted string like `"Monthly: 45.00, Yearly: 540.00"`. Use it in the app.

### Challenge

**Exercise 4.6**: Create a `Taxable[]` array with `savings` and `current`. Loop and print each one's tax. Notice that the same object (`savings`) can be stored in both an `InterestBearing[]` and a `Taxable[]` — it fulfils both contracts.

**Exercise 4.7**: Define a method `processInterest(InterestBearing ib)` that takes an interface parameter. Call it for each eligible account. This demonstrates passing interface types as method parameters.

**Exercise 4.8**: What happens if both `InterestBearing` and `Taxable` have a default method with the same signature? Which one does `SavingsAccount` use? Research the "diamond problem" with default methods.

### Bonus

**Exercise 4.9**: Research `static` methods in interfaces (also added in Java 8). Can you add a static helper method to `InterestBearing` like `static double compoundMonthly(double rate)`? How would you call it?

**Exercise 4.10**: Research the **Dependency Inversion Principle**. How does programming to interfaces (not concrete classes) make your code more flexible and testable?
