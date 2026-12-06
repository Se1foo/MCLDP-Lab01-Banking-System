package com.mclpd.banking.model.adapter;

/**
 * Structural Pattern: Target Interface.
 *
 * Defines the clean domain-level contract expected by the banking Model and Commands
 * for executing and reversing external interbank transfers.
 */
public interface InterbankGateway {
    TransferResult sendExternalTransfer(String sourceRib, String targetRib, double amountDzd);
    TransferResult reverseExternalTransfer(String sourceRib, String targetRib, double amountDzd);
}
