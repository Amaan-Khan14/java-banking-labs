package com.banking.labs.domain.interfaces;

public class FixedDepositAccount extends Account implements InterestBearing {

    private double interestRate;

    public FixedDepositAccount(String accountNumber, String holderName,
                               double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
    }

    @Override
    public double calculateInterest() {
        return balance * interestRate / 100;
    }

    @Override
    public void applyInterest() {
        balance += calculateInterest();
    }
}
