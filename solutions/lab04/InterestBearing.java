package com.banking.labs.domain;

public interface InterestBearing {

    double calculateInterest();
    void applyInterest();

    default double estimateYearlyInterest() {
        return calculateInterest() * 12;
    }
}
