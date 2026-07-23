package com.banking.labs.inheritance;

import com.banking.labs.domain.inheritance.BankAccount;
import com.banking.labs.domain.inheritance.SavingsAccount;
import com.banking.labs.domain.inheritance.CurrentAccount;

public class Lab02_InterestDay {

    public static void main(String[] args) {

        BankAccount[] accounts = new BankAccount[3];
        accounts[0] = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
        accounts[1] = new CurrentAccount("ACC-002", "Bob", 500.00, 200.00);
        accounts[2] = new SavingsAccount("ACC-003", "Carol", 3000.00, 4.5);

        System.out.println("=== Interest Day ===");

        for (int i = 0; i < accounts.length; i++) {
            System.out.println("BEFORE : " + accounts[i].getDetails());
        }

        System.out.println("------------------------------");
        System.out.println("Applying interest to eligible accounts...");

        for (int i = 0; i < accounts.length; i++) {
            if (accounts[i] instanceof SavingsAccount) {
                SavingsAccount sa = (SavingsAccount) accounts[i];
                sa.applyInterest();
            }
        }

        for (int i = 0; i < accounts.length; i++) {
            System.out.println("AFTER  : " + accounts[i].getDetails());
        }

        System.out.println("------------------------------");

        double total = 0;
        for (int i = 0; i < accounts.length; i++) {
            total += accounts[i].getBalance();
        }
        System.out.printf("Total balances: %.2f%n", total);
    }
}
