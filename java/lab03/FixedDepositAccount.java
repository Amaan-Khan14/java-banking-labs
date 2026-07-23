package com.banking.labs.domain;

// TODO: Extend Account, implement InterestBearing only (NOT Taxable)
// Fixed deposits are tax-free

public class FixedDepositAccount extends Account {

    private double interestRate;

    public FixedDepositAccount(String accountNumber, String holderName,
                               double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
    }

    // TODO: Implement calculateInterest() and applyInterest()
    // No tax — this class does NOT implement Taxable
}
