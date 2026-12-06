package com.mclpd.banking.model.observer;

/**
 * Behavioral Pattern: Subject Interface.
 *
 * Defines the subscription contract allowing observers to attach, detach,
 * and receive automatic broadcasts without coupling the Subject to concrete observers.
 */
public interface LedgerSubject {
    void attach(LedgerObserver observer);
    void detach(LedgerObserver observer);
    void notifyObservers(LedgerEvent event);
}
