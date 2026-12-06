package com.mclpd.banking.model.observer;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Concrete Observer 2 (Domain Service): Persistent Audit File Logger.
 *
 * Subscribes to CentralBankLedger and appends every state mutation event
 * to an immutable disk log file (bank_audit.log).
 */
public class AuditFileLoggerObserver implements LedgerObserver {

    private final String logFilePath;

    public AuditFileLoggerObserver(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    @Override
    public synchronized void onLedgerEvent(LedgerEvent event) {
        if (event == null) {
            return;
        }
        try (PrintWriter out = new PrintWriter(new FileWriter(logFilePath, true))) {
            out.println(event.formatLine());
        } catch (IOException ignored) {
            // Non-blocking audit logging; never interrupts core ledger execution
        }
    }

    public String getLogFilePath() {
        return logFilePath;
    }
}
