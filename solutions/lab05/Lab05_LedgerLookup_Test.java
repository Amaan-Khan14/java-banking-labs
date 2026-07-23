package com.banking.tests;

import com.banking.labs.collections.Lab05_LedgerLookup;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab05_LedgerLookup_Test {
    public static void main(String[] args) {
        String expected = "=== Account Registry ===\n"
            + "ACC-001 | Alice   | Balance: 0.00\n"
            + "ACC-002 | Bob     | Balance: 0.00\n"
            + "=== Transaction Ledger ===\n"
            + "TXN-001 | ACC-001 | DEPOSIT    | +1000.00\n"
            + "TXN-002 | ACC-001 | WITHDRAWAL | -200.00\n"
            + "TXN-003 | ACC-002 | DEPOSIT    | +500.00\n"
            + "TXN-004 | ACC-001 | DEPOSIT    | +300.00\n"
            + "=== Processing Transactions ===\n"
            + "TXN-001 | ACC-001 | Processed  | Balance: 1000.00\n"
            + "TXN-002 | ACC-001 | Processed  | Balance: 800.00\n"
            + "TXN-003 | ACC-002 | Processed  | Balance: 500.00\n"
            + "TXN-004 | ACC-001 | Processed  | Balance: 1100.00\n"
            + "=== Final Account Balances ===\n"
            + "ACC-001 | Alice   | Balance: 1100.00\n"
            + "ACC-002 | Bob     | Balance: 500.00";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab05_LedgerLookup.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab05 Test ===");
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
