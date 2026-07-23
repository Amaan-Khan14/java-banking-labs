package com.banking.labs.collections;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Lab06_AuditFraud {

    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 150.00));
        transactions.add(new Transaction("TXN-004", "ACC-001", "DEPOSIT", 300.00));
        transactions.add(new Transaction("TXN-005", "ACC-002", "DEPOSIT", 250.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 150.00));
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));

        System.out.println("=== Audit & Fraud Detection ===");

        List<Transaction> sorted = new ArrayList<>(transactions);
        Collections.sort(sorted);

        System.out.println("--- Sorted by Amount (High to Low) ---");
        for (Transaction txn : sorted) {
            System.out.printf("%s | %s | %-10s | %.2f%n",
                txn.getTxnId(), txn.getAccountNumber(), txn.getType(), txn.getAmount());
        }

        System.out.println("--- Fraud Detection ---");
        Set<String> seenIds = new HashSet<>();
        int fraudCount = 0;

        for (Transaction txn : transactions) {
            if (!seenIds.add(txn.getTxnId())) {
                System.out.println("DUPLICATE: " + txn.getTxnId() + " has already been processed!");
                fraudCount++;
            }
        }

        System.out.println("--- Summary ---");
        System.out.printf("Total scanned: %d | Unique IDs: %d | Fraud alerts: %d%n",
            transactions.size(), seenIds.size(), fraudCount);
    }
}
