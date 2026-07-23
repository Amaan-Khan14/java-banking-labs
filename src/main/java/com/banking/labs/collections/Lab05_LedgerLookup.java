package com.banking.labs.collections;

import com.banking.labs.domain.interfaces.Account;
import com.banking.labs.domain.Transaction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Lab05_LedgerLookup {

    public static void main(String[] args) {

        // TODO 1: Create a HashMap<String, Account> called "registry"
        // Add two accounts:
        //   "ACC-001" -> new Account("ACC-001", "Alice", 0.00)
        //   "ACC-002" -> new Account("ACC-002", "Bob", 0.00)


        // TODO 2: Print the account registry
        // Format: "ACC-001 | Alice   | Balance: 0.00"
        // Use registry.keySet() to iterate


        // TODO 3: Create an ArrayList<Transaction> called "ledger"
        // Add these transactions IN ORDER:
        //   TXN-001 | ACC-001 | DEPOSIT    | 1000.00
        //   TXN-002 | ACC-001 | WITHDRAWAL | 200.00
        //   TXN-003 | ACC-002 | DEPOSIT    | 500.00
        //   TXN-004 | ACC-001 | DEPOSIT    | 300.00


        // TODO 4: Print the ledger
        // Format: "TXN-001 | ACC-001 | DEPOSIT    | +1000.00"
        // Hint: Use + for DEPOSIT, - for WITHDRAWAL


        // TODO 5: Process each transaction
        // For each transaction in the ledger:
        //   1. Look up the account: registry.get(txn.getAccountNumber())
        //   2. If DEPOSIT -> account.deposit(amount)
        //      If WITHDRAWAL -> account.withdraw(amount)
        //   3. Print: "TXN-001 | ACC-001 | Processed  | Balance: 1000.00"


        // TODO 6: Print final account balances
        // Format: "ACC-001 | Alice   | Balance: 1100.00"
    }
}
