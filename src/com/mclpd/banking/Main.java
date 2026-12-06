package com.mclpd.banking;

import com.mclpd.banking.controller.AdminController;
import com.mclpd.banking.controller.AtmController;
import com.mclpd.banking.controller.MobileController;
import com.mclpd.banking.model.CentralBankLedger;
import com.mclpd.banking.model.adapter.InterbankGateway;
import com.mclpd.banking.model.adapter.InterbankTransferAdapter;
import com.mclpd.banking.model.command.TransactionInvoker;
import com.mclpd.banking.model.observer.AuditFileLoggerObserver;
import com.mclpd.banking.view.AdminFrame;
import com.mclpd.banking.view.AtmFrame;
import com.mclpd.banking.view.MobileFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;
import java.awt.Toolkit;

/**
 * Application Bootstrap & MVC Wiring.
 *
 * Launches three independent banking channels (ATM, Mobile, Admin Desk)
 * sharing one CentralBankLedger Singleton (Concrete Subject), an InterbankGateway
 * Adapter, a TransactionInvoker (Command), and four independent LedgerObservers
 * (3 channel controllers + AuditFileLoggerObserver).
 */
public class Main {

    public static void main(String[] args) {
        CentralBankLedger ledger = CentralBankLedger.getInstance();

        // Attach persistent file audit observer before seeding initial accounts
        AuditFileLoggerObserver auditFileObserver = new AuditFileLoggerObserver("bank_audit.log");
        ledger.attach(auditFileObserver);

        ledger.createAccount("ACC-101", "Leksir Seif Elislam", "00799999000010111", 50000.00);
        ledger.createAccount("ACC-102", "Amine Benali", "00799999000010222", 25000.00);
        ledger.createAccount("ACC-103", "Sarah Mansouri", "00799999000010333", 12000.00);

        TransactionInvoker invoker = new TransactionInvoker();
        InterbankGateway interbankAdapter = new InterbankTransferAdapter();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to default look and feel
            }

            AtmFrame atmFrame = new AtmFrame();
            MobileFrame mobileFrame = new MobileFrame();
            AdminFrame adminFrame = new AdminFrame();

            // Each Controller attaches itself as a LedgerObserver
            new AtmController(atmFrame, invoker);
            new MobileController(mobileFrame, invoker, interbankAdapter);
            new AdminController(adminFrame, invoker);

            layoutWindowsSideBySide(atmFrame, mobileFrame, adminFrame);

            atmFrame.setVisible(true);
            mobileFrame.setVisible(true);
            adminFrame.setVisible(true);
        });
    }

    private static void layoutWindowsSideBySide(AtmFrame atm, MobileFrame mobile, AdminFrame admin) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int margin = 16;
        int gap = 10;
        int availableWidth = Math.max(1000, screen.width - 2 * margin - 2 * gap);

        int atmWidth = Math.min(310, (int) (availableWidth * 0.24));
        int mobileWidth = Math.min(350, (int) (availableWidth * 0.28));
        int adminWidth = Math.min(640, availableWidth - atmWidth - mobileWidth);

        int startX = Math.max(margin, (screen.width - (atmWidth + mobileWidth + adminWidth + 2 * gap)) / 2);
        int topY = Math.max(40, (screen.height - 560) / 2);

        atm.setBounds(startX, topY, atmWidth, 270);
        mobile.setBounds(startX + atmWidth + gap, topY, mobileWidth, 430);
        admin.setBounds(startX + atmWidth + gap + mobileWidth + gap, topY, adminWidth, 540);
    }
}
