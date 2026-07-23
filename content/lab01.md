# Lab 01 — Account Hierarchy (Inheritance)

This lab builds the foundation of our banking system: a base `BankAccount` class that is extended by specialised account types. You will learn how inheritance lets you reuse code while customising behaviour for each account type.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/domain/BankAccount.java \
  src/main/java/com/banking/labs/domain/SavingsAccount.java \
  src/main/java/com/banking/labs/domain/CurrentAccount.java \
  src/main/java/com/banking/labs/inheritance/Lab01_AccountHierarchy.java

# Run the application
java -cp out com.banking.labs.inheritance.Lab01_AccountHierarchy

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab01_AccountHierarchy_Test.java
java -cp out com.banking.tests.Lab01_AccountHierarchy_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.inheritance.Lab01_AccountHierarchy"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab01_AccountHierarchy_Test"
```

---

## 1. Project Overview

A real bank offers many account types — savings, current, fixed deposit, salary — each with different rules for interest, withdrawals, and fees. But they all share common features: an account number, a holder name, and a balance.

This lab models that relationship using **inheritance**. You will create a base `BankAccount` class and then extend it into `SavingsAccount` (earns interest) and `CurrentAccount` (allows overdraft).

### Expected Output

```
=== Account Hierarchy Demo ===
Savings  | ACC-001 | Alice   | Balance: 1000.00 | Rate: 4.5%
Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00
---
After deposit of 500.00:
Savings  | ACC-001 | Alice   | Balance: 1500.00
Current  | ACC-002 | Bob     | Balance: 1000.00
---
After applying interest (savings only):
Savings  | ACC-001 | Alice   | Balance: 1567.50
```

### What problem this solves

Without inheritance, every account type would duplicate the same fields and methods (account number, holder name, deposit, withdraw). Inheritance lets us write that shared code **once** in a base class and then specialise each subclass.

### Concepts taught

- The `extends` keyword and class hierarchies
- Constructor chaining with `super()`
- Method overriding with `@Override`
- The `protected` access modifier
- Code reuse through inheritance

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    ├── BankAccount.java          ← base class (parent)
│    ├── SavingsAccount.java       ← extends BankAccount
│    └── CurrentAccount.java       ← extends BankAccount
└── inheritance/
     └── Lab01_AccountHierarchy.java   ← application entry point
```

### Architecture Diagram

```
┌──────────────────────────────────────────────────┐
│              BankAccount (base)                   │
│                                                   │
│  Fields:  accountNumber, holderName, balance      │
│  Methods: deposit(), withdraw(), getDetails()     │
│           getters for all fields                  │
└───────────────────────┬──────────────────────────┘
                        │ extends
           ┌────────────┴────────────┐
           ▼                         ▼
┌─────────────────────┐   ┌─────────────────────┐
│   SavingsAccount    │   │   CurrentAccount    │
│                     │   │                     │
│  + interestRate     │   │  + overdraftLimit   │
│  + applyInterest()  │   │  + withdraw()  ←override│
└─────────────────────┘   └─────────────────────┘
```

---

## 3. Full Code Explanation

### BankAccount.java — The Base Class

```java
package com.banking.labs.domain;

public class BankAccount {

    private String accountNumber;
    private String holderName;
    protected double balance;

    public BankAccount(String accountNumber, String holderName, double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

    public void withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
        }
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName()    { return holderName; }
    public double getBalance()       { return balance; }

    public String getDetails() {
        return String.format("%-8s| %-7s | %-7s | Balance: %.2f",
            "Account", accountNumber, holderName, balance);
    }
}
```

#### Fields

```java
private String accountNumber;
private String holderName;
protected double balance;
```

Notice that `accountNumber` and `holderName` are `private` — only this class can access them directly. But `balance` is `protected`, which means subclasses can read and modify it directly. This is intentional: `SavingsAccount.applyInterest()` and `CurrentAccount.withdraw()` need to touch the balance.

| Modifier | Accessible by |
|----------|--------------|
| `private` | Same class only |
| `protected` | Same class + subclasses + same package |
| `public` | Everywhere |

#### Constructor

