package com.banking.labs.collections;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Lab06_AuditFraud {

    public static void main(String[] args) {

        // Create transactions (includes duplicates for fraud detection)
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 150.00));
        transactions.add(new Transaction("TXN-004", "ACC-001", "DEPOSIT", 300.00));
        transactions.add(new Transaction("TXN-005", "ACC-002", "DEPOSIT", 250.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 150.00));   // FRAUD
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));  // FRAUD

        System.out.println("=== Audit & Fraud Detection ===");

        // TODO 1: Sort the list by amount (descending)
        // Call: Collections.sort(transactions)
        // Then print each transaction in sorted order
        // Format: "TXN-001 | ACC-001 | DEPOSIT    | 1000.00"


        System.out.println("--- Fraud Detection ---");

        // TODO 2: Detect duplicate transaction IDs using a HashSet
        // For each transaction in the ORIGINAL (unsorted) order:
        //   - Try to add txnId to a Set<String>
        //   - If add() returns false, it's a duplicate
        //   - Print: "DUPLICATE: TXN-003 has already been processed!"
        // Count the number of fraud alerts


        // TODO 3: Print summary
        // Format: "Total scanned: 7 | Unique IDs: 5 | Fraud alerts: 2"
    }
}
