# Lab 02 — Interest Day (Polymorphism)

This lab takes the account hierarchy from Lab 01 and puts it to work. You will store mixed account types in a single array and watch the JVM automatically call the correct overridden method for each one — this is **polymorphism** in action.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/domain/BankAccount.java \
  src/main/java/com/banking/labs/domain/SavingsAccount.java \
  src/main/java/com/banking/labs/domain/CurrentAccount.java \
  src/main/java/com/banking/labs/inheritance/Lab02_InterestDay.java

# Run the application
java -cp out com.banking.labs.inheritance.Lab02_InterestDay

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab02_InterestDay_Test.java
java -cp out com.banking.tests.Lab02_InterestDay_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.inheritance.Lab02_InterestDay"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab02_InterestDay_Test"
```

---

## 1. Project Overview

At the end of every month, a bank runs an **interest day**: it loops through all accounts and applies interest where applicable. Savings accounts earn interest; current accounts do not.

The challenge? The bank stores all accounts in a single `BankAccount[]` array — it does not know (or care) which specific subtype each element is. Polymorphism makes this work automatically.

### Expected Output

```
=== Interest Day ===
BEFORE : Savings  | ACC-001 | Alice   | Balance: 1000.00 | Rate: 4.5%
BEFORE : Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00
BEFORE : Savings  | ACC-003 | Carol   | Balance: 3000.00 | Rate: 4.5%
------------------------------
Applying interest to eligible accounts...
AFTER  : Savings  | ACC-001 | Alice   | Balance: 1045.00 | Rate: 4.5%
AFTER  : Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00
AFTER  : Savings  | ACC-003 | Carol   | Balance: 3135.00 | Rate: 4.5%
------------------------------
Total balances: 4680.00
```

### What problem this solves

In a real bank, millions of accounts of different types are processed in batches. The processing code should not need to know every account subtype — it should treat them uniformly and let each type respond in its own way.

### Concepts taught

- Storing subclass objects in a parent-type array (upcasting)
- Dynamic method dispatch — the JVM picks the right overridden method at runtime
- `instanceof` for safe type checking before casting
- The difference between compile-time type and runtime type
- Batch processing of heterogeneous collections

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    ├── BankAccount.java          ← (from Lab 01, complete)
│    ├── SavingsAccount.java       ← (from Lab 01, complete)
│    └── CurrentAccount.java       ← (from Lab 01, complete)
└── inheritance/
     └── Lab02_InterestDay.java    ← application (YOUR CODE)
```

> The domain classes are fully implemented from Lab 01. You only write code in `Lab02_InterestDay.java`.

### Architecture Diagram

```
┌──────────────────────────────────────────────┐
│            Lab02_InterestDay                 │
│                                              │
│  BankAccount[] accounts = {                  │
│      new SavingsAccount(...),                │
│      new CurrentAccount(...),                │
│      new SavingsAccount(...)                 │
│  };                                          │
│                                              │
│  for each account:                           │
│    1. Print getDetails() → polymorphic!      │
│    2. if (account instanceof SavingsAccount) │
│         → cast and call applyInterest()      │
│    3. Print getDetails() again               │
└──────────────────────────────────────────────┘

         Compile-time type: BankAccount
         Runtime types:     SavingsAccount, CurrentAccount
                           ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─
         JVM dispatches getDetails() to the REAL type
```

---

## 3. Full Code Explanation

### The Key Idea: Upcasting

```java
BankAccount[] accounts = new BankAccount[3];
accounts[0] = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
accounts[1] = new CurrentAccount("ACC-002", "Bob", 500.00, 200.00);
accounts[2] = new SavingsAccount("ACC-003", "Carol", 3000.00, 4.5);
```

A `SavingsAccount` **is a** `BankAccount` (because it extends it). So Java allows you to store a `SavingsAccount` object in a `BankAccount` variable. This is called **upcasting** — it happens automatically, no cast syntax needed.

