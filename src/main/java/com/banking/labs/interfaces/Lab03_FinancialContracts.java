package com.banking.labs.interfaces;

import com.banking.labs.domain.interfaces.Account;
import com.banking.labs.domain.interfaces.InterestBearing;
import com.banking.labs.domain.interfaces.Taxable;
import com.banking.labs.domain.interfaces.SavingsAccount;
import com.banking.labs.domain.interfaces.CurrentAccount;
import com.banking.labs.domain.interfaces.FixedDepositAccount;

public class Lab03_FinancialContracts {

    public static void main(String[] args) {

        SavingsAccount savings = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
        CurrentAccount current = new CurrentAccount("ACC-002", "Bob", 500.00, 50.00);
        FixedDepositAccount fixed = new FixedDepositAccount("ACC-003", "Carol", 4000.00, 5.5);

        Account[] accounts = { savings, current, fixed };

        System.out.println("=== Financial Contracts Report ===");

        double totalInterest = 0;
        double totalTax = 0;

        for (Account acc : accounts) {

            String interestStr;
            double tax = 0;

            // TODO: Check if the account is InterestBearing
            // If yes, call calculateInterest() and add to totalInterest
            // If no, set interestStr to "N/A"

            // TODO: Check if the account is Taxable
            // If yes, call calculateTax() and add to totalTax

            // Print: "ACC-001 | Alice   | Savings     | Interest: 45.00 | Tax: 4.50"
        }

        System.out.println("------------------------------");
        System.out.printf("Total interest paid: %.2f%n", totalInterest);
        System.out.printf("Total tax collected: %.2f%n", totalTax);
    }
}
