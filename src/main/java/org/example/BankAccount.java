package org.example;

public class BankAccount {

    private final long accountId;
    private long balance;

    public BankAccount(long accountId) {
        this.accountId = accountId;
    }

    public synchronized void deposit(long amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

    public synchronized void withdraw(long amount) {
            if (balance - amount < 0) {
                throw new IllegalStateException("Insufficient funds");
            }
            balance -= amount;
        }

    public long getBalance() {
        return balance;
    }

    public long getAccountId() {
        return accountId;
    }
}
