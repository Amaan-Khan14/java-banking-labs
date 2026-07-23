package com.banking.labs.lambdas;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Lab08_TransactionAnalysis {

    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1500.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "WITHDRAWAL", 200.00));
        transactions.add(new Transaction("TXN-003", "ACC-002", "DEPOSIT", 800.00));
        transactions.add(new Transaction("TXN-004", "ACC-001", "DEPOSIT", 5000.00));
        transactions.add(new Transaction("TXN-005", "ACC-002", "WITHDRAWAL", 300.00));

        System.out.println("=== Transaction Analysis ===");

        System.out.println("--- All Transactions (Consumer + forEach) ---");

        Consumer<Transaction> printer = txn ->
            System.out.printf("%s | %s | %-10s | %.2f%n",
                txn.getTxnId(), txn.getAccountNumber(),
                txn.getType(), txn.getAmount());

        transactions.forEach(printer);

        System.out.println("--- Suspicious Transactions (Predicate: amount > 1000) ---");

        Predicate<Transaction> isSuspicious = txn -> txn.getAmount() > 1000.00;

        for (Transaction txn : transactions) {
            if (isSuspicious.test(txn)) {
                System.out.printf("[FLAGGED] %s | %.2f%n",
                    txn.getTxnId(), txn.getAmount());
            }
        }

        System.out.println("--- Category Mapping (Function) ---");

        Function<Transaction, String> categoriser = txn -> {
            double amt = txn.getAmount();
            String size = amt >= 1000 ? "LARGE" : amt >= 500 ? "MEDIUM" : "SMALL";
            return size + " " + txn.getType();
        };

        for (Transaction txn : transactions) {
            String category = categoriser.apply(txn);
            System.out.println(txn.getTxnId() + " \u2192 " + category);
        }
    }
}
