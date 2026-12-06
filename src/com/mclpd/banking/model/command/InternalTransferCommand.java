package com.mclpd.banking.model.command;

import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.ChannelType;

/**
 * Concrete Command: Executes an atomic internal transfer between two accounts.
 */
public class InternalTransferCommand extends AbstractBankCommand {
    private final String sourceAccountId;
    private final String targetAccountId;

    public InternalTransferCommand(ChannelType channel, String sourceAccountId, String targetAccountId, double amount) {
        super(channel, amount);
        this.sourceAccountId = sourceAccountId;
        this.targetAccountId = targetAccountId;
    }

    @Override
    public void execute() {
        CentralBankLedger.getInstance().transfer(sourceAccountId, targetAccountId, amount);
        this.executed = true;
    }

    @Override
    public void undo() {
        ensureUndoable();
        CentralBankLedger.getInstance().transfer(targetAccountId, sourceAccountId, amount);
        this.undone = true;
    }

    @Override
    public String getOperationType() {
        return "INTERNAL_XFER";
    }

    @Override
    public String getSummary() {
        return String.format("%.2f DZD: %s -> %s", amount, sourceAccountId, targetAccountId);
    }
}
