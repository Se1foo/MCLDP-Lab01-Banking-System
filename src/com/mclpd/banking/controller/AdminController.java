package com.mclpd.banking.controller;

import com.mclpd.banking.model.Account;
import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.command.BankCommand;
import com.mclpd.banking.model.command.TransactionInvoker;
import com.mclpd.banking.model.observer.LedgerEvent;
import com.mclpd.banking.model.observer.LedgerObserver;
import com.mclpd.banking.view.AdminFrame;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller 3 (MVC Controller Layer): Admin Back-Office Controller.
 * Implements LedgerObserver (Observer Pattern) to refresh live tables,
 * command audit history, and ISO-8583 wire logs.
 */
public class AdminController implements LedgerObserver {

    private final AdminFrame view;
    private final TransactionInvoker invoker;
    private final CentralBankLedger ledger;
    private int nextAccountNumber = 105;

    public AdminController(AdminFrame view, TransactionInvoker invoker) {
        this.view = view;
        this.invoker = invoker;
        this.ledger = CentralBankLedger.getInstance();

        this.view.addCreateAccountListener(e -> handleCreateAccount());
        this.view.addUndoListener(e -> handleUndo());

        this.ledger.attach(this);
        refreshView();
    }

    @Override
    public void onLedgerEvent(LedgerEvent event) {
        SwingUtilities.invokeLater(this::refreshView);
    }

    private void handleCreateAccount() {
        String id = view.getNewAccountId();
        String holder = view.getNewHolderName();
        String balanceStr = view.getNewInitialBalance();

        if (id.isEmpty() || holder.isEmpty()) {
            view.setStatus("Account ID and Holder name are required.", true);
            return;
        }
        try {
            double initialBalance = Double.parseDouble(balanceStr);
            String generatedRib = String.format("00799999000%06d", nextAccountNumber);
            ledger.createAccount(id, holder, generatedRib, initialBalance);
            view.clearNewAccountFields("ACC-" + (nextAccountNumber++));
            view.setStatus("Account created: " + id + " (" + holder + ")", false);
        } catch (NumberFormatException ex) {
            view.setStatus("Invalid initial balance amount.", true);
        } catch (Exception ex) {
            view.setStatus(ex.getMessage(), true);
        }
    }

    private void handleUndo() {
        try {
            BankCommand undone = invoker.undoLast();
            view.setStatus("Rolled back " + undone.getCommandId() + " (" + undone.getOperationType() + ")", false);
        } catch (Exception ex) {
            view.setStatus("Rollback failed: " + ex.getMessage(), true);
        }
    }

    private void refreshView() {
        List<Object[]> accountRows = new ArrayList<>();
        for (Account acc : ledger.getAllAccounts()) {
            accountRows.add(new Object[]{
                    acc.getAccountId(),
                    acc.getHolderName(),
                    acc.getRib(),
                    String.format("%.2f", acc.getBalance())
            });
        }
        view.setAccountsRows(accountRows);

        List<Object[]> cmdRows = new ArrayList<>();
        for (BankCommand cmd : invoker.getHistory()) {
            cmdRows.add(new Object[]{
                    cmd.getCommandId(),
                    cmd.getChannel().name(),
                    cmd.getOperationType(),
                    cmd.getSummary(),
                    cmd.isUndone() ? "UNDONE" : "EXECUTED"
            });
        }
        view.setCommandRows(cmdRows, invoker.canUndo());
        view.setProtocolLogs(ledger.getProtocolLogs());
    }
}
