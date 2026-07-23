package com.banking.labs.domain.inheritance;

public class SavingsAccount extends BankAccount {

    private double interestRate;

    public SavingsAccount(String accountNumber, String holderName,
                          double balance, double interestRate) {
        // TODO: Write the constructor
        // It must accept accountNumber, holderName, balance, AND interestRate
        // Call super(...) for the first three, then set interestRate
    }

    public void applyInterest() {
        // TODO: Write applyInterest()
        // Multiply balance by (1 + interestRate / 100)
        // e.g. 4.5% rate on 1500.00 -> 1500.00 * 1.045 = 1567.50
    }

    @Override
    public String getDetails() {
        // TODO: Override getDetails() to include the interest rate
        // Format: "Savings  | ACC-001 | Alice   | Balance: 1000.00 | Rate: 4.5%"
    }
}
