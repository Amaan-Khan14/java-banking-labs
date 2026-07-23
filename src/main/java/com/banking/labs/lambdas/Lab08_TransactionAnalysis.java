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

        // TODO 1: Create a Consumer<Transaction> that prints each transaction
        // Format: "TXN-001 | ACC-001 | DEPOSIT    | 1500.00"
        // Then call transactions.forEach(printer)
        // Header: "--- All Transactions (Consumer + forEach) ---"


        System.out.println("--- Suspicious Transactions (Predicate: amount > 1000) ---");

        // TODO 2: Create a Predicate<Transaction> called "isSuspicious"
        // It should return true if txn.getAmount() > 1000.00
        // Loop through transactions, test each one with isSuspicious.test(txn)
        // If true, print: "[FLAGGED] TXN-001 | 1500.00"


        System.out.println("--- Category Mapping (Function) ---");

        // TODO 3: Create a Function<Transaction, String> called "categoriser"
        // It should return:
        //   "LARGE " + type   if amount >= 1000
        //   "MEDIUM " + type  if amount >= 500
        //   "SMALL " + type   otherwise
        // Loop through transactions, apply categoriser, print:
        //   "TXN-001 -> LARGE DEPOSIT"
    }
}
