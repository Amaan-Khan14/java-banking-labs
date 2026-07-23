# Lab 06 — Audit & Fraud Detection (Sorting + HashSet)

This lab adds two powerful collection operations to your banking toolkit: **sorting** transactions for audit reports and **deduplication** with `HashSet` to catch fraudulent duplicate transactions.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/domain/Transaction.java \
  src/main/java/com/banking/labs/collections/Lab06_AuditFraud.java

# Run the application
java -cp out com.banking.labs.collections.Lab06_AuditFraud

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab06_AuditFraud_Test.java
java -cp out com.banking.tests.Lab06_AuditFraud_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.collections.Lab06_AuditFraud"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab06_AuditFraud_Test"
```

---

## 1. Project Overview

Every night, the bank's audit team runs a report that:
1. **Sorts** all transactions by amount (highest first) so auditors can focus on large transfers
2. **Scans** for duplicate transaction IDs — a common sign of fraud or system malfunction

This lab implements both using `Comparable` (for sorting) and `HashSet` (for deduplication).

### Expected Output

```
=== Audit & Fraud Detection ===
--- Sorted by Amount (High to Low) ---
TXN-001 | ACC-001 | DEPOSIT    | 1000.00
TXN-001 | ACC-001 | DEPOSIT    | 1000.00
TXN-004 | ACC-001 | DEPOSIT    | 300.00
TXN-005 | ACC-002 | DEPOSIT    | 250.00
TXN-002 | ACC-001 | WITHDRAWAL | 200.00
TXN-003 | ACC-002 | DEPOSIT    | 150.00
TXN-003 | ACC-002 | DEPOSIT    | 150.00
--- Fraud Detection ---
DUPLICATE: TXN-003 has already been processed!
DUPLICATE: TXN-001 has already been processed!
--- Summary ---
Total scanned: 7 | Unique IDs: 5 | Fraud alerts: 2
```

### What problem this solves

Manual audit of thousands of transactions is impossible. Sorting brings the largest transactions to the top automatically. Deduplication catches the same transaction being submitted twice — either by accident or by a malicious actor.

### Concepts taught

- The `Comparable<T>` interface and `compareTo()`
- `Collections.sort()` for ordering collections
- `HashSet<E>` for storing unique elements
- Using `Set.add()` return value to detect duplicates
- Natural ordering vs custom ordering

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    └── Transaction.java         ← UPDATED: implements Comparable
└── collections/
     └── Lab06_AuditFraud.java    ← application (YOUR CODE)
```

### Architecture Diagram

```
┌────────────────────────────────────────────────────────┐
│                  Lab06_AuditFraud                        │
│                                                        │
│  Step 1: SORT                                          │
│  ┌──────────────┐     Collections.sort()    ┌────────┐ │
│  │ Unsorted     │  ──────────────────────→  │ Sorted │ │
│  │ List<Txn>    │   Transaction.compareTo() │by amt  │ │
│  └──────────────┘                           └────────┘ │
│                                                        │
│  Step 2: DEDUPLICATE                                   │
│  ┌──────────────┐     HashSet<String>      ┌────────┐ │
│  │ All txn IDs  │  ──────────────────────→  │ Unique │ │
│  │ (with dups)  │   set.add(id) → false?    │ IDs    │ │
│  └──────────────│   = DUPLICATE!            │ only   │ │
│                  └──────────────────────────└────────┘ │
└────────────────────────────────────────────────────────┘
```

---

## 3. Full Code Explanation

### Transaction.java — Now Implements Comparable

```java
package com.banking.labs.domain;

// TODO: Make Transaction implement Comparable<Transaction>
// public class Transaction implements Comparable<Transaction> {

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

    // TODO: Implement compareTo(Transaction other)
    // Sort DESCENDING by amount (highest first)
    // Return positive if THIS amount > OTHER amount
    // Return negative if THIS amount < OTHER amount
    // Return 0 if equal
    //
    // HINT: For descending order, subtract OTHER from THIS:
    //   return Double.compare(other.amount, this.amount);
}
```

