package com.banking.labs.concurrency;

public class Lab09_ConcurrentBanking {

    // Shared mutable state
    private static double unsafeBalance = 1000.00;
    private static double safeBalance = 1000.00;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Concurrent Banking Demo ===");

        // === STEP 1: Race condition ===
        System.out.println("--- Step 1: Race Condition (Unsynchronized) ---");

        // TODO 1: Create a Runnable that deposits 1.00 x 1000 times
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

        // TODO 3: Create a Runnable that deposits 1.00 x 1000 times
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