| Element | Compile-time type | Runtime type (actual object) |
|---------|------------------|------------------------------|
| `accounts[0]` | `BankAccount` | `SavingsAccount` |
| `accounts[1]` | `BankAccount` | `CurrentAccount` |
| `accounts[2]` | `BankAccount` | `SavingsAccount` |

### Dynamic Method Dispatch

```java
System.out.println(accounts[i].getDetails());
```

Even though the variable is typed as `BankAccount`, the JVM looks at the **actual object** at runtime and calls the correct version of `getDetails()`. This is polymorphism — "many forms, one interface."

```
accounts[0].getDetails() → SavingsAccount.getDetails()  ← prints "Savings | ..."
accounts[1].getDetails() → CurrentAccount.getDetails()  ← prints "Current | ..."
```

### instanceof and Downcasting

```java
if (accounts[i] instanceof SavingsAccount) {
    SavingsAccount savings = (SavingsAccount) accounts[i];
    savings.applyInterest();
}
```

`applyInterest()` does not exist on `BankAccount` — only on `SavingsAccount`. So the compiler will not let you call `accounts[i].applyInterest()`.

To access it, you must:
1. Check the runtime type with `instanceof`
2. Cast to the specific type: `(SavingsAccount) accounts[i]`
3. Now you can call `applyInterest()`

### Lab02_InterestDay.java (with TODOs)

```java
package com.banking.labs.inheritance;

import com.banking.labs.domain.BankAccount;
import com.banking.labs.domain.SavingsAccount;
import com.banking.labs.domain.CurrentAccount;

public class Lab02_InterestDay {

    public static void main(String[] args) {

        // TODO 1: Create a BankAccount[] array of size 3
        // Store a mix of SavingsAccount and CurrentAccount objects:
        //   [0] = SavingsAccount("ACC-001", "Alice", 1000.00, 4.5)
        //   [1] = CurrentAccount("ACC-002", "Bob", 500.00, 200.00)
        //   [2] = SavingsAccount("ACC-003", "Carol", 3000.00, 4.5)


        System.out.println("=== Interest Day ===");

        // TODO 2: Loop through the array and print BEFORE balances
        // Print: "BEFORE : " + account.getDetails()


        System.out.println("------------------------------");
        System.out.println("Applying interest to eligible accounts...");

        // TODO 3: Loop again. For each account:
        //   - Use instanceof to check if it is a SavingsAccount
        //   - If yes, cast it and call applyInterest()


        // TODO 4: Loop and print AFTER balances
        // Print: "AFTER  : " + account.getDetails()


        System.out.println("------------------------------");

        // TODO 5: Calculate and print the total of all balances
        // Print: "Total balances: %.2f"
    }
}
```

### Solution Walkthrough

**TODO 1 — Create the mixed array:**

```java
BankAccount[] accounts = new BankAccount[3];
accounts[0] = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
accounts[1] = new CurrentAccount("ACC-002", "Bob", 500.00, 200.00);
accounts[2] = new SavingsAccount("ACC-003", "Carol", 3000.00, 4.5);
```

Each element is a different runtime type, but all share the `BankAccount` compile-time type.

**TODO 2 — Print BEFORE (polymorphism at work):**

```java
for (int i = 0; i < accounts.length; i++) {
    System.out.println("BEFORE : " + accounts[i].getDetails());
}
```

One line of code — but `getDetails()` produces different output for each type automatically.

**TODO 3 — Apply interest (instanceof + cast):**

```java
for (int i = 0; i < accounts.length; i++) {
    if (accounts[i] instanceof SavingsAccount) {
        SavingsAccount sa = (SavingsAccount) accounts[i];
        sa.applyInterest();
    }
}
```

Current accounts are silently skipped — the `instanceof` check fails, so no interest is applied.

**TODO 5 — Total balances:**

```java
double total = 0;
for (int i = 0; i < accounts.length; i++) {
    total += accounts[i].getBalance();
}
System.out.printf("Total balances: %.2f%n", total);
```

`getBalance()` is inherited from `BankAccount`, so it works on all types without casting.

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create BankAccount[3] with mixed SavingsAccount and CurrentAccount
    │
    ▼
