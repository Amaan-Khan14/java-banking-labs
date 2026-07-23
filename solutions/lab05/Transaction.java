package com.banking.labs.domain;

public class Transaction implements Comparable<Transaction> {

    private String txnId;
    private String accountNumber;
    private String type;    // "DEPOSIT" or "WITHDRAWAL"
    private double amount;

    public Transaction(String txnId, String accountNumber,
                       String type, double amount) {
        this.txnId = txnId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
    }

    public String getTxnId()           { return txnId; }
    public String getAccountNumber()   { return accountNumber; }
    public String getType()            { return type; }
    public double getAmount()          { return amount; }

    @Override
    public int compareTo(Transaction other) {
        return Double.compare(other.amount, this.amount);
    }
}
