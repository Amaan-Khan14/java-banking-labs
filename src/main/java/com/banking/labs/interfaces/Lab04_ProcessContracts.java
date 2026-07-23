package com.banking.labs.interfaces;

import com.banking.labs.domain.interfaces.InterestBearing;
import com.banking.labs.domain.interfaces.Account;
import com.banking.labs.domain.interfaces.SavingsAccount;
import com.banking.labs.domain.interfaces.CurrentAccount;
import com.banking.labs.domain.interfaces.FixedDepositAccount;

public class Lab04_ProcessContracts {

    public static void main(String[] args) {

        SavingsAccount savings = new SavingsAccount("ACC-001", "Alice", 1000.00, 4.5);
        CurrentAccount current = new CurrentAccount("ACC-002", "Bob", 500.00, 50.00);
        FixedDepositAccount fixed = new FixedDepositAccount("ACC-003", "Carol", 4000.00, 5.5);

        InterestBearing[] eligible = { savings, fixed };

        System.out.println("=== Interest Processing Pipeline ===");

        double totalYearly = 0;

        for (InterestBearing ib : eligible) {
            Account acc = (Account) ib;
            double monthly = ib.calculateInterest();
            double yearly = ib.estimateYearlyInterest();

            System.out.printf("%s | %-7s | Monthly: %-8.2f| Yearly: %.2f%n",
                acc.getAccountNumber(), acc.getHolderName(), monthly, yearly);

            totalYearly += yearly;
        }

        System.out.println("------------------------------");
        System.out.printf("Total yearly projection: %.2f%n", totalYearly);
        System.out.println("------------------------------");

        System.out.println("=== After applying interest ===");
        for (InterestBearing ib : eligible) {
            ib.applyInterest();
            Account acc = (Account) ib;
            System.out.printf("%s | %-7s | New balance: %.2f%n",
                acc.getAccountNumber(), acc.getHolderName(), acc.getBalance());
        }
    }
}
