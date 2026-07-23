# Lab 09 — Concurrent Banking (Threads + Synchronization)

This lab introduces **multithreading** — the source of the hardest bugs in banking software. You will create threads that deposit money simultaneously into a shared account, observe a **race condition**, and then fix it with `synchronized`.

---

## How to Run This Lab

### Option A — Raw JDK (`javac` + `java`)

```bash
# Compile all Java files for this lab
javac -d out \
  src/main/java/com/banking/labs/concurrency/Lab09_ConcurrentBanking.java

# Run the application
java -cp out com.banking.labs.concurrency.Lab09_ConcurrentBanking

# Compile and run the test
javac -d out src/test/java/com/banking/tests/Lab09_ConcurrentBanking_Test.java
java -cp out com.banking.tests.Lab09_ConcurrentBanking_Test
```

### Option B — Maven

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.banking.labs.concurrency.Lab09_ConcurrentBanking"

# Run the test
mvn exec:java -Dexec.mainClass="com.banking.tests.Lab09_ConcurrentBanking_Test"
```

---

## 1. Project Overview

When two customers deposit money into the **same account** at the **same millisecond**, what happens? If the code is not designed for concurrency, deposits can be **lost**. This is called a **race condition**, and it has caused real-world banking disasters.

This lab demonstrates:
1. The problem: two threads depositing simultaneously without protection
2. The fix: `synchronized` blocks that let only one thread modify the balance at a time
3. A brief look at **garbage collection** — what happens to objects no longer referenced

### Expected Output

```
=== Concurrent Banking Demo ===
--- Step 1: Race Condition (Unsynchronized) ---
Starting balance: 1000.00
Running 2 threads x 1000 deposits of 1.00 each...
Threads finished.
Expected balance: 3000.00
Result: UNSAFE — balance is likely less than expected due to thread interference
---
--- Step 2: Fix with synchronized ---
Starting balance: 1000.00
Running 2 threads x 1000 deposits of 1.00 each (synchronized)...
Threads finished.
Expected balance: 3000.00
Actual balance:   3000.00
Status:           THREAD SAFE
---
--- Step 3: Garbage Collection Checkpoint ---
Created 3 temporary accounts.
Set all references to null.
These objects are now eligible for garbage collection.
Called System.gc() — JVM may or may not collect immediately.
```

> **Note:** The unsynchronized balance in Step 1 is non-deterministic — it changes every run. Add a `System.out.println("Unsafe balance: " + unsafeBalance)` in your code to see the actual (wrong) value in the console.

### What problem this solves

In high-frequency trading and real-time payment systems, thousands of operations hit the same account per second. Without proper synchronization, money disappears. Understanding threading is essential for any banking engineer.

### Concepts taught

- Creating threads with `Thread` and `Runnable`
- Starting threads with `.start()` and waiting with `.join()`
- Race conditions — why shared mutable state is dangerous
- `synchronized` blocks for mutual exclusion
- Object reachability and garbage collection eligibility

---

## 2. Project Structure

```
com.banking.labs
└── concurrency/
     └── Lab09_ConcurrentBanking.java   ← application (YOUR CODE)
```

### Architecture Diagram

```
RACE CONDITION (unsafe):

  Thread-1                    Thread-2
     │                           │
  read balance (1000)         read balance (1000)  ← SAME old value!
     │                           │
  compute 1000+1=1001         compute 1000+1=1001
     │                           │
  write 1001                  write 1001           ← One deposit LOST!
     │                           │

SYNCHRONIZED (safe):

  Thread-1                    Thread-2
     │                           │
  ┌──────────────┐               │
  │ LOCK acquired │              │ (waiting...)
  │ read 1000     │              │
  │ write 1001    │              │
  │ LOCK released │              │
  └──────────────┘               │
     │                       ┌──────────────┐
     │                       │ LOCK acquired │
     │                       │ read 1001     │
     │                       │ write 1002    │
     │                       │ LOCK released │
     │                       └──────────────┘
