package com.banking.tests;

import com.banking.labs.collections.Lab06_AuditFraud;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab06_AuditFraud_Test {
    public static void main(String[] args) {
        String expected = "=== Audit & Fraud Detection ===\n"
            + "--- Sorted by Amount (High to Low) ---\n"
            + "TXN-001 | ACC-001 | DEPOSIT    | 1000.00\n"
            + "TXN-001 | ACC-001 | DEPOSIT    | 1000.00\n"
            + "TXN-004 | ACC-001 | DEPOSIT    | 300.00\n"
            + "TXN-005 | ACC-002 | DEPOSIT    | 250.00\n"
            + "TXN-002 | ACC-001 | WITHDRAWAL | 200.00\n"
            + "TXN-003 | ACC-002 | DEPOSIT    | 150.00\n"
            + "TXN-003 | ACC-002 | DEPOSIT    | 150.00\n"
            + "--- Fraud Detection ---\n"
            + "DUPLICATE: TXN-003 has already been processed!\n"
            + "DUPLICATE: TXN-001 has already been processed!\n"
            + "--- Summary ---\n"
            + "Total scanned: 7 | Unique IDs: 5 | Fraud alerts: 2";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab06_AuditFraud.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab06 Test ===");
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
