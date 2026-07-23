package com.banking.tests;

import com.banking.labs.concurrency.Lab09_ConcurrentBanking;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab09_ConcurrentBanking_Test {
    public static void main(String[] args) throws InterruptedException {
        String expected = "=== Concurrent Banking Demo ===\n"
            + "--- Step 1: Race Condition (Unsynchronized) ---\n"
            + "Starting balance: 1000.00\n"
            + "Running 2 threads x 1000 deposits of 1.00 each...\n"
            + "Threads finished.\n"
            + "Expected balance: 3000.00\n"
            + "Result: UNSAFE \u2014 balance is likely less than expected due to thread interference\n"
            + "---\n"
            + "--- Step 2: Fix with synchronized ---\n"
            + "Starting balance: 1000.00\n"
            + "Running 2 threads x 1000 deposits of 1.00 each (synchronized)...\n"
            + "Threads finished.\n"
            + "Expected balance: 3000.00\n"
            + "Actual balance:   3000.00\n"
            + "Status:           THREAD SAFE\n"
            + "---\n"
            + "--- Step 3: Garbage Collection Checkpoint ---\n"
            + "Created 3 temporary accounts.\n"
            + "Set all references to null.\n"
            + "These objects are now eligible for garbage collection.\n"
            + "Called System.gc() \u2014 JVM may or may not collect immediately.";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab09_ConcurrentBanking.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab09 Test ===");
        System.out.println("Expected:\n" + expected);
        System.out.println("Actual:\n" + actual);

        if (expected.equals(actual)) {
            System.out.println("RESULT : PASS");
            System.exit(0);
        } else {
            System.out.println("RESULT : FAIL");
            System.exit(1);
        }
    }
}
