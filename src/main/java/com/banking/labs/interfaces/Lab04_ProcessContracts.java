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

        // TODO 1: Create an InterestBearing[] array
        // Store ONLY savings and fixed (current does NOT implement InterestBearing)
        // InterestBearing[] eligible = { savings, fixed };


        System.out.println("=== Interest Processing Pipeline ===");

        double totalYearly = 0;

        // TODO 2: Loop through the InterestBearing[] array
        // For each account, call:
        //   - calculateInterest()    (abstract method)
        //   - estimateYearlyInterest()  (default method)
        // Print: "ACC-001 | Alice   | Monthly: 45.00   | Yearly: 540.00"
        //
        // HINT: You need the account number and holder name.
        //       Cast to Account to access getAccountNumber() and getHolderName().


        System.out.println("------------------------------");
        System.out.printf("Total yearly projection: %.2f%n", totalYearly);
        System.out.println("------------------------------");

        // TODO 3: Apply interest to each account
        // Call applyInterest(), then print the new balance
        // Print: "ACC-001 | Alice   | New balance: 1045.00"
    }
}