```

---

## 3. Full Code Explanation

### Creating Threads

There are two common ways to create a thread:

```java
// Option 1: Implement Runnable (preferred)
Runnable task = () -> {
    for (int i = 0; i < 1000; i++) {
        account.deposit(1.0);
    }
};
Thread t1 = new Thread(task);
Thread t2 = new Thread(task);

t1.start();   // begins running in a new thread
t2.start();

t1.join();    // wait for t1 to finish (block main thread)
t2.join();    // wait for t2 to finish
```

| Method | What it does |
|--------|-------------|
| `new Thread(runnable)` | Creates a thread (does not start it) |
| `.start()` | Begins execution in a new thread |
| `.join()` | Blocks the calling thread until this one finishes |
| `Thread.sleep(ms)` | Pauses the current thread (static method) |

---

### The Race Condition

```java
// UNSAFE deposit method
public void deposit(double amount) {
    balance = balance + amount;  // NOT atomic!
}
```

`balance = balance + amount` looks like one operation, but the CPU does three:
1. **Read** `balance` from memory
2. **Add** `amount`
3. **Write** result back to memory

If Thread-1 reads `balance` (1000) and then Thread-2 also reads `balance` (still 1000) before Thread-1 writes, both compute `1001`, and the second write overwrites the first. **One deposit is lost.**

This is called a **race condition** — the result depends on which thread "wins the race" to read/write.

---

### The Fix: synchronized

```java
// SAFE deposit method
public synchronized void deposit(double amount) {
    balance = balance + amount;
}
```

The `synchronized` keyword creates a **lock** (monitor). Only one thread can execute a synchronized method on the same object at a time. If Thread-1 holds the lock, Thread-2 **waits** until Thread-1 releases it.

| Step | Thread-1 | Thread-2 |
|------|----------|----------|
| 1 | Acquire lock | Tries to acquire lock → **BLOCKED** |
| 2 | Read balance (1000) | (waiting) |
| 3 | Write balance (1001) | (waiting) |
| 4 | Release lock | Acquires lock |
| 5 | (done) | Read balance (1001) |
| 6 | (done) | Write balance (1002) |

No deposits are lost.

#### synchronized block (alternative)

```java
public void deposit(double amount) {
    synchronized (this) {     // lock on this specific object
        balance = balance + amount;
    }
}
```

This is more flexible — you can lock on any object and synchronise only the critical section, not the entire method.

---

### Garbage Collection Checkpoint

```java
Account temp1 = new Account("TEMP-1", "Temp1", 0);
Account temp2 = new Account("TEMP-2", "Temp2", 0);
Account temp3 = new Account("TEMP-3", "Temp3", 0);

temp1 = null;  // no references → eligible for GC
temp2 = null;
temp3 = null;

System.gc();   // suggest collection (not guaranteed)
```

When no variable references an object, the JVM's **garbage collector** can reclaim its memory. `System.gc()` is a **hint**, not a command — the JVM decides when to actually collect.

Key GC concepts:
- An object is **reachable** if some variable can access it
- An object is **unreachable** when all references are removed
- The GC automatically finds unreachable objects and frees their memory
- You never manually free memory in Java (unlike C/C++)

---

### Lab09_ConcurrentBanking.java — The Application

```java
package com.banking.labs.concurrency;

public class Lab09_ConcurrentBanking {

    // Shared mutable state
    private static double unsafeBalance = 1000.00;
    private static double safeBalance = 1000.00;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Concurrent Banking Demo ===");

        // === STEP 1: Race condition ===
        System.out.println("--- Step 1: Race Condition (Unsynchronized) ---");

        // TODO 1: Create a Runnable that deposits 1.00 × 1000 times
        // into unsafeBalance WITHOUT synchronization
        // Runnable unsafeTask = () -> { ... }


