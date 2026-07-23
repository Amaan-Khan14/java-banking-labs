package com.banking.tests;

import com.banking.labs.concurrency.Lab10_ModernRefactor;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab10_ModernRefactor_Test {
    public static void main(String[] args) {
        String expected = "=== Modern Java Refactor ===\n"
            + "--- Records (Java 16+) ---\n"
            + "TXN-001 | ACC-001 | DEPOSIT    | 1000.00\n"
            + "TXN-002 | ACC-001 | WITHDRAWAL | 200.00\n"
            + "TXN-003 | ACC-002 | DEPOSIT    | 500.00\n"
            + "Auto toString: TransactionRecord[txnId=TXN-001, accountNumber=ACC-001, type=DEPOSIT, amount=1000.0]\n"
            + "--- Switch Expression (Java 14+) ---\n"
            + "TXN-001 | DEPOSIT    -> CREDIT\n"
            + "TXN-002 | WITHDRAWAL -> DEBIT\n"
            + "TXN-003 | DEPOSIT    -> CREDIT\n"
            + "--- Text Blocks (Java 15+) ---\n"
            + "+------------------------------+\n"
            + "|     ACCOUNT STATEMENT        |\n"
            + "+------------------------------+\n"
            + "| Account : ACC-001            |\n"
            + "| Holder  : Alice              |\n"
            + "| Balance : 1300.00            |\n"
            + "+------------------------------+\n"
            + "| TXN-001  DEPOSIT     1000.00 |\n"
            + "| TXN-002  WITHDRAWAL   200.00 |\n"
            + "| TXN-003  DEPOSIT      500.00 |\n"
            + "+------------------------------+";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab10_ModernRefactor.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab10 Test ===");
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
