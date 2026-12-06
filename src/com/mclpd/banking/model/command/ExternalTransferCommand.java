package com.mclpd.banking.model.command;

import com.mclpd.banking.model.Account;
import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.ChannelType;
import com.mclpd.banking.model.adapter.InterbankGateway;
import com.mclpd.banking.model.adapter.TransferResult;

/**
 * Concrete Command: Executes an external interbank transfer via the InterbankGateway Adapter.
 * Demonstrates the cooperation of Singleton, Adapter, and Command patterns.
 */
public class ExternalTransferCommand extends AbstractBankCommand {
    private final String sourceAccountId;
    private final String targetRib;
    private final InterbankGateway interbankGateway;
    private String sourceRib;
    private String externalRef;

    public ExternalTransferCommand(ChannelType channel, String sourceAccountId,
                                   String targetRib, double amount, InterbankGateway interbankGateway) {
        super(channel, amount);
        if (targetRib == null || targetRib.trim().isEmpty()) {
            throw new IllegalArgumentException("Target RIB cannot be empty.");
        }
        this.sourceAccountId = sourceAccountId;
        this.targetRib = targetRib.trim();
        this.interbankGateway = interbankGateway;
    }

    @Override
    public void execute() {
        CentralBankLedger ledger = CentralBankLedger.getInstance();
        Account sourceAccount = ledger.getAccount(sourceAccountId);
        this.sourceRib = sourceAccount.getRib();

        // Reserve funds immediately from the shared Singleton ledger
        ledger.withdraw(sourceAccountId, amount);

        // Transmit via Adapter to legacy ISO-8583 network
        TransferResult result = interbankGateway.sendExternalTransfer(sourceRib, targetRib, amount);
        if (!result.isSuccess()) {
            // Rollback reserved funds if clearing house rejects the packet
            ledger.deposit(sourceAccountId, amount);
            throw new IllegalStateException(result.getMessage());
        }

        this.externalRef = result.getReferenceCode();
        this.executed = true;
    }

    @Override
    public void undo() {
        ensureUndoable();
        TransferResult reversal = interbankGateway.reverseExternalTransfer(sourceRib, targetRib, amount);
        if (!reversal.isSuccess()) {
            throw new IllegalStateException("External reversal rejected: " + reversal.getMessage());
        }
        CentralBankLedger.getInstance().deposit(sourceAccountId, amount);
        this.undone = true;
    }

    @Override
    public String getOperationType() {
        return "EXTERNAL_ISO";
    }

    @Override
    public String getSummary() {
        String refPart = externalRef != null ? " [" + externalRef + "]" : "";
        return String.format("%.2f DZD: %s -> RIB:%s%s", amount, sourceAccountId, targetRib, refPart);
    }
}