#### How Comparable works

The `compareTo()` method defines the **natural ordering** of objects. It returns:

| Return value | Meaning |
|-------------|---------|
| Negative | `this` comes **before** `other` |
| Zero | `this` and `other` are **equal** |
| Positive | `this` comes **after** `other` |

For **descending** order (highest amount first), you reverse the comparison:

```java
@Override
public int compareTo(Transaction other) {
    return Double.compare(other.amount, this.amount);  // other first = descending
}
```

`Double.compare(a, b)` returns negative if `a < b`. By putting `other` first, larger amounts sort before smaller ones.

---

### HashSet — Deduplication

```java
import java.util.HashSet;
import java.util.Set;

Set<String> seenIds = new HashSet<>();
```

A `HashSet` stores only **unique** elements. The magic is in `add()`:

```java
boolean wasAdded = seenIds.add("TXN-001");  // → true  (first time)
boolean wasAdded = seenIds.add("TXN-001");  // → false (duplicate!)
```

`add()` returns `true` if the element was new, `false` if it was already present. This makes duplicate detection a one-liner.

#### Why it works

`HashSet` uses `hashCode()` to determine where to store each element. For `String`, the hash is computed from the characters. Two identical strings produce the same hash, so the set knows instantly that the element already exists. Lookup is **O(1)** — constant time regardless of set size.

---

### Lab06_AuditFraud.java — The Application

```java
package com.banking.labs.collections;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Lab06_AuditFraud {

    public static void main(String[] args) {

        // Create transactions (includes duplicates for fraud detection)
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 150.00));
        transactions.add(new Transaction("TXN-004", "ACC-001", "DEPOSIT", 300.00));
        transactions.add(new Transaction("TXN-005", "ACC-002", "DEPOSIT", 250.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 150.00));   // FRAUD
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));  // FRAUD

        System.out.println("=== Audit & Fraud Detection ===");

        // TODO 1: Sort the list by amount (descending)
        // Call: Collections.sort(transactions)
        // Then print each transaction in sorted order
        // Format: "TXN-001 | ACC-001 | DEPOSIT    | 1000.00"


        System.out.println("--- Fraud Detection ---");

        // TODO 2: Detect duplicate transaction IDs using a HashSet
        // For each transaction in the ORIGINAL (unsorted) order:
        //   - Try to add txnId to a Set<String>
        //   - If add() returns false, it's a duplicate
        //   - Print: "DUPLICATE: TXN-003 has already been processed!"
        // Count the number of fraud alerts


        // TODO 3: Print summary
        // Format: "Total scanned: 7 | Unique IDs: 5 | Fraud alerts: 2"
    }
}
```

### Solution Walkthrough

**TODO 1 — Sort and print:**

```java
Collections.sort(transactions);

System.out.println("--- Sorted by Amount (High to Low) ---");
for (Transaction txn : transactions) {
    System.out.printf("%s | %s | %-10s | %.2f%n",
        txn.getTxnId(), txn.getAccountNumber(), txn.getType(), txn.getAmount());
}
```

`Collections.sort()` uses the `compareTo()` method you wrote. Since you defined descending order, the largest amounts appear first.

**TODO 2 — Fraud detection with HashSet:**

```java
Set<String> seenIds = new HashSet<>();
int fraudCount = 0;

// Reset to original order by re-reading the list
// (Collections.sort modified the list in place, but we iterate the same list)
for (Transaction txn : transactions) {
    if (!seenIds.add(txn.getTxnId())) {
        System.out.println("DUPLICATE: " + txn.getTxnId() + " has already been processed!");
        fraudCount++;
    }
}
```

The `!seenIds.add(...)` pattern is idiomatic: `add()` returns `false` for duplicates, and `!` flips it to `true` for the `if` condition.

**TODO 3 — Summary:**

```java
System.out.println("--- Summary ---");
System.out.printf("Total scanned: %d | Unique IDs: %d | Fraud alerts: %d%n",
    transactions.size(), seenIds.size(), fraudCount);
```