─── Loop 1: Print BEFORE ───
accounts[0].getDetails() → JVM finds SavingsAccount.getDetails()
accounts[1].getDetails() → JVM finds CurrentAccount.getDetails()
accounts[2].getDetails() → JVM finds SavingsAccount.getDetails()
    │
    ▼
─── Loop 2: Apply interest ───
accounts[0] instanceof SavingsAccount? YES → cast → applyInterest()
    → 1000.00 * 1.045 = 1045.00
accounts[1] instanceof SavingsAccount? NO  → skip
accounts[2] instanceof SavingsAccount? YES → cast → applyInterest()
    → 3000.00 * 1.045 = 3135.00
    │
    ▼
─── Loop 3: Print AFTER ───
(same polymorphic dispatch, new balances)
    │
    ▼
─── Loop 4: Sum balances ───
1045.00 + 500.00 + 3135.00 = 4680.00
    │
    ▼
Program exits
```

---

## 5. Key Learning Points

- A parent-type array can hold any subclass object (upcasting is automatic)
- The JVM resolves overridden methods at **runtime** based on the actual object type, not the variable type
- `instanceof` checks the runtime type before you attempt a cast
- Downcasting `(SubType) parentRef` is required to access subclass-specific methods
- Polymorphism lets you write generic code that works with any subtype — no `if/else` chains needed for shared methods

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Calling `applyInterest()` without casting | Compiler error — method does not exist on `BankAccount` |
| Casting without `instanceof` check | Works but risky — `ClassCastException` at runtime if the type is wrong |
| Using the wrong loop bound | `i <= accounts.length` causes `ArrayIndexOutOfBoundsException` |
| Forgetting that `getBalance()` is inherited | Students sometimes try to cast just to read the balance — not needed |
| Storing all accounts as `SavingsAccount[]` | Defeats the purpose — you cannot mix types in a subtype array |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `BankAccount[]` with mixed types | Core banking ledger storing all product types |
| Polymorphic `getDetails()` | Unified customer statement rendering across products |
| `instanceof` + interest application | Monthly batch job applying product-specific rules |
| Total balance computation | Aggregate exposure reporting for risk teams |

In production systems, this pattern is extended with the **Visitor pattern** or **strategy injection** so that new account types can be added without modifying the batch-processing loop.

---

## 8. Practice Exercises

### Warm-up

**Exercise 2.1**: Before running, trace through the second loop for `accounts[1]` (Bob's CurrentAccount). The `instanceof` check fails — what happens? Is the program still correct?

**Exercise 2.2**: What is the compile-time type of `accounts[0]`? What is its runtime type? Why does this distinction matter?

### Core

**Exercise 2.3**: Complete all 5 TODOs. Run the test to verify your output matches exactly.

**Exercise 2.4**: Add a fourth account to the array: a `CurrentAccount` for "Dave" with balance 200.00 and overdraft 100.00. What is the new total? Does the output change for the interest loop?

**Exercise 2.5**: After the interest loop, count how many accounts had interest applied. Print: `"Accounts with interest: 2"`.

### Challenge

**Exercise 2.6**: Instead of `instanceof`, add an `applyInterest()` method to `BankAccount` that does nothing (empty body). Then remove the `instanceof` check and just call `accounts[i].applyInterest()` in a single loop. Does this produce the same output? Why is this approach considered cleaner?

**Exercise 2.7**: Add a `SalaryAccount` subclass (from Exercise 1.4) to the array. In the interest loop, it should be skipped. Verify that polymorphism handles it correctly.

**Exercise 2.8**: Find the account with the highest balance after interest is applied. Print its details.

### Bonus

**Exercise 2.9**: Research `getClass()` and `getSimpleName()`. Can you print the actual class name of each account in the loop? e.g., `"BEFORE : [SavingsAccount] ACC-001 | Alice ..."`.

**Exercise 2.10**: What happens if you try to cast `accounts[1]` (a `CurrentAccount`) to `SavingsAccount` without an `instanceof` check? Try it and read the error message. What is a `ClassCastException`?
