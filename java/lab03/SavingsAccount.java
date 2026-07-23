package com.banking.labs.domain;

// TODO: Make SavingsAccount extend Account AND implement both interfaces
// public class SavingsAccount extends Account implements InterestBearing, Taxable {

public class SavingsAccount extends Account {

    private double interestRate;   // e.g. 4.5 means 4.5%
    private double taxRate;        // e.g. 0.10 means 10% tax on interest

    public SavingsAccount(String accountNumber, String holderName,
                          double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
        this.taxRate = 0.10;   // 10% tax on interest earned
    }

    // TODO: Implement calculateInterest()
    // Return: balance * interestRate / 100


    // TODO: Implement applyInterest()
    // Add calculateInterest() to balance


    // TODO: Implement calculateTax()
    // Return: calculateInterest() * taxRate
}