`seenIds.size()` gives the count of unique IDs because the set only stores one copy of each.

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create List with 7 transactions (2 are fraudulent duplicates)
    │
    ▼
─── SORT ───
Collections.sort() calls compareTo() for each pair
  Result: 1000, 1000, 300, 250, 200, 150, 150 (descending)
    │
    ▼
Print sorted transactions (7 lines)
    │
    ▼
─── DEDUPLICATE ───
Create empty HashSet
TXN-001: add("TXN-001") → true  → OK
TXN-002: add("TXN-002") → true  → OK
TXN-003: add("TXN-003") → true  → OK
TXN-004: add("TXN-004") → true  → OK
TXN-005: add("TXN-005") → true  → OK
TXN-003: add("TXN-003") → false → DUPLICATE!
TXN-001: add("TXN-001") → false → DUPLICATE!
    │
    ▼
Print summary: 7 total | 5 unique | 2 fraud
```

---

## 5. Key Learning Points

- `Comparable<T>` defines an object's natural ordering via `compareTo()`
- `Collections.sort()` sorts a list in place using the `compareTo()` method
- For descending order, reverse the comparison: `Double.compare(other, this)`
- `HashSet` stores only unique elements — `add()` returns `false` for duplicates
- The `!set.add(x)` pattern is the idiomatic way to detect duplicates in one line
- `Set.size()` tells you how many unique elements exist

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Sorting ascending instead of descending | `Double.compare(this, other)` gives ascending — swap the arguments |
| Returning `amount - other.amount` from compareTo | Precision issues with `double` — use `Double.compare()` instead |
| Using `List` for deduplication | A list allows duplicates — only `Set` enforces uniqueness |
| Checking `set.contains()` before `add()` | Redundant — `add()` already returns `false` for duplicates |
| Forgetting `@Override` on `compareTo()` | Not required, but good practice — catches typos |
| Modifying the list while sorting | `Collections.sort()` modifies in place — work on a copy if you need the original order |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `Comparable` / `compareTo()` | Regulatory requirement to report large transactions first |
| `Collections.sort()` | End-of-day batch sort for audit trail generation |
| `HashSet` deduplication | Fraud detection: same transaction submitted twice |
| `Set.add()` return value | Idempotency check in payment processing systems |
| Stable sort | Preserving submission order for equal amounts |

In production fraud detection, `HashSet` is replaced with probabilistic data structures (Bloom filters) for billions of transactions, but the programming model — "has this been seen before?" — is identical.

---

## 8. Practice Exercises

### Warm-up

**Exercise 6.1**: If `compareTo()` returns `0` for two transactions with the same amount, what order do they appear in? Is the sort stable?

**Exercise 6.2**: Why use `Double.compare(a, b)` instead of `(int)(a - b)`? What goes wrong with casting?

### Core

**Exercise 6.3**: Implement `compareTo()` in `Transaction` and complete all TODOs. Run the test to verify.

**Exercise 6.4**: Change the sort to ascending order (smallest amount first). What does the output look like now?

**Exercise 6.5**: Add a secondary sort: if two transactions have the same amount, sort by transaction ID alphabetically. Modify `compareTo()` to handle this.

### Challenge

**Exercise 6.6**: Instead of `Comparable`, use `Comparator` with a lambda: `transactions.sort((a, b) -> Double.compare(b.getAmount(), a.getAmount()))`. What is the advantage of `Comparator` over `Comparable`?

**Exercise 6.7**: Create a `Set<Transaction>` (not `Set<String>`). What happens? Research `equals()` and `hashCode()` — why must you override them for objects in a `HashSet`?

**Exercise 6.8**: After fraud detection, remove all duplicate transactions from the list, keeping only the first occurrence of each ID. Print the cleaned list.

### Bonus

**Exercise 6.9**: Research `TreeSet`. How is it different from `HashSet`? Can you use it to both deduplicate AND sort transaction IDs in one step?

**Exercise 6.10**: Research `Collections.binarySearch()`. After sorting, can you use binary search to quickly find a transaction by amount? What is the time complexity compared to a linear scan?
