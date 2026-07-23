package com.banking.labs.lambdas;

import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.List;

public class Lab07_FeeEngine {

    // TODO 1: Define the FeeRule functional interface
    // It should have one method: double calculateFee(double amount)
    // Annotate it with @FunctionalInterface


    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("TXN-001", "ACC-001", "DEPOSIT", 1000.00));
        transactions.add(new Transaction("TXN-002", "ACC-001", "DEPOSIT", 500.00));

        System.out.println("=== Pluggable Fee Engine ===");

        // TODO 2: Create three FeeRule lambdas
        // standard: amount -> amount * 0.01      (1%)
        // vip:      amount -> 0.0                 (free)
        // premium:  amount -> amount * 0.005     (0.5%)


        // TODO 3: Process transactions with each rule
        // Call processTransactions() three times:
        //   - with standard rule, print "Standard Customer (1.0% fee)"
        //   - with vip rule, print "VIP Customer (0.0% fee)"
        //   - with premium rule, print "Premium Customer (0.5% fee)"
    }

    // TODO 4: Write the processTransactions method
    // static void processTransactions(List<Transaction> txns, FeeRule rule)
    // For each transaction:
    //   fee = rule.calculateFee(txn.getAmount())
    //   net = txn.getAmount() - fee
    //   Print: "TXN-001 | Amount: 1000.00 | Fee: 10.00     | Net: 990.00"
}
