package com.mclpd.banking.model.command;

import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.observer.LedgerEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Behavioral Pattern: Command Invoker.
 *
 * Sits in the Model layer.
 * Executes BankCommand instances, records an audit history across all channels,
 * and maintains an undo stack enabling transactional rollback.
 */
public class TransactionInvoker {

    private final List<BankCommand> commandHistory;
    private final Deque<BankCommand> undoStack;
    private final AtomicInteger idSequence;

    public TransactionInvoker() {
        this.commandHistory = new ArrayList<>();
        this.undoStack = new ArrayDeque<>();
        this.idSequence = new AtomicInteger(100);
    }

    public synchronized BankCommand execute(BankCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null.");
        }
        command.execute();
        String cmdId = "CMD-" + idSequence.incrementAndGet();
        command.setCommandId(cmdId);
        commandHistory.add(command);
        undoStack.push(command);
        CentralBankLedger.getInstance().notifyObservers(new LedgerEvent(
                LedgerEvent.EventType.COMMAND_EXECUTED,
                null,
                command.getAmount(),
                "[" + command.getChannel() + "] " + cmdId + " executed: " + command.getSummary()
        ));
        return command;
    }

    public synchronized BankCommand undoLast() {
        if (undoStack.isEmpty()) {
            throw new IllegalStateException("No reversible transactions remaining in undo stack.");
        }
        BankCommand lastCommand = undoStack.peek();
        lastCommand.undo();
        undoStack.pop();
        CentralBankLedger.getInstance().notifyObservers(new LedgerEvent(
                LedgerEvent.EventType.COMMAND_UNDONE,
                null,
                lastCommand.getAmount(),
                "Rolled back " + lastCommand.getCommandId() + " (" + lastCommand.getOperationType() + ")"
        ));
        return lastCommand;
    }

    public synchronized List<BankCommand> getHistory() {
        return Collections.unmodifiableList(new ArrayList<>(commandHistory));
    }

    public synchronized boolean canUndo() {
        return !undoStack.isEmpty();
    }
}
