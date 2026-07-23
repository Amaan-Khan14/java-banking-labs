package com.banking.tests;

import com.banking.labs.inheritance.Lab01_AccountHierarchy;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab01_AccountHierarchy_Test {
    public static void main(String[] args) {
        String expected = "=== Account Hierarchy Demo ===\n"
            + "Savings  | ACC-001 | Alice   | Balance: 1000.00 | Rate: 4.5%\n"
            + "Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00\n"
            + "---\n"
            + "After deposit of 500.00:\n"
            + "Savings  | ACC-001 | Alice   | Balance: 1500.00\n"
            + "Current  | ACC-002 | Bob     | Balance: 1000.00\n"
            + "---\n"
            + "After applying interest (savings only):\n"
            + "Savings  | ACC-001 | Alice   | Balance: 1567.50";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab01_AccountHierarchy.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab01 Test ===");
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
