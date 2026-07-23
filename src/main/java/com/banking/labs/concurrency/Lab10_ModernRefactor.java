package com.banking.labs.concurrency;

import java.util.List;

record TransactionRecord(
    String txnId,
    String accountNumber,
    String type,
    double amount
) {}

public class Lab10_ModernRefactor {

    public static void main(String[] args) {

        List<TransactionRecord> transactions = List.of(
            new TransactionRecord("TXN-001", "ACC-001", "DEPOSIT", 1000.00),
            new TransactionRecord("TXN-002", "ACC-001", "WITHDRAWAL", 200.00),
            new TransactionRecord("TXN-003", "ACC-002", "DEPOSIT", 500.00)
        );

        System.out.println("=== Modern Java Refactor ===");

        System.out.println("--- Records (Java 16+) ---");
        for (TransactionRecord txn : transactions) {
            System.out.printf("%s | %s | %-10s | %.2f%n",
                txn.txnId(), txn.accountNumber(), txn.type(), txn.amount());
        }
        System.out.println("Auto toString: " + transactions.get(0));

        System.out.println("--- Switch Expression (Java 14+) ---");
        for (TransactionRecord txn : transactions) {
            String direction = switch (txn.type()) {
                case "DEPOSIT" -> "CREDIT";
                case "WITHDRAWAL" -> "DEBIT";
                default -> "UNKNOWN";
            };
            System.out.printf("%s | %-10s -> %s%n", txn.txnId(), txn.type(), direction);
        }

        System.out.println("--- Text Blocks (Java 15+) ---");

        String header = """
            +------------------------------+
            |     ACCOUNT STATEMENT        |
            +------------------------------+
            | Account : ACC-001            |
            | Holder  : Alice              |
            | Balance : 1300.00            |
            +------------------------------+""";

        System.out.println(header);

        for (TransactionRecord txn : transactions) {
            System.out.printf("| %-8s %-10s %8.2f |%n",
                txn.txnId(), txn.type(), txn.amount());
        }

        System.out.println("+------------------------------+");
    }
}
