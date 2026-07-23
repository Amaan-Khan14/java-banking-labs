package com.banking.tests;

import com.banking.labs.inheritance.Lab02_InterestDay;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab02_InterestDay_Test {
    public static void main(String[] args) {
        String expected = "=== Interest Day ===\n"
            + "BEFORE : Savings  | ACC-001 | Alice   | Balance: 1000.00 | Rate: 4.5%\n"
            + "BEFORE : Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00\n"
            + "BEFORE : Savings  | ACC-003 | Carol   | Balance: 3000.00 | Rate: 4.5%\n"
            + "------------------------------\n"
            + "Applying interest to eligible accounts...\n"
            + "AFTER  : Savings  | ACC-001 | Alice   | Balance: 1045.00 | Rate: 4.5%\n"
            + "AFTER  : Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00\n"
            + "AFTER  : Savings  | ACC-003 | Carol   | Balance: 3135.00 | Rate: 4.5%\n"
            + "------------------------------\n"
            + "Total balances: 4680.00";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab02_InterestDay.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab02 Test ===");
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
