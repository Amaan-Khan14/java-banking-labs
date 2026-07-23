package com.banking.labs.inheritance;

import com.banking.labs.domain.inheritance.BankAccount;
import com.banking.labs.domain.inheritance.SavingsAccount;
import com.banking.labs.domain.inheritance.CurrentAccount;

public class Lab02_InterestDay {

    public static void main(String[] args) {

        // TODO 1: Create a BankAccount[] array of size 3
        // Store a mix of SavingsAccount and CurrentAccount objects:
        //   [0] = SavingsAccount("ACC-001", "Alice", 1000.00, 4.5)
        //   [1] = CurrentAccount("ACC-002", "Bob", 500.00, 200.00)
        //   [2] = SavingsAccount("ACC-003", "Carol", 3000.00, 4.5)


        System.out.println("=== Interest Day ===");

        // TODO 2: Loop through the array and print BEFORE balances
        // Print: "BEFORE : " + account.getDetails()


        System.out.println("------------------------------");
        System.out.println("Applying interest to eligible accounts...");

        // TODO 3: Loop again. For each account:
        //   - Use instanceof to check if it is a SavingsAccount
        //   - If yes, cast it and call applyInterest()


        // TODO 4: Loop and print AFTER balances
        // Print: "AFTER  : " + account.getDetails()


        System.out.println("------------------------------");

        // TODO 5: Calculate and print the total of all balances
        // Print: "Total balances: %.2f"
    }
}
