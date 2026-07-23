package com.banking.tests;

import com.banking.labs.lambdas.Lab07_FeeEngine;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Lab07_FeeEngine_Test {
    public static void main(String[] args) {
        String expected = "=== Pluggable Fee Engine ===\n"
            + "--- Standard Customer (1.0% fee) ---\n"
            + "TXN-001 | Amount: 1000.00 | Fee: 10.00     | Net: 990.00\n"
            + "TXN-002 | Amount: 500.00  | Fee: 5.00      | Net: 495.00\n"
            + "--- VIP Customer (0.0% fee) ---\n"
            + "TXN-001 | Amount: 1000.00 | Fee: 0.00      | Net: 1000.00\n"
            + "TXN-002 | Amount: 500.00  | Fee: 0.00      | Net: 500.00\n"
            + "--- Premium Customer (0.5% fee) ---\n"
            + "TXN-001 | Amount: 1000.00 | Fee: 5.00      | Net: 995.00\n"
            + "TXN-002 | Amount: 500.00  | Fee: 2.50      | Net: 497.50";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));

        try {
            Lab07_FeeEngine.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String actual = buffer.toString().trim();

        System.out.println("=== Lab07 Test ===");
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
