# Lab 05 — Ledger & Lookup (ArrayList + HashMap)

This lab introduces the **Java Collections Framework**. You will build a transaction ledger using `ArrayList` and an account registry using `HashMap` — the two most used collections in real banking code.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/domain/Account.java \
  src/main/java/com/banking/labs/domain/Transaction.java \
  src/main/java/com/banking/labs/collections/Lab05_LedgerLookup.java

# Run the application
java -cp out com.banking.labs.collections.Lab05_LedgerLookup

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab05_LedgerLookup_Test.java
java -cp out com.banking.tests.Lab05_LedgerLookup_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.collections.Lab05_LedgerLookup"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab05_LedgerLookup_Test"
```

---

## 1. Project Overview

A bank processes thousands of transactions per second. Each transaction needs to be:
1. **Recorded** in order (a ledger)
2. **Applied** to the correct account (looked up by account number)

This lab models both operations. An `ArrayList` stores transactions in insertion order. A `HashMap` provides instant account lookup by account number — no looping required.

### Expected Output

```
=== Account Registry ===
ACC-001 | Alice   | Balance: 0.00
ACC-002 | Bob     | Balance: 0.00
=== Transaction Ledger ===
TXN-001 | ACC-001 | DEPOSIT    | +1000.00
TXN-002 | ACC-001 | WITHDRAWAL | -200.00
TXN-003 | ACC-002 | DEPOSIT    | +500.00
TXN-004 | ACC-001 | DEPOSIT    | +300.00
=== Processing Transactions ===
TXN-001 | ACC-001 | Processed  | Balance: 1000.00
TXN-002 | ACC-001 | Processed  | Balance: 800.00
TXN-003 | ACC-002 | Processed  | Balance: 500.00
TXN-004 | ACC-001 | Processed  | Balance: 1100.00
=== Final Account Balances ===
ACC-001 | Alice   | Balance: 1100.00
ACC-002 | Bob     | Balance: 500.00
```

### What problem this solves

Arrays are fixed-size and have no built-in search. Collections solve this:
- `ArrayList` grows automatically as you add elements
- `HashMap` finds any account by key in **O(1)** time — instantly, regardless of how many accounts exist

### Concepts taught

- `ArrayList<E>` — dynamic, ordered list
- `HashMap<K, V>` — key-value lookup table
- Generics (`<Transaction>`, `<String, Account>`)
- Enhanced for-loop (`for (Transaction t : ledger)`)
- Common List methods: `add()`, `size()`, `get()`, enhanced for-loop
- Common Map methods: `put()`, `get()`, `keySet()`, `containsKey()`

---

## 2. Project Structure

```
com.banking.labs
├── domain/
│    ├── Account.java             ← (from Lab 03, complete)
│    └── Transaction.java         ← NEW: data class for transactions
└── collections/
     └── Lab05_LedgerLookup.java  ← application (YOUR CODE)
```

### Architecture Diagram

```
┌────────────────────────────────────────────────────────┐
│                  Lab05_LedgerLookup                     │
│                                                        │
│  ┌─────────────────────────┐  ┌──────────────────────┐ │
│  │  HashMap<String,Account>│  │ ArrayList<Transaction>│ │
│  │                         │  │                      │ │
│  │  "ACC-001" → Alice's acct│  │  [0] TXN-001 DEP    │ │
│  │  "ACC-002" → Bob's acct │  │  [1] TXN-002 WDR    │ │
│  │                         │  │  [2] TXN-003 DEP    │ │
│  │  Lookup: O(1) instant   │  │  [3] TXN-004 DEP    │ │
│  └─────────────────────────┘  └──────────────────────┘ │
│                                                        │
│  Processing: for each transaction in ledger:           │
│    1. Look up account via map.get(txn.accountNumber)   │
│    2. Apply deposit or withdrawal                      │
│    3. Record the result                                │
└────────────────────────────────────────────────────────┘
```

---

## 3. Full Code Explanation

### Transaction.java — A Data Class

```java
package com.banking.labs.domain;

public class Transaction {

    private String txnId;
    private String accountNumber;
    private String type;    // "DEPOSIT" or "WITHDRAWAL"
    private double amount;

    public Transaction(String txnId, String accountNumber,
                       String type, double amount) {
        this.txnId = txnId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
    }

