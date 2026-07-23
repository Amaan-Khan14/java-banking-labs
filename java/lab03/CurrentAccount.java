package com.banking.labs.domain;

// TODO: Extend Account, implement Taxable only (NOT InterestBearing)
// Current accounts don't earn interest

public class CurrentAccount extends Account {

    private double monthlyFee;

    public CurrentAccount(String accountNumber, String holderName,
                          double balance, double monthlyFee) {
        super(accountNumber, holderName, balance);
        this.monthlyFee = monthlyFee;
    }

    // TODO: Implement calculateTax()
    // Current accounts pay tax on their monthly fee
    // Return: monthlyFee * 0.10
}
