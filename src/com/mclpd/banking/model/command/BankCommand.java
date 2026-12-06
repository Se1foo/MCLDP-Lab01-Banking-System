package com.mclpd.banking.model.command;

import com.mclpd.banking.model.ChannelType;
import java.time.LocalDateTime;

/**
 * Behavioral Pattern: Command Interface.
 *
 * Sits in the Model layer.
 * Encapsulates every financial transaction as a self-contained object with
 * execution, rollback (undo), channel metadata, and audit details.
 */
public interface BankCommand {
    void execute();
    void undo();

    String getCommandId();
    void setCommandId(String id);
    ChannelType getChannel();
    String getOperationType();
    String getSummary();
    double getAmount();
    LocalDateTime getTimestamp();
    boolean isUndone();
}
