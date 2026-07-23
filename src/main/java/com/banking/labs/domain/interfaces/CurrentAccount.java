package com.banking.labs.domain.interfaces;

public class CurrentAccount extends Account implements Taxable {

    private double monthlyFee;

    public CurrentAccount(String accountNumber, String holderName,
                          double balance, double monthlyFee) {
        super(accountNumber, holderName, balance);
        this.monthlyFee = monthlyFee;
    }

    // TODO: Implement calculateTax()
    // Current accounts pay tax on their monthly fee
    // Return: monthlyFee * 0.10
    @Override
    public double calculateTax() {
        // TODO: Implement this method
    }
}
