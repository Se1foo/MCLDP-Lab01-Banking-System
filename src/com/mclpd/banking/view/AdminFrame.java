package com.mclpd.banking.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * View 3 (MVC View Layer): Back-Office Admin & Audit Desk GUI.
 * Displays live shared ledger state, command execution history,
 * rollback controls, and raw ISO-8583 wire exchanges.
 */
public class AdminFrame extends JFrame {

    private final JTextField newAccIdField;
    private final JTextField newHolderField;
    private final JTextField newBalanceField;
    private final JButton createAccountButton;
    private final JButton undoButton;

    private final DefaultTableModel accountsTableModel;
    private final DefaultTableModel commandsTableModel;
    private final JTextArea protocolLogArea;
    private final JLabel statusLabel;

    public AdminFrame() {
        super("Channel 3: Admin Desk & Audit Ledger");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // 1. Top Toolbar: Create Account + Undo Command
        JPanel topContainer = new JPanel(new BorderLayout(4, 4));
        topContainer.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));

        JPanel createPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        createPanel.setBorder(BorderFactory.createTitledBorder("Open Account"));
        createPanel.add(new JLabel("ID:"));
        newAccIdField = new JTextField("ACC-104", 7);
        createPanel.add(newAccIdField);

        createPanel.add(new JLabel("Holder:"));
        newHolderField = new JTextField(11);
        createPanel.add(newHolderField);

        createPanel.add(new JLabel("Init (DZD):"));
        newBalanceField = new JTextField("10000", 7);
        createPanel.add(newBalanceField);

        createAccountButton = new JButton("Create");
        createPanel.add(createAccountButton);

        JPanel undoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        undoPanel.setBorder(BorderFactory.createTitledBorder("Command Control"));
        undoButton = new JButton("Undo Last Transaction");
        undoButton.setEnabled(false);
        undoPanel.add(undoButton);

        topContainer.add(createPanel, BorderLayout.CENTER);
        topContainer.add(undoPanel, BorderLayout.EAST);
        add(topContainer, BorderLayout.NORTH);

        // 2. Center Area: Accounts Table + Command History + ISO-8583 Log
        accountsTableModel = createReadOnlyModel(new String[]{"Account ID", "Holder", "RIB", "Balance (DZD)"});
        JTable accountsTable = new JTable(accountsTableModel);
        accountsTable.setFillsViewportHeight(true);
        JScrollPane accountsScroll = new JScrollPane(accountsTable);
        accountsScroll.setBorder(BorderFactory.createTitledBorder("Shared CentralBankLedger (Singleton State)"));
        accountsScroll.setPreferredSize(new Dimension(560, 120));

        commandsTableModel = createReadOnlyModel(new String[]{"Cmd ID", "Channel", "Operation", "Summary", "Status"});
        JTable commandsTable = new JTable(commandsTableModel);
        commandsTable.setFillsViewportHeight(true);
        commandsTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        commandsTable.getColumnModel().getColumn(1).setPreferredWidth(65);
        commandsTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        commandsTable.getColumnModel().getColumn(3).setPreferredWidth(220);
        commandsTable.getColumnModel().getColumn(4).setPreferredWidth(75);
        JScrollPane commandsScroll = new JScrollPane(commandsTable);
        commandsScroll.setBorder(BorderFactory.createTitledBorder("Transaction History (Command Invoker)"));
        commandsScroll.setPreferredSize(new Dimension(560, 170));

        protocolLogArea = new JTextArea(5, 50);
        protocolLogArea.setEditable(false);
        protocolLogArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane logScroll = new JScrollPane(protocolLogArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("ISO-8583 Wire Log (Adapter Activity)"));

        JSplitPane upperSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, accountsScroll, commandsScroll);
        upperSplit.setResizeWeight(0.38);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, upperSplit, logScroll);
        mainSplit.setResizeWeight(0.74);
        mainSplit.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        add(mainSplit, BorderLayout.CENTER);

        // 3. Bottom Status Footer
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        add(statusLabel, BorderLayout.SOUTH);

        pack();
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void setAccountsRows(List<Object[]> rows) {
        accountsTableModel.setRowCount(0);
        for (Object[] row : rows) {
            accountsTableModel.addRow(row);
        }
    }

    public void setCommandRows(List<Object[]> rows, boolean canUndo) {
        commandsTableModel.setRowCount(0);
        for (Object[] row : rows) {
            commandsTableModel.addRow(row);
        }
        undoButton.setEnabled(canUndo);
    }

    public void setProtocolLogs(List<String> logs) {
        StringBuilder sb = new StringBuilder();
        for (String line : logs) {
            sb.append(line).append("\n");
        }
        protocolLogArea.setText(sb.toString());
        protocolLogArea.setCaretPosition(protocolLogArea.getDocument().getLength());
    }

    public String getNewAccountId() {
        return newAccIdField.getText().trim();
    }

    public String getNewHolderName() {
        return newHolderField.getText().trim();
    }

    public String getNewInitialBalance() {
        return newBalanceField.getText().trim();
    }

    public void clearNewAccountFields(String nextSuggestedId) {
        newAccIdField.setText(nextSuggestedId);
        newHolderField.setText("");
    }

    public void setStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? new Color(165, 29, 42) : new Color(25, 100, 45));
        statusLabel.setText(message);
    }

    public void addCreateAccountListener(ActionListener listener) {
        createAccountButton.addActionListener(listener);
    }

    public void addUndoListener(ActionListener listener) {
        undoButton.addActionListener(listener);
    }
}
