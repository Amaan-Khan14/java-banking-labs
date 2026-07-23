package com.banking.labs.domain.inheritance;

public class CurrentAccount extends BankAccount {

    private double overdraftLimit;

    public CurrentAccount(String accountNumber, String holderName,
                          double balance, double overdraftLimit) {
        super(accountNumber, holderName, balance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) {
        if (amount > 0 && (balance - amount) >= -overdraftLimit) {
            balance -= amount;
        }
    }

    @Override
    public String getDetails() {
        return String.format("Current  | %s | %-7s | Balance: %.2f  | Overdraft: %.2f",
            getAccountNumber(), getHolderName(), balance, overdraftLimit);
    }
}
