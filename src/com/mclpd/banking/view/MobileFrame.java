package com.mclpd.banking.view;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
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
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * View 2 (MVC View Layer): Mobile Banking Client GUI.
 * Strictly UI presentation; communicates actions to MobileController.
 */
public class MobileFrame extends JFrame {

    private final JComboBox<String> sourceAccountCombo;
    private final JLabel balanceValueLabel;
    private final JLabel ribValueLabel;

    private final JComboBox<String> targetAccountCombo;
    private final JTextField internalAmountField;
    private final JButton internalTransferButton;

    private final JTextField externalRibField;
    private final JTextField externalAmountField;
    private final JButton externalTransferButton;

    private final JLabel statusLabel;

    public MobileFrame() {
        super("Channel 2: Mobile Banking App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // 1. Account Header Panel
        JPanel accountPanel = new JPanel(new GridBagLayout());
        accountPanel.setBorder(BorderFactory.createTitledBorder("Active Account"));
        GridBagConstraints gbc = createGbc();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        accountPanel.add(new JLabel("Account:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        sourceAccountCombo = new JComboBox<>();
        accountPanel.add(sourceAccountCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        accountPanel.add(new JLabel("Balance:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        balanceValueLabel = new JLabel("0.00 DZD");
        balanceValueLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        accountPanel.add(balanceValueLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        accountPanel.add(new JLabel("RIB:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        ribValueLabel = new JLabel("-");
        ribValueLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        accountPanel.add(ribValueLabel, gbc);

        // 2. Internal Transfer Panel
        JPanel internalPanel = new JPanel(new GridBagLayout());
        internalPanel.setBorder(BorderFactory.createTitledBorder("Internal Transfer"));
        gbc = createGbc();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        internalPanel.add(new JLabel("To Account:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        targetAccountCombo = new JComboBox<>();
        internalPanel.add(targetAccountCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        internalPanel.add(new JLabel("Amount (DZD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        internalAmountField = new JTextField("500");
        internalPanel.add(internalAmountField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        internalTransferButton = new JButton("Send Internal Transfer");
        internalPanel.add(internalTransferButton, gbc);

        // 3. External Interbank Transfer Panel (Uses Adapter)
        JPanel externalPanel = new JPanel(new GridBagLayout());
        externalPanel.setBorder(BorderFactory.createTitledBorder("External Interbank (ISO-8583)"));
        gbc = createGbc();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        externalPanel.add(new JLabel("Target RIB:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        externalRibField = new JTextField("00799999000188421");
        externalRibField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        externalPanel.add(externalRibField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        externalPanel.add(new JLabel("Amount (DZD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        externalAmountField = new JTextField("1500");
        externalPanel.add(externalAmountField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        externalTransferButton = new JButton("Send Interbank Transfer");
        externalPanel.add(externalTransferButton, gbc);

        content.add(accountPanel);
        content.add(internalPanel);
        content.add(externalPanel);
        add(content, BorderLayout.CENTER);

        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        add(statusLabel, BorderLayout.SOUTH);

        pack();
    }

    private GridBagConstraints createGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        return gbc;
    }

    public void setAccountOptions(List<String> accountIds) {
        updateComboPreservingSelection(sourceAccountCombo, accountIds);
        updateComboPreservingSelection(targetAccountCombo, accountIds);
        if (targetAccountCombo.getItemCount() > 1 &&
                targetAccountCombo.getSelectedIndex() == sourceAccountCombo.getSelectedIndex()) {
            targetAccountCombo.setSelectedIndex((sourceAccountCombo.getSelectedIndex() + 1) % targetAccountCombo.getItemCount());
        }
    }

    private void updateComboPreservingSelection(JComboBox<String> combo, List<String> items) {
        Object current = combo.getSelectedItem();
        ActionListener[] listeners = combo.getActionListeners();
        for (ActionListener l : listeners) combo.removeActionListener(l);

        combo.removeAllItems();
        for (String id : items) combo.addItem(id);
        if (current != null && items.contains(current.toString())) {
            combo.setSelectedItem(current);
        }

        for (ActionListener l : listeners) combo.addActionListener(l);
    }

    public String getSourceAccountId() {
        Object sel = sourceAccountCombo.getSelectedItem();
        return sel != null ? sel.toString() : null;
    }

    public String getTargetAccountId() {
        Object sel = targetAccountCombo.getSelectedItem();
        return sel != null ? sel.toString() : null;
    }

    public String getInternalAmountText() {
        return internalAmountField.getText().trim();
    }

    public String getExternalRibText() {
        return externalRibField.getText().trim();
    }

    public String getExternalAmountText() {
        return externalAmountField.getText().trim();
    }

    public void setAccountInfo(String balanceText, String ribText) {
        balanceValueLabel.setText(balanceText);
        ribValueLabel.setText(ribText);
    }

    public void setStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? new Color(165, 29, 42) : new Color(25, 100, 45));
        statusLabel.setText(message);
    }

    public void addSourceChangeListener(ActionListener listener) {
        sourceAccountCombo.addActionListener(listener);
    }

    public void addInternalTransferListener(ActionListener listener) {
        internalTransferButton.addActionListener(listener);
    }

    public void addExternalTransferListener(ActionListener listener) {
        externalTransferButton.addActionListener(listener);
    }
}
