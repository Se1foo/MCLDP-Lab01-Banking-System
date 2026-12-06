package com.mclpd.banking.controller;

import com.mclpd.banking.model.Account;
import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.ChannelType;
import com.mclpd.banking.model.adapter.InterbankGateway;
import com.mclpd.banking.model.command.BankCommand;
import com.mclpd.banking.model.command.ExternalTransferCommand;
import com.mclpd.banking.model.command.InternalTransferCommand;
import com.mclpd.banking.model.command.TransactionInvoker;
import com.mclpd.banking.model.observer.LedgerEvent;
import com.mclpd.banking.model.observer.LedgerObserver;
import com.mclpd.banking.view.MobileFrame;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller 2 (MVC Controller Layer): Mobile Banking Channel Controller.
 * Implements LedgerObserver (Observer Pattern) to refresh MobileFrame
 * automatically whenever CentralBankLedger changes.
 */
public class MobileController implements LedgerObserver {

    private final MobileFrame view;
    private final TransactionInvoker invoker;
    private final InterbankGateway interbankGateway;
    private final CentralBankLedger ledger;

    public MobileController(MobileFrame view, TransactionInvoker invoker, InterbankGateway interbankGateway) {
        this.view = view;
        this.invoker = invoker;
        this.interbankGateway = interbankGateway;
        this.ledger = CentralBankLedger.getInstance();

        this.view.addSourceChangeListener(e -> refreshAccountDetails());
        this.view.addInternalTransferListener(e -> handleInternalTransfer());
        this.view.addExternalTransferListener(e -> handleExternalTransfer());

        this.ledger.attach(this);
        refreshView();
    }

    @Override
    public void onLedgerEvent(LedgerEvent event) {
        SwingUtilities.invokeLater(this::refreshView);
    }

    private void handleInternalTransfer() {
        String sourceId = view.getSourceAccountId();
        String targetId = view.getTargetAccountId();
        if (sourceId == null || targetId == null) {
            view.setStatus("Select both source and target accounts.", true);
            return;
        }
        try {
            double amount = Double.parseDouble(view.getInternalAmountText());
            BankCommand cmd = new InternalTransferCommand(ChannelType.MOBILE, sourceId, targetId, amount);
            BankCommand executed = invoker.execute(cmd);
            view.setStatus(executed.getCommandId() + ": " + executed.getSummary(), false);
        } catch (NumberFormatException ex) {
            view.setStatus("Invalid numeric amount.", true);
        } catch (Exception ex) {
            view.setStatus(ex.getMessage(), true);
        }
    }

    private void handleExternalTransfer() {
        String sourceId = view.getSourceAccountId();
        String targetRib = view.getExternalRibText();
        if (sourceId == null) {
            view.setStatus("Select a source account.", true);
            return;
        }
        try {
            double amount = Double.parseDouble(view.getExternalAmountText());
            BankCommand cmd = new ExternalTransferCommand(
                    ChannelType.MOBILE, sourceId, targetRib, amount, interbankGateway
            );
            BankCommand executed = invoker.execute(cmd);
            view.setStatus(executed.getCommandId() + ": " + executed.getSummary(), false);
        } catch (NumberFormatException ex) {
            view.setStatus("Invalid numeric amount.", true);
        } catch (Exception ex) {
            view.setStatus(ex.getMessage(), true);
        }
    }

    private void refreshView() {
        List<String> ids = ledger.getAllAccounts().stream()
                .map(Account::getAccountId)
                .collect(Collectors.toList());
        view.setAccountOptions(ids);
        refreshAccountDetails();
    }

    private void refreshAccountDetails() {
        String sourceId = view.getSourceAccountId();
        if (sourceId == null) {
            view.setAccountInfo("0.00 DZD", "-");
            return;
        }
        try {
            Account account = ledger.getAccount(sourceId);
            view.setAccountInfo(String.format("%.2f DZD", account.getBalance()), account.getRib());
        } catch (IllegalArgumentException ignored) {
            view.setAccountInfo("N/A", "-");
        }
    }
}