        // TODO 2: Create two threads with unsafeTask
        // Start both, join both
        // Print: "Starting balance: 1000.00"
        //        "Running 2 threads x 1000 deposits of 1.00 each..."
        //        "Threads finished."
        //        "Expected balance: 3000.00"
        //        "Result: UNSAFE — balance is likely less than expected due to thread interference"


        // === STEP 2: Synchronized fix ===
        System.out.println("---");
        System.out.println("--- Step 2: Fix with synchronized ---");

        // TODO 3: Create a Runnable that deposits 1.00 × 1000 times
        // into safeBalance WITH a synchronized block
        // Runnable safeTask = () -> {
        //     for (int i = 0; i < 1000; i++) {
        //         synchronized (Lab09_ConcurrentBanking.class) {
        //             safeBalance += 1.0;
        //         }
        //     }
        // };


        // TODO 4: Create two threads with safeTask
        // Start both, join both
        // Print: "Starting balance: 1000.00"
        //        "Running 2 threads x 1000 deposits of 1.00 each (synchronized)..."
        //        "Threads finished."
        //        "Expected balance: 3000.00"
        //        "Actual balance:   3000.00"
        //        "Status:           THREAD SAFE"


        // === STEP 3: GC Checkpoint ===
        System.out.println("---");
        System.out.println("--- Step 3: Garbage Collection Checkpoint ---");

        // TODO 5: Create 3 temporary Account objects, then null them
        // Print the GC checkpoint messages
    }
}
```

### Solution Walkthrough

**TODO 1 — Unsynchronized task:**

```java
Runnable unsafeTask = () -> {
    for (int i = 0; i < 1000; i++) {
        unsafeBalance += 1.0;   // RACE CONDITION!
    }
};
```

**TODO 2 — Run unsynchronized:**

```java
System.out.printf("Starting balance: %.2f%n", unsafeBalance);
System.out.println("Running 2 threads x 1000 deposits of 1.00 each...");

Thread t1 = new Thread(unsafeTask);
Thread t2 = new Thread(unsafeTask);
t1.start();
t2.start();
t1.join();
t2.join();

System.out.println("Threads finished.");
System.out.println("Expected balance: 3000.00");
System.out.println("Result: UNSAFE — balance is likely less than expected due to thread interference");
```

**TODO 3 — Synchronized task:**

```java
Runnable safeTask = () -> {
    for (int i = 0; i < 1000; i++) {
        synchronized (Lab09_ConcurrentBanking.class) {
            safeBalance += 1.0;
        }
    }
};
```

**TODO 4 — Run synchronized:**

```java
System.out.printf("Starting balance: %.2f%n", safeBalance);
System.out.println("Running 2 threads x 1000 deposits of 1.00 each (synchronized)...");

Thread t3 = new Thread(safeTask);
Thread t4 = new Thread(safeTask);
t3.start();
t4.start();
t3.join();
t4.join();

System.out.println("Threads finished.");
System.out.println("Expected balance: 3000.00");
System.out.printf("Actual balance:   %.2f%n", safeBalance);
System.out.println("Status:           THREAD SAFE");
```

**TODO 5 — GC checkpoint:**

```java
Object temp1 = new Object();
Object temp2 = new Object();
Object temp3 = new Object();

System.out.println("Created 3 temporary accounts.");
temp1 = null;
temp2 = null;
temp3 = null;
System.out.println("Set all references to null.");
System.out.println("These objects are now eligible for garbage collection.");
System.gc();
System.out.println("Called System.gc() — JVM may or may not collect immediately.");
```

---

## 4. Execution Flow

```
main() starts
    │
    ▼
─── Step 1: Unsynchronized ───
Create unsafeTask (1000 × deposit 1.0)
Start Thread-1 and Thread-2
    Thread-1: reads unsafeBalance, adds 1.0, writes back
    Thread-2: SAME (interleaves with Thread-1)
    → Some deposits are overwritten (LOST)
join() — wait for both to finish
Print expected (3000) and "UNSAFE" warning
    │
    ▼