```java
public BankAccount(String accountNumber, String holderName, double balance) {
```

This initialises all three fields. Subclasses will call this via `super()`.

#### deposit() and withdraw()

Standard banking operations. `deposit` adds money if the amount is positive. `withdraw` deducts money only if the balance is sufficient.

---

### SavingsAccount.java — First Subclass

```java
package com.banking.labs.domain;

public class SavingsAccount extends BankAccount {

    private double interestRate;

    // TODO: Write the constructor
    // It must accept accountNumber, holderName, balance, AND interestRate
    // Call super(...) for the first three, then set interestRate


    // TODO: Write applyInterest()
    // Multiply balance by (1 + interestRate / 100)
    // e.g. 4.5% rate on 1500.00 → 1500.00 * 1.045 = 1567.50


    // TODO: Override getDetails() to include the interest rate
    // Format: "Savings  | ACC-001 | Alice   | Balance: 1000.00 | Rate: 4.5%"
}
```

#### `extends BankAccount`

This is the key line. `SavingsAccount` automatically inherits all fields and methods from `BankAccount`. You only write what is **new** or **different**.

#### Constructor chaining with `super()`

```java
public SavingsAccount(String accountNumber, String holderName,
                      double balance, double interestRate) {
    super(accountNumber, holderName, balance);
    this.interestRate = interestRate;
}
```

The `super(...)` call **must be the first line** of the subclass constructor. It delegates to the parent constructor to initialise the inherited fields. Then the subclass initialises its own field (`interestRate`).

#### Overriding applyInterest()

```java
public void applyInterest() {
    balance = balance * (1 + interestRate / 100);
}
```

Because `balance` is `protected`, the subclass can modify it directly. This method multiplies the balance by the interest factor.

#### Overriding getDetails()

```java
@Override
public String getDetails() {
    return String.format("Savings  | %s | %-7s | Balance: %.2f | Rate: %.1f%%",
        getAccountNumber(), getHolderName(), balance, interestRate);
}
```

The `@Override` annotation tells the compiler: "I intend to replace a method from the parent class." If you spell the method name wrong, the compiler will catch it.

---

### CurrentAccount.java — Second Subclass

```java
package com.banking.labs.domain;

public class CurrentAccount extends BankAccount {

    private double overdraftLimit;

    // TODO: Write the constructor
    // Accept accountNumber, holderName, balance, overdraftLimit
    // Call super(...) for the first three


    // TODO: Override withdraw()
    // CurrentAccount allows going negative, but only up to -overdraftLimit
    // So: if (balance - amount >= -overdraftLimit) allow the withdrawal


    // TODO: Override getDetails()
    // Format: "Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00"
}
```

#### Overriding withdraw()

```java
@Override
public void withdraw(double amount) {
    if (amount > 0 && (balance - amount) >= -overdraftLimit) {
        balance -= amount;
    }
}
```

This **replaces** the parent's `withdraw()` method. The parent only allows withdrawals when `balance >= amount`. The subclass relaxes this rule: you can withdraw as long as you don't exceed your overdraft limit.

This is the power of overriding: **same method name, different behaviour per type**.

---

### Lab01_AccountHierarchy.java — The Application

```java
package com.banking.labs.inheritance;

import com.banking.labs.domain.SavingsAccount;
import com.banking.labs.domain.CurrentAccount;

public class Lab01_AccountHierarchy {

    public static void main(String[] args) {

        // Create accounts
        SavingsAccount savings = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
        CurrentAccount current = new CurrentAccount("ACC-002", "Bob", 500.00, 200.00);

        System.out.println("=== Account Hierarchy Demo ===");
        System.out.println(savings.getDetails());
        System.out.println(current.getDetails());

        // Deposits
        System.out.println("---");
        savings.deposit(500.00);
        current.deposit(500.00);
        System.out.println("After deposit of 500.00:");
        System.out.println(savings.getDetails());
        System.out.println(current.getDetails());

        // Apply interest (savings only)
        System.out.println("---");
        savings.applyInterest();
        System.out.println("After applying interest (savings only):");
        System.out.println(savings.getDetails());
    }
}
```

