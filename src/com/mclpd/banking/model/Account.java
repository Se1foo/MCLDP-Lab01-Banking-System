package com.mclpd.banking.model;

/**
 * Domain entity representing a customer bank account.
 * Part of the Model layer.
 */
public class Account {
    private final String accountId;
    private final String holderName;
    private final String rib;
    private double balance;

    public Account(String accountId, String holderName, String rib, double initialBalance) {
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID cannot be empty.");
        }
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Holder name cannot be empty.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.accountId = accountId.trim();
        this.holderName = holderName.trim();
        this.rib = rib != null ? rib.trim() : "";
        this.balance = roundCurrency(initialBalance);
    }

    public String getAccountId() {
        return accountId;
    }

    public String getHolderName() {
        return holderName;
    }

    public String getRib() {
        return rib;
    }

    public synchronized double getBalance() {
        return balance;
    }

    public synchronized void credit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive.");
        }
        this.balance = roundCurrency(this.balance + amount);
    }

    public synchronized void debit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive.");
        }
        if (amount > this.balance) {
            throw new IllegalStateException("Insufficient funds in account " + accountId + ".");
        }
        this.balance = roundCurrency(this.balance - amount);
    }

    private static double roundCurrency(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return accountId + " - " + holderName;
    }
}
