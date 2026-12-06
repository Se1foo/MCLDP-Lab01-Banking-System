package com.mclpd.banking.model.observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Behavioral Pattern (Observer): Event payload published by the Subject
 * whenever the shared banking ledger changes state.
 */
public class LedgerEvent {

    public enum EventType {
        ACCOUNT_CREATED,
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER,
        COMMAND_EXECUTED,
        COMMAND_UNDONE,
        PROTOCOL_LOGGED
    }

    private final EventType type;
    private final String accountId;
    private final double amount;
    private final String message;
    private final LocalDateTime timestamp;

    public LedgerEvent(EventType type, String accountId, double amount, String message) {
        this.type = type;
        this.accountId = accountId;
        this.amount = amount;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public EventType getType() {
        return type;
    }

    public String getAccountId() {
        return accountId;
    }

    public double getAmount() {
        return amount;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String formatLine() {
        String ts = timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return String.format("[%s] %-16s | %s", ts, type.name(), message);
    }
}
