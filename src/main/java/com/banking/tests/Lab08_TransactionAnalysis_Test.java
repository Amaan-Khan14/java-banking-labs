package com.banking.tests;

import com.banking.labs.lambdas.Lab08_TransactionAnalysis;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab08_TransactionAnalysis_Test {
    public static void main(String[] args) {
        String expected = "=== Transaction Analysis ===\n"
            + "--- All Transactions (Consumer + forEach) ---\n"
            + "TXN-001 | ACC-001 | DEPOSIT    | 1500.00\n"
            + "TXN-002 | ACC-001 | WITHDRAWAL | 200.00\n"
            + "TXN-003 | ACC-002 | DEPOSIT    | 800.00\n"
            + "TXN-004 | ACC-001 | DEPOSIT    | 5000.00\n"
            + "TXN-005 | ACC-002 | WITHDRAWAL | 300.00\n"
            + "--- Suspicious Transactions (Predicate: amount > 1000) ---\n"
            + "[FLAGGED] TXN-001 | 1500.00\n"
            + "[FLAGGED] TXN-004 | 5000.00\n"
            + "--- Category Mapping (Function) ---\n"
            + "TXN-001 \u2192 LARGE DEPOSIT\n"
            + "TXN-002 \u2192 SMALL WITHDRAWAL\n"
            + "TXN-003 \u2192 MEDIUM DEPOSIT\n"
            + "TXN-004 \u2192 LARGE DEPOSIT\n"
            + "TXN-005 \u2192 SMALL WITHDRAWAL";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab08_TransactionAnalysis.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab08 Test ===");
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
