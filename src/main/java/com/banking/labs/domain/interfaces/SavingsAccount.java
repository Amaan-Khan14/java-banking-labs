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

    @Override
    public double calculateInterest() {
        return balance * interestRate / 100;
    }

    @Override
    public void applyInterest() {
        balance += calculateInterest();
    }

    @Override
    public double calculateTax() {
        return calculateInterest() * taxRate;
    }
}