    public String getTxnId()           { return txnId; }
    public String getAccountNumber()   { return accountNumber; }
    public String getType()            { return type; }
    public double getAmount()          { return amount; }
}
```

This is a simple data-holding class. Four fields, a constructor, and getters. No logic — just data. (In Lab 10, you will see how Java `record` makes this even shorter.)

---

### ArrayList — The Ledger

```java
import java.util.ArrayList;
import java.util.List;

List<Transaction> ledger = new ArrayList<>();
```

| Concept | Explanation |
|---------|-------------|
| `List<Transaction>` | Variable type — a list that can only hold `Transaction` objects |
| `new ArrayList<>()` | Implementation — a resizable array (the `<>` is the diamond operator) |
| Generics `<Transaction>` | The compiler guarantees only `Transaction` objects go in — no casting needed |

#### Common operations

```java
ledger.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));  // add to end
ledger.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));

ledger.size();        // → 2
ledger.get(0);        // → first Transaction
ledger.isEmpty();     // → false

for (Transaction t : ledger) {   // enhanced for-loop
    System.out.println(t.getTxnId());
}
```

---

### HashMap — The Account Registry

```java
import java.util.HashMap;
import java.util.Map;

Map<String, Account> registry = new HashMap<>();
```

| Concept | Explanation |
|---------|-------------|
| `Map<String, Account>` | Keys are `String` (account numbers), values are `Account` |
| `new HashMap<>()` | Implementation — a hash table for O(1) lookup |

#### Common operations

```java
registry.put("ACC-001", aliceAccount);    // store
registry.put("ACC-002", bobAccount);

Account acc = registry.get("ACC-001");    // retrieve → aliceAccount
registry.containsKey("ACC-003");          // → false
registry.size();                          // → 2

for (String key : registry.keySet()) {    // iterate keys
    Account a = registry.get(key);
    System.out.println(key + " → " + a.getHolderName());
}
```

---

### Lab05_LedgerLookup.java — The Application

```java
package com.banking.labs.collections;

import com.banking.labs.domain.Account;
import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lab05_LedgerLookup {

    public static void main(String[] args) {

        // TODO 1: Create a HashMap<String, Account> called "registry"
        // Add two accounts:
        //   "ACC-001" → new Account("ACC-001", "Alice", 0.00)
        //   "ACC-002" → new Account("ACC-002", "Bob", 0.00)


        // TODO 2: Print the account registry
        // Format: "ACC-001 | Alice   | Balance: 0.00"
        // Use registry.keySet() to iterate


        // TODO 3: Create an ArrayList<Transaction> called "ledger"
        // Add these transactions IN ORDER:
        //   TXN-001 | ACC-001 | DEPOSIT    | 1000.00
        //   TXN-002 | ACC-001 | WITHDRAWAL | 200.00
        //   TXN-003 | ACC-002 | DEPOSIT    | 500.00
        //   TXN-004 | ACC-001 | DEPOSIT    | 300.00


        // TODO 4: Print the ledger
        // Format: "TXN-001 | ACC-001 | DEPOSIT    | +1000.00"
        // Hint: Use + for DEPOSIT, - for WITHDRAWAL


        // TODO 5: Process each transaction
        // For each transaction in the ledger:
        //   1. Look up the account: registry.get(txn.getAccountNumber())
        //   2. If DEPOSIT → account.deposit(amount)
        //      If WITHDRAWAL → account.withdraw(amount)
        //   3. Print: "TXN-001 | ACC-001 | Processed  | Balance: 1000.00"


        // TODO 6: Print final account balances
        // Format: "ACC-001 | Alice   | Balance: 1100.00"
    }
}
```

### Solution Walkthrough

**TODO 1 — Create the registry:**

```java
Map<String, Account> registry = new HashMap<>();
registry.put("ACC-001", new Account("ACC-001", "Alice", 0.00));
registry.put("ACC-002", new Account("ACC-002", "Bob", 0.00));
```

The key is the account number (a `String`). The value is the `Account` object. Lookup by key is instant.

**TODO 3 — Create the ledger:**

```java
List<Transaction> ledger = new ArrayList<>();
ledger.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
ledger.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));
ledger.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 500.00));
ledger.add(new Transaction("TXN-004", "ACC-001", "DEPOSIT", 300.00));
```

Transactions are stored in insertion order. `ArrayList` preserves this order.

**TODO 5 — Process transactions:**

```java
for (Transaction txn : ledger) {
    Account acc = registry.get(txn.getAccountNumber());

    if (txn.getType().equals("DEPOSIT")) {
        acc.deposit(txn.getAmount());
    } else if (txn.getType().equals("WITHDRAWAL")) {
        acc.withdraw(txn.getAmount());
    }

    System.out.printf("%s | %s | Processed  | Balance: %.2f%n",
        txn.getTxnId(), txn.getAccountNumber(), acc.getBalance());
}
```

The `registry.get()` call is **O(1)** — it does not scan the map. Even with millions of accounts, the lookup is instant.

---

## 4. Execution Flow

```
main() starts
    │
    ▼
