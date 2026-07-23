package com.banking.tests;

import com.banking.labs.interfaces.Lab04_ProcessContracts;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab04_ProcessContracts_Test {
    public static void main(String[] args) {
        String expected = "=== Interest Processing Pipeline ===\n"
            + "ACC-001 | Alice   | Monthly: 45.00   | Yearly: 540.00\n"
            + "ACC-003 | Carol   | Monthly: 220.00  | Yearly: 2640.00\n"
            + "------------------------------\n"
            + "Total yearly projection: 3180.00\n"
            + "------------------------------\n"
            + "=== After applying interest ===\n"
            + "ACC-001 | Alice   | New balance: 1045.00\n"
            + "ACC-003 | Carol   | New balance: 4220.00";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab04_ProcessContracts.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab04 Test ===");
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
