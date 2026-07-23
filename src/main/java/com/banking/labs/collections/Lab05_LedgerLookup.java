package com.banking.labs.collections;

import com.banking.labs.domain.interfaces.Account;
import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Lab05_LedgerLookup {

    public static void main(String[] args) {

        Map<String, Account> registry = new LinkedHashMap<>();
        registry.put("ACC-001", new Account("ACC-001", "Alice", 0.00));
        registry.put("ACC-002", new Account("ACC-002", "Bob", 0.00));

        System.out.println("=== Account Registry ===");
        for (String key : registry.keySet()) {
            Account acc = registry.get(key);
            System.out.printf("%s | %-7s | Balance: %.2f%n",
                acc.getAccountNumber(), acc.getHolderName(), acc.getBalance());
        }

        List<Transaction> ledger = new ArrayList<>();
        ledger.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
        ledger.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));
        ledger.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 500.00));
        ledger.add(new Transaction("TXN-004", "ACC-001", "DEPOSIT", 300.00));

        System.out.println("=== Transaction Ledger ===");
        for (Transaction txn : ledger) {
            String sign = txn.getType().equals("DEPOSIT") ? "+" : "-";
            System.out.printf("%s | %s | %-10s | %s%.2f%n",
                txn.getTxnId(), txn.getAccountNumber(), txn.getType(), sign, txn.getAmount());
        }

        System.out.println("=== Processing Transactions ===");
        for (Transaction txn : ledger) {
            Account acc = registry.get(txn.getAccountNumber());

            if (txn.getType().equals("DEPOSIT")) {
                acc.deposit(txn.getAmount());
            } else if (txn.getType().equals("WITHDRAWAL")) {
                acc.withdraw(txn.getAmount());
            }

            System.out.printf("%s | %s | %-10s | Balance: %.2f%n",
                txn.getTxnId(), txn.getAccountNumber(), "Processed", acc.getBalance());
        }

        System.out.println("=== Final Account Balances ===");
        for (String key : registry.keySet()) {
            Account acc = registry.get(key);
            System.out.printf("%s | %-7s | Balance: %.2f%n",
                acc.getAccountNumber(), acc.getHolderName(), acc.getBalance());
        }
    }
}