Create HashMap: "ACC-001" → Alice (0.00), "ACC-002" → Bob (0.00)
    │
    ▼
Print registry (iterate keySet)
    │
    ▼
Create ArrayList with 4 transactions
    │
    ▼
Print ledger (enhanced for-loop)
    │
    ▼
─── Process each transaction ───
TXN-001: get("ACC-001") → Alice → deposit(1000) → balance: 1000.00
TXN-002: get("ACC-001") → Alice → withdraw(200)  → balance: 800.00
TXN-003: get("ACC-002") → Bob   → deposit(500)   → balance: 500.00
TXN-004: get("ACC-001") → Alice → deposit(300)   → balance: 1100.00
    │
    ▼
Print final balances (iterate keySet again)
```

---

## 5. Key Learning Points

- `ArrayList` is a resizable array — it grows automatically as you `add()` elements
- `HashMap` stores key-value pairs — `get(key)` retrieves values in O(1) time
- Generics (`<Transaction>`, `<String, Account>`) ensure type safety — the compiler prevents wrong types
- Always declare variables as the interface type (`List`, `Map`) and instantiate the implementation (`ArrayList`, `HashMap`)
- Enhanced for-loop (`for (X item : collection)`) is the cleanest way to iterate
- `Map.keySet()` returns all keys; use it to iterate over a map

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Declaring `ArrayList` instead of `List` | Limits flexibility — always program to the interface (`List<Transaction>`) |
| Using `==` to compare strings | `txn.getType() == "DEPOSIT"` may fail — always use `.equals()` |
| Forgetting imports | `ArrayList`, `HashMap`, `List`, `Map` must be imported from `java.util` |
| `get()` returns null for missing key | If the account number doesn't exist, `get()` returns `null` — always check |
| Modifying the list while iterating | Causes `ConcurrentModificationException` — collect removals separately |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| `ArrayList<Transaction>` ledger | Transaction journal in a core banking system |
| `HashMap<String, Account>` registry | Account master table indexed by account number |
| O(1) lookup via `map.get()` | Sub-millisecond account retrieval for real-time payments |
| Processing transactions in order | Double-entry bookkeeping — transactions must be applied sequentially |
| Generics for type safety | Preventing a `String` from accidentally entering a `Transaction` list |

In production, the `HashMap` is backed by a database with an index on account number, but the programming model is identical: look up by key, process the value.

---

## 8. Practice Exercises

### Warm-up

**Exercise 5.1**: What is the difference between `List` and `ArrayList`? Which one should you use as the variable type, and which as the implementation?

**Exercise 5.2**: If the registry had 1,000,000 accounts, how long would `registry.get("ACC-001")` take compared to searching an array of 1,000,000 accounts?

### Core

**Exercise 5.3**: Complete all 6 TODOs. Run the test to verify your output matches exactly.

**Exercise 5.4**: Add a fifth transaction: `TXN-005 | ACC-002 | WITHDRAWAL | 100.00`. What is Bob's final balance?

**Exercise 5.5**: Add a third account "ACC-003" for "Carol" with balance 0.00. Add a deposit transaction for her. Print all three final balances.

### Challenge

**Exercise 5.6**: After processing all transactions, count how many transactions each account had. Print: `"ACC-001: 3 transactions, ACC-002: 1 transaction"`.

**Exercise 5.7**: What happens if a transaction references an account number that doesn't exist in the registry? Add a check: if `registry.get()` returns null, print `"ERROR: Account not found"` instead of crashing.

**Exercise 5.8**: Replace the `ArrayList` with a `LinkedList`. Does the output change? Does it matter for this use case? Research when `LinkedList` is preferred over `ArrayList`.

### Bonus

**Exercise 5.9**: Research `Map.entrySet()`. Can you iterate over both keys and values simultaneously? Rewrite the final balance printout using `entrySet()`.

**Exercise 5.10**: Research `Map.getOrDefault()`. How could you use it to handle missing accounts more cleanly than a null check?
