package com.mclpd.banking.model.command;

import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.ChannelType;

/**
 * Concrete Command: Deposits funds into a customer account.
 */
public class DepositCommand extends AbstractBankCommand {
    private final String accountId;

    public DepositCommand(ChannelType channel, String accountId, double amount) {
        super(channel, amount);
        this.accountId = accountId;
    }

    @Override
    public void execute() {
        CentralBankLedger.getInstance().deposit(accountId, amount);
        this.executed = true;
    }

    @Override
    public void undo() {
        ensureUndoable();
        CentralBankLedger.getInstance().withdraw(accountId, amount);
        this.undone = true;
    }

    @Override
    public String getOperationType() {
        return "DEPOSIT";
    }

    @Override
    public String getSummary() {
        return String.format("Deposit %.2f DZD -> %s", amount, accountId);
    }
}