─── Step 2: Synchronized ───
Create safeTask (1000 × deposit 1.0, but inside synchronized block)
Start Thread-3 and Thread-4
    Thread-3: acquires lock → read → write → release lock
    Thread-4: WAITS → acquires lock → read → write → release lock
    → No deposits lost
join() — wait for both to finish
Print expected (3000) and actual (3000) → "THREAD SAFE"
    │
    ▼
─── Step 3: GC Checkpoint ───
Create 3 objects, null all references
Call System.gc()
Print GC messages
```

---

## 5. Key Learning Points

- Threads run concurrently — the OS switches between them unpredictably
- Shared mutable state + concurrency = **race conditions**
- `balance = balance + amount` is NOT atomic — it is read, add, write (3 steps)
- `synchronized` ensures only one thread executes a block at a time (mutual exclusion)
- `.start()` begins a thread; `.join()` waits for it to finish
- Objects with no live references become **unreachable** → eligible for **garbage collection**
- `System.gc()` is a hint, not a guarantee — the JVM decides

---

## 6. Common Mistakes

| Mistake | Why It Happens |
|---------|----------------|
| Calling `.run()` instead of `.start()` | `.run()` executes in the current thread (no concurrency) — always use `.start()` |
| Forgetting `.join()` | Main thread prints results before threads finish — balance is wrong |
| Synchronizing on different objects | Each thread locks a different monitor — no mutual exclusion |
| Synchronizing too much | Over-synchronisation kills performance — lock only the critical section |
| Expecting `System.gc()` to collect immediately | It is a hint — the JVM may delay collection |
| Using `double` for money in real code | Floating-point precision + concurrency = disaster — use `BigDecimal` in production |

---

## 7. Real-World Mapping

| Code Concept | Real-World Banking |
|-------------|-------------------|
| Race condition on shared balance | Double-spending in payment systems |
| `synchronized` block | Database row-level locking for account updates |
| `Thread` + `Runnable` | Worker threads in a transaction processing engine |
| `.join()` for coordination | Batch job waiting for all shards to complete |
| Garbage collection | Session objects cleaned up after customer logs out |
| `System.gc()` hint | Tuning JVM for low-latency trading (G1, ZGC collectors) |

The 2012 Knight Capital disaster ($440M loss in 45 minutes) was caused by a concurrency bug. Thread safety is not optional in financial systems.

---

## 8. Practice Exercises

### Warm-up

**Exercise 9.1**: In the race condition diagram above, trace what happens if Thread-1 completes all three steps (read, add, write) before Thread-2 starts. Is there still a problem? Why does this rarely happen?

**Exercise 9.2**: What is the difference between `.start()` and `.run()`? Try calling `.run()` instead of `.start()` — what happens to the balance?

### Core

**Exercise 9.3**: Complete all 5 TODOs. Run the test to verify. Then add `System.out.println("Unsafe: " + unsafeBalance)` to see the actual (wrong) value.

**Exercise 9.4**: Change the number of iterations from 1000 to 10000. Is the unsynchronized balance further from expected? Why?

**Exercise 9.5**: Replace the `synchronized` block with `synchronized` on `this` instead of the class. Does it still work? What object is being locked?

### Challenge

**Exercise 9.6**: Replace `synchronized` with `AtomicInteger` (or `AtomicReference<Double>`). Research `AtomicInteger.incrementAndGet()`. How does it achieve thread safety without locks?

**Exercise 9.7**: Create 4 threads instead of 2. Does the synchronized version still produce the correct result? What about the unsynchronized version?

**Exercise 9.8**: Add a `Thread.sleep(1)` inside the unsynchronized loop. Does this make the race condition more or less likely? Why?

### Bonus

**Exercise 9.9**: Research `ReentrantLock` from `java.util.concurrent.locks`. How is it different from `synchronized`? What advantages does it offer (tryLock, fairness, interruptibility)?

**Exercise 9.10**: Research JVM garbage collectors (Serial, Parallel, G1, ZGC). Which one would you choose for a low-latency trading system? Why does GC pause time matter in banking?
