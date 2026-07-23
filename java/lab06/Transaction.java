package com.banking.labs.domain;

// TODO: Make Transaction implement Comparable<Transaction>
// public class Transaction implements Comparable<Transaction> {

public class Transaction implements Comparable<Transaction> {

    private String txnId;
    private String accountNumber;
    private String type;
    private double amount;

    public Transaction(String txnId, String accountNumber,
                       String type, double amount) {
        this.txnId = txnId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
    }

    public String getTxnId()         { return txnId; }
    public String getAccountNumber() { return accountNumber; }
    public String getType()          { return type; }
    public double getAmount()        { return amount; }

    // TODO: Implement compareTo(Transaction other)
    // Sort DESCENDING by amount (highest first)
    // Return positive if THIS amount > OTHER amount
    // Return negative if THIS amount < OTHER amount
    // Return 0 if equal
    //
    // HINT: For descending order, subtract OTHER from THIS:
    //   return Double.compare(other.amount, this.amount);
}