Notice that `deposit()` is **inherited** — we never wrote it in `SavingsAccount`, but it works because it comes from `BankAccount`. Only `applyInterest()` is new to `SavingsAccount`.

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create SavingsAccount("ACC-001", "Alice", 1000.00, 4.5)
    └→ super("ACC-001", "Alice", 1000.00)  ← BankAccount constructor
    └→ this.interestRate = 4.5
    │
    ▼
Create CurrentAccount("ACC-002", "Bob", 500.00, 200.00)
    └→ super("ACC-002", "Bob", 500.00)     ← BankAccount constructor
    └→ this.overdraftLimit = 200.00
    │
    ▼
Print both account details (overridden getDetails)
    │
    ▼
savings.deposit(500.00)  → balance: 1000 → 1500  (inherited method)
current.deposit(500.00)  → balance: 500  → 1000  (inherited method)
    │
    ▼
savings.applyInterest()  → 1500 * 1.045 = 1567.50
    │
    ▼
Print final state
```

---

## 5. Key Learning Points

- `extends` creates a parent-child relationship between classes
- Subclasses inherit all fields and methods from the parent
- `super()` must be the first line in a subclass constructor — it chains to the parent
- `@Override` replaces a parent method with specialised behaviour
- `protected` allows subclasses to access fields directly while keeping them hidden from outsiders
- Subclasses can add **new** fields and methods that the parent does not have

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Forgetting `super()` call | Parent fields are never initialised — values are null/zero |
| `super()` not first line | Compiler error — it must be the very first statement |
| Using `private` for balance | Subclasses cannot modify it — `applyInterest()` fails to compile |
| Misspelling override method | `@Override` catches it, but without the annotation it silently creates a new method |
| Not calling `super.getDetails()` | If you want to extend parent behaviour instead of replacing it, call `super.method()` |

---

## 7. Real-World Mapping

This hierarchy mirrors real banking systems:

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `BankAccount` base class | Core account service in a banking platform |
| `SavingsAccount` subclass | Savings product with interest rules |
| `CurrentAccount` subclass | Checking product with overdraft facility |
| Constructor chaining | Account onboarding with product-specific setup |
| Overriding `withdraw()` | Different withdrawal rules per product type |
| `protected balance` | Shared ledger accessible to product modules |

Every major banking platform (HSBC, JPMorgan, DBS) uses this exact pattern: one core account model with specialised product subclasses.

---

## 8. Practice Exercises

### Warm-up

**Exercise 1.1**: Before writing any code, draw the class hierarchy on paper. Which fields belong to `BankAccount`? Which are added by each subclass?

**Exercise 1.2**: What happens if you call `current.applyInterest()`? Will it compile? Why or why not?

### Core

**Exercise 1.3**: Complete all TODOs in `SavingsAccount.java` and `CurrentAccount.java`. Run the test to verify your output matches exactly.

**Exercise 1.4**: Add a third subclass `SalaryAccount` that extends `BankAccount` with a `double monthlyFee` field. Override `withdraw()` so that each withdrawal also deducts the monthly fee. Create an instance and print its details.

**Exercise 1.5**: In `CurrentAccount.withdraw()`, what happens if Bob tries to withdraw 800 when his balance is 500 and overdraft is 200? Trace through the condition: `500 - 800 >= -200`? Is this true or false?

### Challenge

**Exercise 1.6**: Add a `transferTo(BankAccount target, double amount)` method to `BankAccount`. It should withdraw from `this` account and deposit into `target`. Test it by transferring from savings to current.

**Exercise 1.7**: Override `getDetails()` in `BankAccount` to return a generic format. Then have each subclass call `super.getDetails()` and append their extra info. This demonstrates calling the parent version of an overridden method.

### Bonus

**Exercise 1.8**: What happens if you change `balance` from `protected` back to `private`? Which lines fail to compile? How would you fix `applyInterest()` without using `protected`? (Hint: setter or `deposit`).

**Exercise 1.9**: Research the `final` keyword. What happens if you mark `BankAccount` as `final class BankAccount`? Can you still extend it?
