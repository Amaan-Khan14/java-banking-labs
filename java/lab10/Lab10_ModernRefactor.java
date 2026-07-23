package com.banking.labs.concurrency;

import java.util.List;

// TODO 1: Define TransactionRecord as a record
// Fields: String txnId, String accountNumber, String type, double amount


public class Lab10_ModernRefactor {

    public static void main(String[] args) {

        // Create transactions using the record
        List<TransactionRecord> transactions = List.of(
            new TransactionRecord("TXN-001", "ACC-001", "DEPOSIT", 1000.00),
            new TransactionRecord("TXN-002", "ACC-001", "WITHDRAWAL", 200.00),
            new TransactionRecord("TXN-003", "ACC-002", "DEPOSIT", 500.00)
        );

        System.out.println("=== Modern Java Refactor ===");

        // TODO 2: Print records using accessor methods
        // Remember: records use txnId() not getTxnId()
        // Also print toString() of the first record
        // Header: "--- Records (Java 16+) ---"


        System.out.println("--- Switch Expression (Java 14+) ---");

        // TODO 3: Use a switch expression to categorise each transaction
        // DEPOSIT -> "CREDIT", WITHDRAWAL -> "DEBIT"
        // Print: "TXN-001 | DEPOSIT    -> CREDIT"


        System.out.println("--- Text Blocks (Java 15+) ---");

        // TODO 4: Build a formatted statement using a text block
        // Header and footer are static text block lines
        // Transaction lines are dynamic (use formatted() or printf)
        //
        // Expected:
        // +------------------------------+
        // |     ACCOUNT STATEMENT        |
        // +------------------------------+
        // | Account : ACC-001            |
        // | Holder  : Alice              |
        // | Balance : 1300.00            |
        // +------------------------------+
        // | TXN-001  DEPOSIT     1000.00 |
        // | TXN-002  WITHDRAWAL   200.00 |
        // | TXN-003  DEPOSIT      500.00 |
        // +------------------------------+
    }
}
