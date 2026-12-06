package com.mclpd.banking.model;

import com.mclpd.banking.model.observer.LedgerEvent;
import com.mclpd.banking.model.observer.LedgerObserver;
import com.mclpd.banking.model.observer.LedgerSubject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Creational Pattern: Singleton.
 * Behavioral Pattern (Concrete Subject): implements LedgerSubject (Observer Pattern).
 *
 * Sits in the Model layer.
 * Serves as the single coordinated source of truth accessed concurrently by
 * three independent channels (ATM, Mobile, Admin) and broadcasts LedgerEvents
 * to all attached LedgerObservers (3 channel controllers and AuditFileLoggerObserver).
 */
public class CentralBankLedger implements LedgerSubject {

    private static volatile CentralBankLedger instance;

    private final Map<String, Account> accounts;
    private final List<String> protocolLogs;
    private final List<LedgerObserver> observers;

    private CentralBankLedger() {
        this.accounts = Collections.synchronizedMap(new LinkedHashMap<>());
        this.protocolLogs = Collections.synchronizedList(new ArrayList<>());
        this.observers = new CopyOnWriteArrayList<>();
    }

    /**
     * Thread-safe global access point using Double-Checked Locking.
     */
    public static CentralBankLedger getInstance() {
        if (instance == null) {
            synchronized (CentralBankLedger.class) {
                if (instance == null) {
                    instance = new CentralBankLedger();
                }
            }
        }
        return instance;
    }

    // -------------------------------------------------------------
    // LedgerSubject Implementation (Observer Pattern)
    // -------------------------------------------------------------

    @Override
    public void attach(LedgerObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(LedgerObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(LedgerEvent event) {
        for (LedgerObserver observer : observers) {
            observer.onLedgerEvent(event);
        }
    }

    // -------------------------------------------------------------
    // Thread-Safe Transactional Operations
    // -------------------------------------------------------------

    public synchronized Account createAccount(String accountId, String holderName, String rib, double initialBalance) {
        if (accounts.containsKey(accountId)) {
            throw new IllegalArgumentException("Account ID already exists: " + accountId);
        }
        Account account = new Account(accountId, holderName, rib, initialBalance);
        accounts.put(account.getAccountId(), account);
        notifyObservers(new LedgerEvent(
                LedgerEvent.EventType.ACCOUNT_CREATED,
                account.getAccountId(),
                initialBalance,
                "Account created: " + account.getAccountId() + " (" + holderName + ")"
        ));
        return account;
    }

    public synchronized Account getAccount(String accountId) {
        Account account = accounts.get(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        return account;
    }

    public synchronized List<Account> getAllAccounts() {
        return Collections.unmodifiableList(new ArrayList<>(accounts.values()));
    }

    public synchronized void deposit(String accountId, double amount) {
        Account acc = getAccount(accountId);
        acc.credit(amount);
        notifyObservers(new LedgerEvent(
                LedgerEvent.EventType.DEPOSIT,
                accountId,
                amount,
                String.format("Deposited %.2f DZD into %s", amount, accountId)
        ));
    }

    public synchronized void withdraw(String accountId, double amount) {
        Account acc = getAccount(accountId);
        acc.debit(amount);
        notifyObservers(new LedgerEvent(
                LedgerEvent.EventType.WITHDRAWAL,
                accountId,
                amount,
                String.format("Withdrew %.2f DZD from %s", amount, accountId)
        ));
    }

    /**
     * Executes an atomic balance transfer between two internal accounts.
     */
    public synchronized void transfer(String sourceId, String targetId, double amount) {
        if (sourceId.equals(targetId)) {
            throw new IllegalArgumentException("Source and destination accounts must be different.");
        }
        Account source = getAccount(sourceId);
        Account target = getAccount(targetId);

        source.debit(amount);
        target.credit(amount);
        notifyObservers(new LedgerEvent(
                LedgerEvent.EventType.TRANSFER,
                sourceId,
                amount,
                String.format("Transferred %.2f DZD from %s to %s", amount, sourceId, targetId)
        ));
    }

    public synchronized void appendProtocolLog(String logEntry) {
        protocolLogs.add(logEntry);
        notifyObservers(new LedgerEvent(
                LedgerEvent.EventType.PROTOCOL_LOGGED,
                null,
                0.0,
                logEntry
        ));
    }

    public synchronized List<String> getProtocolLogs() {
        return Collections.unmodifiableList(new ArrayList<>(protocolLogs));
    }
}
