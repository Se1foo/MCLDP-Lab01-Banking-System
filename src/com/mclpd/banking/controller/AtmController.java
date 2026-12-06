package com.mclpd.banking.controller;

import com.mclpd.banking.model.Account;
import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.ChannelType;
import com.mclpd.banking.model.command.BankCommand;
import com.mclpd.banking.model.command.DepositCommand;
import com.mclpd.banking.model.command.TransactionInvoker;
import com.mclpd.banking.model.command.WithdrawCommand;
import com.mclpd.banking.model.observer.LedgerEvent;
import com.mclpd.banking.model.observer.LedgerObserver;
import com.mclpd.banking.view.AtmFrame;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller 1 (MVC Controller Layer): ATM Channel Controller.
 * Implements LedgerObserver (Observer Pattern) to automatically synchronize
 * AtmFrame whenever CentralBankLedger publishes a state change.
 */
public class AtmController implements LedgerObserver {

    private final AtmFrame view;
    private final TransactionInvoker invoker;
    private final CentralBankLedger ledger;

    public AtmController(AtmFrame view, TransactionInvoker invoker) {
        this.view = view;
        this.invoker = invoker;
        this.ledger = CentralBankLedger.getInstance();

        this.view.addAccountChangeListener(e -> refreshBalanceDisplay());
        this.view.addWithdrawListener(e -> handleWithdraw());
        this.view.addDepositListener(e -> handleDeposit());

        this.ledger.attach(this);
        refreshView();
    }

    @Override
    public void onLedgerEvent(LedgerEvent event) {
        SwingUtilities.invokeLater(this::refreshView);
    }

    private void handleWithdraw() {
        executeAtmOperation(true);
    }

    private void handleDeposit() {
        executeAtmOperation(false);
    }

    private void executeAtmOperation(boolean isWithdrawal) {
        String accountId = view.getSelectedAccountId();
        if (accountId == null) {
            view.setStatus("No account selected.", true);
            return;
        }
        try {
            double amount = Double.parseDouble(view.getAmountText());
            BankCommand cmd = isWithdrawal
                    ? new WithdrawCommand(ChannelType.ATM, accountId, amount)
                    : new DepositCommand(ChannelType.ATM, accountId, amount);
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
        refreshBalanceDisplay();
    }

    private void refreshBalanceDisplay() {
        String selectedId = view.getSelectedAccountId();
        if (selectedId == null) {
            view.setBalanceText("0.00 DZD");
            return;
        }
        try {
            Account account = ledger.getAccount(selectedId);
            view.setBalanceText(String.format("%.2f DZD", account.getBalance()));
        } catch (IllegalArgumentException ignored) {
            view.setBalanceText("N/A");
        }
    }
}
