package com.banking.labs.domain.interfaces;

// TODO: Define the InterestBearing interface
// An interface is like a contract — it declares methods but does NOT implement them.
//
// Define two methods:
//   double calculateInterest()  — returns the interest amount this account earns
//   void applyInterest()        — applies the interest to the balance

public interface InterestBearing {

    double calculateInterest();
    void applyInterest();

    default double estimateYearlyInterest() {
        return calculateInterest() * 12;
    }
}
