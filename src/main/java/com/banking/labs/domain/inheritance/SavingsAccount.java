package com.banking.labs.domain.inheritance;

public class SavingsAccount extends BankAccount {

    private double interestRate;

    public SavingsAccount(String accountNumber, String holderName,
                          double balance, double interestRate) {
        super(accountNumber, holderName, balance);
        this.interestRate = interestRate;
    }

    public void applyInterest() {
        balance = balance * (1 + interestRate / 100);
    }

    @Override
    public String getDetails() {
        return String.format("Savings  | %s | %-7s | Balance: %.2f | Rate: %.1f%%",
            getAccountNumber(), getHolderName(), balance, interestRate);
    }
}
