package com.banking.labs.concurrency;

public class Lab09_ConcurrentBanking {

    private static double unsafeBalance = 1000.00;
    private static double safeBalance = 1000.00;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Concurrent Banking Demo ===");

        System.out.println("--- Step 1: Race Condition (Unsynchronized) ---");

        Runnable unsafeTask = () -> {
            for (int i = 0; i < 1000; i++) {
                unsafeBalance += 1.0;
            }
        };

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
        System.out.println("Result: UNSAFE \u2014 balance is likely less than expected due to thread interference");

        System.out.println("---");
        System.out.println("--- Step 2: Fix with synchronized ---");

        Runnable safeTask = () -> {
            for (int i = 0; i < 1000; i++) {
                synchronized (Lab09_ConcurrentBanking.class) {
                    safeBalance += 1.0;
                }
            }
        };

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

        System.out.println("---");
        System.out.println("--- Step 3: Garbage Collection Checkpoint ---");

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
        System.out.println("Called System.gc() \u2014 JVM may or may not collect immediately.");
    }
}
