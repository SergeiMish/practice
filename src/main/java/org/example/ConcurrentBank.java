package org.example;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentBank {

    private final Map<Long, BankAccount> accounts = new ConcurrentHashMap<>();
    private long nextId = 1;

    private synchronized long getNextId() {
        return nextId++;
    }

   public BankAccount createAccount(long initialBalance) {
     long id = getNextId();
    BankAccount account = new BankAccount(id);
    account.deposit(initialBalance);
    accounts.put(id, account);
    return account;
}

    public void transfer(BankAccount from, BankAccount to, long amount) throws InsufficientFundsException {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Счет не найден");
        }

        if (from.getAccountId() == to.getAccountId()) {
            throw new IllegalArgumentException("Нельзя переводить самому себе");
        }

        if (from.getAccountId() < to.getAccountId()) {
            synchronized (from) {
                synchronized (to) {
                    from.withdraw(amount);
                    to.deposit(amount);
                }
            }
        } else {
            synchronized (to) {
                synchronized (from) {
                    from.withdraw(amount);
                    to.deposit(amount);
                }
            }
        }
    }

    public static class InsufficientFundsException extends Exception {
        public InsufficientFundsException(String message) {
            super(message);
        }
    }

    public long getTotalBalance() {
        long total = 0;
        for (BankAccount account : accounts.values()) {
            total += account.getBalance();
        }
        return total;
    }
}