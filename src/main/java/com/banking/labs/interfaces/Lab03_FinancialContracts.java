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
            String type;

            if (acc instanceof SavingsAccount) {
                type = "Savings";
            } else if (acc instanceof CurrentAccount) {
                type = "Current";
            } else if (acc instanceof FixedDepositAccount) {
                type = "FixedDep";
            } else {
                type = "Unknown";
            }

            if (acc instanceof InterestBearing) {
                InterestBearing ib = (InterestBearing) acc;
                double interest = ib.calculateInterest();
                interestStr = String.format("%.2f", interest);
                totalInterest += interest;
            } else {
                interestStr = "N/A";
            }

            if (acc instanceof Taxable) {
                Taxable t = (Taxable) acc;
                tax = t.calculateTax();
                totalTax += tax;
            }

            System.out.printf("%s | %-7s | %-11s | Interest: %-6s| Tax: %.2f%n",
                acc.getAccountNumber(), acc.getHolderName(), type, interestStr, tax);
        }

        System.out.println("------------------------------");
        System.out.printf("Total interest paid: %.2f%n", totalInterest);
        System.out.printf("Total tax collected: %.2f%n", totalTax);
    }
}
