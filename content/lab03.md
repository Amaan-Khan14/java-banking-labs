# Lab 03 — Financial Contracts (Interfaces)

This lab introduces **interfaces** — formal contracts that define what a class can do without caring how it does it. You will define `InterestBearing` and `Taxable` interfaces and make different account types implement different combinations of them.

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
  src/main/java/com/banking/labs/interfaces/Lab03_FinancialContracts.java

# Run the application
java -cp out com.banking.labs.interfaces.Lab03_FinancialContracts

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab03_FinancialContracts_Test.java
java -cp out com.banking.tests.Lab03_FinancialContracts_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.interfaces.Lab03_FinancialContracts"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab03_FinancialContracts_Test"
```

---

## 1. Project Overview

Not all bank accounts are the same. Savings accounts earn interest. Fixed deposits earn higher interest but are tax-free. Current accounts pay tax on fees but earn no interest.

Instead of putting every possible method into one bloated base class, we define **interfaces** — small focused contracts. Each account type implements only the contracts that apply to it.

### Expected Output

```
=== Financial Contracts Report ===
ACC-001 | Alice   | Savings     | Interest: 45.00 | Tax: 4.50
ACC-002 | Bob     | Current     | Interest: N/A   | Tax: 5.00
ACC-003 | Carol   | FixedDep    | Interest: 220.00| Tax: 0.00
------------------------------
Total interest paid: 265.00
Total tax collected: 9.50
```

### Who implements what?

| Account Type | InterestBearing | Taxable |
|-------------|:-:|:-:|
| `SavingsAccount` | Yes | Yes |
| `CurrentAccount` | No | Yes |
| `FixedDepositAccount` | Yes | No |

### Concepts taught

- Defining interfaces with the `interface` keyword
- Implementing interfaces with `implements`
- A class can implement **multiple** interfaces
- Interfaces as types — storing objects by their contract
- Designing focused, composable contracts

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    ├── Account.java                ← base class (given)
│    ├── InterestBearing.java        ← interface (YOUR CODE)
│    ├── Taxable.java                ← interface (YOUR CODE)
│    ├── SavingsAccount.java         ← implements both (YOUR CODE)
│    ├── CurrentAccount.java         ← implements Taxable (YOUR CODE)
│    └── FixedDepositAccount.java    ← implements InterestBearing (YOUR CODE)
└── interfaces/
     └── Lab03_FinancialContracts.java   ← application (YOUR CODE)
```

### Architecture Diagram

```
┌──────────────────────────┐
│      Account (base)       │
│  accountNumber, holderName│
│  balance, deposit()       │
└────────────┬─────────────┘
             │ extends
   ┌─────────┼──────────────────┐
   ▼         ▼                  ▼
┌──────────┐ ┌──────────┐ ┌──────────────┐
│ Savings  │ │ Current  │ │ FixedDeposit │
│ Account  │ │ Account  │ │ Account      │
└────┬─────┘ └────┬─────┘ └──────┬───────┘
     │            │              │
     ▼            ▼              ▼
 implements   implements    implements
 InterestBearing  Taxable   InterestBearing
 Taxable

Interfaces:
┌─────────────────────┐    ┌─────────────────────┐
│  InterestBearing     │    │  Taxable             │
│  + calculateInterest │    │  + calculateTax      │
│  + applyInterest     │    │                      │
└─────────────────────┘    └─────────────────────┘
```

---

## 3. Full Code Explanation

### Account.java — The Base Class (given, complete)

```java
package com.banking.labs.domain;

public class Account {

    private String accountNumber;
    private String holderName;
    protected double balance;

    public Account(String accountNumber, String holderName, double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName()    { return holderName; }
    public double getBalance()       { return balance; }

    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }
}
```

This is the same base class from Lab 01, simplified. It holds shared data but knows nothing about interest or tax — that is the job of the interfaces.

---

### InterestBearing.java — First Interface

```java
package com.banking.labs.domain;

// TODO: Define the InterestBearing interface
// An interface is like a contract — it declares methods but does NOT implement them.
//
// Define two methods:
//   double calculateInterest()  — returns the interest amount this account earns
//   void applyInterest()        — applies the interest to the balance
```

#### What an interface looks like

```java
public interface InterestBearing {
    double calculateInterest();
    void applyInterest();
}
```

