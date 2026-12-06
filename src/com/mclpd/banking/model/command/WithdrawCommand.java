package com.mclpd.banking.model.command;

import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.ChannelType;

/**
 * Concrete Command: Withdraws funds from a customer account.
 */
public class WithdrawCommand extends AbstractBankCommand {
    private final String accountId;

    public WithdrawCommand(ChannelType channel, String accountId, double amount) {
        super(channel, amount);
        this.accountId = accountId;
    }

    @Override
    public void execute() {
        CentralBankLedger.getInstance().withdraw(accountId, amount);
        this.executed = true;
    }

    @Override
    public void undo() {
        ensureUndoable();
        CentralBankLedger.getInstance().deposit(accountId, amount);
        this.undone = true;
    }

    @Override
    public String getOperationType() {
        return "WITHDRAWAL";
    }

    @Override
    public String getSummary() {
        return String.format("Withdraw %.2f DZD <- %s", amount, accountId);
    }
}
