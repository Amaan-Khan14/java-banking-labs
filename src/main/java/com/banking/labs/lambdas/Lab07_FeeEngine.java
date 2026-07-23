package com.banking.labs.lambdas;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.List;

public class Lab07_FeeEngine {

    @FunctionalInterface
    interface FeeRule {
        double calculateFee(double amount);
    }

    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "DEPOSIT", 500.00));

        System.out.println("=== Pluggable Fee Engine ===");

        FeeRule standard = amount -> amount * 0.01;
        FeeRule vip      = amount -> 0.0;
        FeeRule premium  = amount -> amount * 0.005;

        System.out.println("--- Standard Customer (1.0% fee) ---");
        processTransactions(transactions, standard);

        System.out.println("--- VIP Customer (0.0% fee) ---");
        processTransactions(transactions, vip);

        System.out.println("--- Premium Customer (0.5% fee) ---");
        processTransactions(transactions, premium);
    }

    static void processTransactions(List<Transaction> txns, FeeRule rule) {
        for (Transaction txn : txns) {
            double fee = rule.calculateFee(txn.getAmount());
            double net = txn.getAmount() - fee;
            System.out.printf("%s | Amount: %-7.2f | Fee: %-9.2f | Net: %.2f%n",
                txn.getTxnId(), txn.getAmount(), fee, net);
        }
    }
}
