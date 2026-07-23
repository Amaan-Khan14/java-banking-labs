package com.banking.labs.domain.interfaces;

public class SavingsAccount extends Account implements InterestBearing, Taxable {

    private double interestRate;
    private double taxRate;

    public SavingsAccount(String accountNumber, String holderName,
                          double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
        this.taxRate = 0.10;
    }

    // TODO: Implement calculateInterest()
    // Return: balance * interestRate / 100
    @Override
    public double calculateInterest() {
        // TODO: Implement this method
    }

    // TODO: Implement applyInterest()
    // Add calculateInterest() to balance
    @Override
    public void applyInterest() {
        // TODO: Implement this method
    }

    // TODO: Implement calculateTax()
    // Return: calculateInterest() * taxRate
    @Override
    public double calculateTax() {
        // TODO: Implement this method
    }
}
