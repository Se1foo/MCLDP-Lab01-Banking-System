package com.mclpd.banking.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * View 1 (MVC View Layer): ATM Terminal GUI.
 * Strictly contains UI components and display update methods; zero business logic.
 */
public class AtmFrame extends JFrame {

    private final JComboBox<String> accountCombo;
    private final JLabel balanceValueLabel;
    private final JTextField amountField;
    private final JButton withdrawButton;
    private final JButton depositButton;
    private final JLabel statusLabel;

    public AtmFrame() {
        super("Channel 1: ATM Terminal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Account Selector
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        mainPanel.add(new JLabel("Account:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.65;
        accountCombo = new JComboBox<>();
        mainPanel.add(accountCombo, gbc);

        // Current Balance Readout
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        mainPanel.add(new JLabel("Available Balance:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.65;
        balanceValueLabel = new JLabel("0.00 DZD");
        balanceValueLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        mainPanel.add(balanceValueLabel, gbc);

        // Amount Input
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        mainPanel.add(new JLabel("Amount (DZD):"), gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.65;
        amountField = new JTextField("1000");
        mainPanel.add(amountField, gbc);

        // Action Buttons
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 4, 4);
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        withdrawButton = new JButton("Withdraw");
        depositButton = new JButton("Deposit");
        buttonPanel.add(withdrawButton);
        buttonPanel.add(depositButton);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Clean Status Footer
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        add(statusLabel, BorderLayout.SOUTH);

        pack();
    }

    public void setAccountOptions(List<String> accountIds) {
        Object selected = accountCombo.getSelectedItem();
        ActionListener[] listeners = accountCombo.getActionListeners();
        for (ActionListener l : listeners) {
            accountCombo.removeActionListener(l);
        }

        accountCombo.removeAllItems();
        for (String id : accountIds) {
            accountCombo.addItem(id);
        }
        if (selected != null && accountIds.contains(selected.toString())) {
            accountCombo.setSelectedItem(selected);
        }

        for (ActionListener l : listeners) {
            accountCombo.addActionListener(l);
        }
    }

    public String getSelectedAccountId() {
        Object sel = accountCombo.getSelectedItem();
        return sel != null ? sel.toString() : null;
    }

    public String getAmountText() {
        return amountField.getText().trim();
    }

    public void setBalanceText(String text) {
        balanceValueLabel.setText(text);
    }

    public void setStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? new Color(165, 29, 42) : new Color(25, 100, 45));
        statusLabel.setText(message);
    }

    public void addAccountChangeListener(ActionListener listener) {
        accountCombo.addActionListener(listener);
    }

    public void addWithdrawListener(ActionListener listener) {
        withdrawButton.addActionListener(listener);
    }

    public void addDepositListener(ActionListener listener) {
        depositButton.addActionListener(listener);
    }
}