Key differences from a class:
- Uses `interface` instead of `class`
- Methods have **no body** — just the signature ending with `;`
- All methods are `public` by default (you don't write `public`)
- Cannot have fields (except `static final` constants)

---

### Taxable.java — Second Interface

```java
package com.banking.labs.domain;

// TODO: Define the Taxable interface
// Define one method:
//   double calculateTax()  — returns the tax owed by this account
```

---

### SavingsAccount.java — Implements Both

```java
package com.banking.labs.domain;

// TODO: Make SavingsAccount extend Account AND implement both interfaces
// public class SavingsAccount extends Account implements InterestBearing, Taxable {

public class SavingsAccount extends Account {

    private double interestRate;   // e.g. 4.5 means 4.5%
    private double taxRate;        // e.g. 0.10 means 10% tax on interest

    public SavingsAccount(String accountNumber, String holderName,
                          double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
        this.taxRate = 0.10;   // 10% tax on interest earned
    }

    // TODO: Implement calculateInterest()
    // Return: balance * interestRate / 100


    // TODO: Implement applyInterest()
    // Add calculateInterest() to balance


    // TODO: Implement calculateTax()
    // Return: calculateInterest() * taxRate
}
```

When a class `implements` an interface, it **must** provide bodies for every method. If it doesn't, the compiler will refuse to compile.

#### The `implements` clause

```java
public class SavingsAccount extends Account implements InterestBearing, Taxable {
```

A class can extend **one** parent but implement **many** interfaces. This is how Java achieves multiple inheritance of **type** (contracts) without the problems of multiple inheritance of **implementation**.

---

### CurrentAccount.java — Implements Taxable Only

```java
package com.banking.labs.domain;

// TODO: Extend Account, implement Taxable only (NOT InterestBearing)
// Current accounts don't earn interest

public class CurrentAccount extends Account {

    private double monthlyFee;

    public CurrentAccount(String accountNumber, String holderName,
                          double balance, double monthlyFee) {
        super(accountNumber, holderName, balance);
        this.monthlyFee = monthlyFee;
    }

    // TODO: Implement calculateTax()
    // Current accounts pay tax on their monthly fee
    // Return: monthlyFee * 0.10
}
```

Notice: `CurrentAccount` does **not** implement `InterestBearing`. If you try to call `calculateInterest()` on a `CurrentAccount`, the compiler will reject it.

---

### FixedDepositAccount.java — Implements InterestBearing Only

```java
package com.banking.labs.domain;

// TODO: Extend Account, implement InterestBearing only (NOT Taxable)
// Fixed deposits are tax-free

public class FixedDepositAccount extends Account {

    private double interestRate;

    public FixedDepositAccount(String accountNumber, String holderName,
                               double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
    }

    // TODO: Implement calculateInterest() and applyInterest()
    // No tax — this class does NOT implement Taxable
}
```

---

### Lab03_FinancialContracts.java — The Application

```java
package com.banking.labs.interfaces;

import com.banking.labs.domain.*;

public class Lab03_FinancialContracts {

    public static void main(String[] args) {

        SavingsAccount savings = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
        CurrentAccount current = new CurrentAccount("ACC-002", "Bob", 500.00, 50.00);
        FixedDepositAccount fixed = new FixedDepositAccount("ACC-003", "Carol", 4000.00, 5.5);

        Account[] accounts = { savings, current, fixed };

        System.out.println("=== Financial Contracts Report ===");

        double totalInterest = 0;
        double totalTax = 0;

        for (Account acc : accounts) {

            String interestStr;
            double tax = 0;

            // TODO: Check if the account is InterestBearing
            // If yes, call calculateInterest() and add to totalInterest
            // If no, set interestStr to "N/A"

            // TODO: Check if the account is Taxable
            // If yes, call calculateTax() and add to totalTax

            // Print: "ACC-001 | Alice   | Savings     | Interest: 45.00 | Tax: 4.50"
        }

        System.out.println("------------------------------");
        System.out.printf("Total interest paid: %.2f%n", totalInterest);
        System.out.printf("Total tax collected: %.2f%n", totalTax);
    }
}
```

### Solution Walkthrough

**Checking for InterestBearing:**

```java
if (acc instanceof InterestBearing) {
    InterestBearing ib = (InterestBearing) acc;
    double interest = ib.calculateInterest();
    interestStr = String.format("%.2f", interest);
    totalInterest += interest;
} else {
    interestStr = "N/A";
}
```

**Checking for Taxable:**

```java
if (acc instanceof Taxable) {
    Taxable t = (Taxable) acc;
    tax = t.calculateTax();
    totalTax += tax;
}
```

The power of interfaces: the same `Account[]` array holds three different types, and we query each one for the contracts it supports — without knowing the concrete class.

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create 3 accounts (Savings, Current, FixedDeposit)
Store in Account[] array
    │
    ▼
─── Loop through accounts ───
    │
    ├─ Alice (Savings):
    │    instanceof InterestBearing? YES → interest = 1000 * 0.045 = 45.00
    │    instanceof Taxable?         YES → tax = 45.00 * 0.10 = 4.50
    │
    ├─ Bob (Current):
    │    instanceof InterestBearing? NO  → interest = "N/A"
    │    instanceof Taxable?         YES → tax = 50.00 * 0.10 = 5.00
    │
    └─ Carol (FixedDeposit):
         instanceof InterestBearing? YES → interest = 4000 * 0.055 = 220.00
         instanceof Taxable?         NO  → tax = 0.00
    │
    ▼
Print totals: interest = 265.00, tax = 9.50
```

---

## 5. Key Learning Points

- An `interface` defines a contract — method signatures with no implementation
- A class uses `implements` to promise it will provide those methods
- A class can implement **multiple** interfaces (but extend only one class)
- Interfaces are types — you can cast to an interface and call its methods
- `instanceof InterfaceName` checks whether an object fulfils that contract
- Good design: small, focused interfaces that can be combined (composition over inheritance)

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Adding method bodies in the interface | Interface methods have no body — just `;` |
| Forgetting to implement a method | Compiler error: "SavingsAccount is not abstract and does not override..." |
| Writing `public` in interface methods | Methods are implicitly public — writing it is allowed but redundant |
| Trying to `new InterestBearing()` | Interfaces cannot be instantiated — only implemented |
| Not casting before calling interface method | `acc.calculateInterest()` fails — `acc` is typed as `Account`, not `InterestBearing` |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `InterestBearing` interface | Product feature flag: "this product accrues interest" |
| `Taxable` interface | Regulatory contract: "this product is subject to tax reporting" |
| Multiple interface implementation | A product can have multiple features (interest + tax) |
| `instanceof` checks | Feature detection at runtime in batch jobs |
| Focused, composable interfaces | **Interface Segregation Principle** (the "I" in SOLID) |

In production banking platforms, interfaces model regulatory requirements: `PSD2Compliant`, `KYCRequired`, `ReportableToIRS`. Each product implements the contracts relevant to its jurisdiction and type.

---

## 8. Practice Exercises

### Warm-up

**Exercise 3.1**: Look at the interface matrix table above. If you added a `StudentAccount` that earns no interest and pays no tax, which interfaces would it implement? Would it implement any?

**Exercise 3.2**: Why can't you write `InterestBearing ib = new InterestBearing();`? What would the JVM do if it tried to call `calculateInterest()` with no implementation?

### Core

**Exercise 3.3**: Complete all TODOs — both interfaces, all three account classes, and the application. Run the test to verify.

**Exercise 3.4**: Add a `LoanAccount` that implements `Taxable` but not `InterestBearing`. It has a `loanAmount` field and pays 15% tax on the loan interest. Add it to the report. What are the new totals?

**Exercise 3.5**: Change `SavingsAccount`'s tax rate from 10% to 20%. How does this affect the total tax collected?

### Challenge

**Exercise 3.6**: Define a third interface `Statementable` with a method `String generateStatement()`. Make all three account types implement it. In the app, loop and print each statement.

**Exercise 3.7**: Instead of `instanceof` checks, store interest-bearing accounts in an `InterestBearing[]` array and taxable accounts in a `Taxable[]` array. Process each separately. Which approach do you prefer?

**Exercise 3.8**: Add a `default` method to `InterestBearing`: `default double estimateYearlyInterest() { return calculateInterest() * 12; }`. Call it on all interest-bearing accounts. Does this require changes to existing classes?

### Bonus

**Exercise 3.9**: Research the **Interface Segregation Principle**. Why is it better to have two small interfaces (`InterestBearing`, `Taxable`) instead of one large interface (`BankProduct` with both interest and tax methods)?

**Exercise 3.10**: Can an interface extend another interface? Try defining `PremiumSavings extends InterestBearing, Taxable`. What happens?
