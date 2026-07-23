package com.banking.labs.domain;

public interface InterestBearing {

    double calculateInterest();
    void applyInterest();

    // TODO: Add a default method called estimateYearlyInterest()
    // It should return calculateInterest() * 12
    // This method has a body — a default implementation
    // Every class that implements InterestBearing gets this for free
}
