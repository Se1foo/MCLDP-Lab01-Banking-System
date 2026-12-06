package com.mclpd.banking.model.observer;

/**
 * Behavioral Pattern: Observer Interface.
 *
 * Implemented by all subscribers (channel controllers, fraud monitor, file logger)
 * that react automatically to CentralBankLedger state changes.
 */
public interface LedgerObserver {
    void onLedgerEvent(LedgerEvent event);
}
