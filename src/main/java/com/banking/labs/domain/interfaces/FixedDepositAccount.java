package com.banking.labs.domain.interfaces;

public class FixedDepositAccount extends Account implements InterestBearing {

    private double interestRate;

    public FixedDepositAccount(String accountNumber, String holderName,
                               double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
    }

    // TODO: Implement calculateInterest() and applyInterest()
    // No tax — this class does NOT implement Taxable
    @Override
    public double calculateInterest() {
        // TODO: Implement this method
    }

    @Override
    public void applyInterest() {
        // TODO: Implement this method
    }
}
