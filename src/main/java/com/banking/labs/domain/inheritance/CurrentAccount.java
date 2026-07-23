package com.banking.labs.domain.inheritance;

public class CurrentAccount extends BankAccount {

    private double overdraftLimit;

    public CurrentAccount(String accountNumber, String holderName,
                          double balance, double overdraftLimit) {
        // TODO: Write the constructor
        // Accept accountNumber, holderName, balance, overdraftLimit
        // Call super(...) for the first three
    }

    @Override
    public void withdraw(double amount) {
        // TODO: Override withdraw()
        // CurrentAccount allows going negative, but only up to -overdraftLimit
        // So: if (balance - amount >= -overdraftLimit) allow the withdrawal
    }

    @Override
    public String getDetails() {
        // TODO: Override getDetails()
        // Format: "Current  | ACC-002 | Bob     | Balance: 500.00  | Overdraft: 200.00"
    }
}
