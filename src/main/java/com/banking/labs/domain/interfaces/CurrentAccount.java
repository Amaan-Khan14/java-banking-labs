package com.banking.labs.domain.interfaces;

public class CurrentAccount extends Account implements Taxable {

    private double monthlyFee;

    public CurrentAccount(String accountNumber, String holderName,
                          double balance, double monthlyFee) {
        super(accountNumber, holderName, balance);
        this.monthlyFee = monthlyFee;
    }

    @Override
    public double calculateTax() {
        return monthlyFee * 0.10;
    }
}
