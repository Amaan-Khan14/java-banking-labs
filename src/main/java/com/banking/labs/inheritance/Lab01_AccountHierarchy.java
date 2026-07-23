package com.banking.labs.inheritance;

import com.banking.labs.domain.inheritance.SavingsAccount;
import com.banking.labs.domain.inheritance.CurrentAccount;

public class Lab01_AccountHierarchy {

    public static void main(String[] args) {

        SavingsAccount savings = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
        CurrentAccount current = new CurrentAccount("ACC-002", "Bob", 500.00, 200.00);

        System.out.println("=== Account Hierarchy Demo ===");
        System.out.println(savings.getDetails());
        System.out.println(current.getDetails());

        System.out.println("---");
        savings.deposit(500.00);
        current.deposit(500.00);
        System.out.println("After deposit of 500.00:");
        System.out.printf("Savings  | %s | %-7s | Balance: %.2f%n",
            savings.getAccountNumber(), savings.getHolderName(), savings.getBalance());
        System.out.printf("Current  | %s | %-7s | Balance: %.2f%n",
            current.getAccountNumber(), current.getHolderName(), current.getBalance());

        System.out.println("---");
        savings.applyInterest();
        System.out.println("After applying interest (savings only):");
        System.out.printf("Savings  | %s | %-7s | Balance: %.2f%n",
            savings.getAccountNumber(), savings.getHolderName(), savings.getBalance());
    }
}
