package com.banking.labs.domain;

public class SavingsAccount extends BankAccount {

    private double interestRate;

    // TODO: Write the constructor
    // It must accept accountNumber, holderName, balance, AND interestRate
    // Call super(...) for the first three, then set interestRate


    // TODO: Write applyInterest()
    // Multiply balance by (1 + interestRate / 100)
    // e.g. 4.5% rate on 1500.00 -> 1500.00 * 1.045 = 1567.50


    // TODO: Override getDetails() to include the interest rate
    // Format: "Savings  | ACC-001 | Alice   | Balance: 1000.00 | Rate: 4.5%"
}
