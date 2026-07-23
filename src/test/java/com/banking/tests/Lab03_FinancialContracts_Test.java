package com.banking.tests;

import com.banking.labs.interfaces.Lab03_FinancialContracts;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab03_FinancialContracts_Test {
    public static void main(String[] args) {
        String expected = "=== Financial Contracts Report ===\n"
            + "ACC-001 | Alice   | Savings     | Interest: 45.00 | Tax: 4.50\n"
            + "ACC-002 | Bob     | Current     | Interest: N/A   | Tax: 5.00\n"
            + "ACC-003 | Carol   | FixedDep    | Interest: 220.00| Tax: 0.00\n"
            + "------------------------------\n"
            + "Total interest paid: 265.00\n"
            + "Total tax collected: 9.50";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab03_FinancialContracts.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab03 Test ===");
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
