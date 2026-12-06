package com.mclpd.banking.model.command;

import com.mclpd.banking.model.ChannelType;
import java.time.LocalDateTime;

/**
 * Shared base implementation for concrete BankCommand classes.
 */
public abstract class AbstractBankCommand implements BankCommand {
    private String commandId;
    private final ChannelType channel;
    protected final double amount;
    private final LocalDateTime timestamp;
    protected boolean executed;
    protected boolean undone;

    protected AbstractBankCommand(ChannelType channel, double amount) {
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero.");
        }
        this.channel = channel;
        this.amount = Math.round(amount * 100.0) / 100.0;
        this.timestamp = LocalDateTime.now();
        this.executed = false;
        this.undone = false;
    }

    @Override
    public String getCommandId() {
        return commandId;
    }

    @Override
    public void setCommandId(String commandId) {
        this.commandId = commandId;
    }

    @Override
    public ChannelType getChannel() {
        return channel;
    }

    @Override
    public double getAmount() {
        return amount;
    }

    @Override
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public boolean isUndone() {
        return undone;
    }

    protected void ensureUndoable() {
        if (!executed) {
            throw new IllegalStateException("Cannot undo a command that was not executed.");
        }
        if (undone) {
            throw new IllegalStateException("Command has already been rolled back.");
        }
    }
}
