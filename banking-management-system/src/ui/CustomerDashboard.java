package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import exception.InsufficientBalanceException;
import exception.InvalidAccountException;
import exception.InvalidAmountException;
import model.Account;
import model.Customer;
import model.Transaction;
import service.BankService;

/**
 * Customer screen: balance card, deposit, withdraw, transfer, own transaction history.
 * Every button handler only reads the fields, calls ONE BankService method,
 * and shows the result or the exception message.
 */
public class CustomerDashboard extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color LIGHT_TEXT = new Color(0xDCE7FF);

    private final transient BankService bank;
    private final transient Customer customer;

    private final Pill typePill = new Pill("ACCOUNT", new Color(255, 255, 255, 45), Color.WHITE);
    private final JLabel accountNumberLabel = Theme.label(" ", Theme.SMALL_BOLD, LIGHT_TEXT);
    private final JLabel balanceLabel = Theme.label(" ", Theme.font(Font.BOLD, 34f), Color.WHITE);
    private final JLabel infoLabel = Theme.label(" ", Theme.SMALL, LIGHT_TEXT);
    private final JLabel statusLabel = Theme.label(" ", Theme.SMALL, Theme.MUTED);

    private final HintTextField amountField = new HintTextField("Amount in Rs., e.g. 500", 18);
    private final HintTextField toAccountField = new HintTextField("Receiver account no. (transfer only)", 18);

    private final DefaultTableModel historyModel = UiHelper.createTableModel(
            "Txn ID", "Date / Time", "Type", "Amount (Rs.)", "Balance After", "Remarks");
    private final JTable historyTable = new JTable(historyModel);

    public CustomerDashboard(BankService bank, Customer customer) {
        this.bank = bank;
        this.customer = customer;
        setTitle("Banking System - Customer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 740);
        setMinimumSize(new Dimension(900, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // ---- top bar: avatar, welcome, logout ----
        JPanel texts = new JPanel(new GridBagLayout());
        texts.setOpaque(false);
        Theme.addRow(texts, Theme.label("Welcome, " + customer.getName(), Theme.TITLE, Theme.TEXT), 0);
        Theme.addRow(texts, Theme.label("Account overview", Theme.SMALL, Theme.MUTED), 2);

        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);
        left.add(new Avatar(customer.getName(), 50), BorderLayout.WEST);
        left.add(texts, BorderLayout.CENTER);

        FlatButton logout = new FlatButton("Logout", FlatButton.Kind.SECONDARY);
        logout.addActionListener(e -> logout());
        JPanel logoutHolder = new JPanel(new BorderLayout());
        logoutHolder.setOpaque(false);
        logoutHolder.add(logout, BorderLayout.NORTH);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.add(left, BorderLayout.CENTER);
        topBar.add(logoutHolder, BorderLayout.EAST);

        // ---- balance card (blue gradient) ----
        JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillHolder.setOpaque(false);
        pillHolder.add(typePill);
        accountNumberLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel cardTop = new JPanel(new BorderLayout());
        cardTop.setOpaque(false);
        cardTop.add(pillHolder, BorderLayout.WEST);
        cardTop.add(accountNumberLabel, BorderLayout.EAST);

        GradientPanel balanceCard = new GradientPanel(Theme.ACCENT, new Color(0x1E3A8A), 16, true, true);
        balanceCard.setLayout(new GridBagLayout());
        balanceCard.setPadding(20, 24, 20, 24);
        Theme.addRow(balanceCard, cardTop, 0);
        Theme.addRow(balanceCard, Theme.label("Available balance", Theme.SMALL_BOLD, LIGHT_TEXT), 20);
        Theme.addRow(balanceCard, balanceLabel, 2);
        Theme.addRow(balanceCard, infoLabel, 12);

        // ---- new transaction card ----
        FlatButton depositButton = new FlatButton("Deposit", FlatButton.Kind.PRIMARY);
        FlatButton withdrawButton = new FlatButton("Withdraw", FlatButton.Kind.SECONDARY);
        FlatButton transferButton = new FlatButton("Transfer", FlatButton.Kind.SECONDARY);
        depositButton.addActionListener(e -> doDeposit());
        withdrawButton.addActionListener(e -> doWithdraw());
        transferButton.addActionListener(e -> doTransfer());
        toAccountField.addActionListener(e -> doTransfer()); // Enter in the receiver field transfers

        JPanel buttons = new JPanel(new GridLayout(1, 3, 8, 0));
        buttons.setOpaque(false);
        buttons.add(depositButton);
        buttons.add(withdrawButton);
        buttons.add(transferButton);

        Theme.Card formCard = new Theme.Card();
        formCard.setLayout(new GridBagLayout());
        Theme.addRow(formCard, Theme.label("New transaction", Theme.HEADING, Theme.TEXT), 0);
        Theme.addRow(formCard, amountField, 10);
        Theme.addRow(formCard, toAccountField, 8);
        Theme.addRow(formCard, buttons, 10);
        Theme.addRow(formCard, statusLabel, 8);

        JPanel cardsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        cardsRow.setOpaque(false);
        cardsRow.add(balanceCard);
        cardsRow.add(formCard);

        JPanel north = new JPanel(new BorderLayout(0, 18));
        north.setOpaque(false);
        north.add(topBar, BorderLayout.NORTH);
        north.add(cardsRow, BorderLayout.CENTER);
        root.add(north, BorderLayout.NORTH);

        // ---- history card ----
        Theme.styleTable(historyTable, 3, 4);
        Theme.pillColumn(historyTable, 2);
        Theme.setColumnWidths(historyTable, 80, 170, 130, 120, 130, 250);
        Theme.Card historyCard = new Theme.Card();
        historyCard.setLayout(new BorderLayout(0, 10));
        historyCard.add(Theme.label("Transaction history", Theme.HEADING, Theme.TEXT), BorderLayout.NORTH);
        historyCard.add(Theme.scroll(historyTable), BorderLayout.CENTER);
        root.add(historyCard, BorderLayout.CENTER);

        add(root, BorderLayout.CENTER);
        refresh();
        SwingUtilities.invokeLater(() -> amountField.requestFocusInWindow());
    }

    // ---------------- the connectors: read screen, call BankService, show result ----------------

    private void doDeposit() {
        try {
            double amount = UiHelper.parseAmount(amountField.getText());
            bank.deposit(customer.getAccountNumber(), amount);
            afterSuccess("Deposited Rs. " + UiHelper.money(amount) + ".");
        } catch (InvalidAccountException | InvalidAmountException ex) {
            Theme.flash(statusLabel, ex.getMessage(), false);
        }
    }

    private void doWithdraw() {
        try {
            double amount = UiHelper.parseAmount(amountField.getText());
            bank.withdraw(customer.getAccountNumber(), amount);
            afterSuccess("Withdrew Rs. " + UiHelper.money(amount) + ".");
        } catch (InvalidAccountException | InvalidAmountException | InsufficientBalanceException ex) {
            Theme.flash(statusLabel, ex.getMessage(), false);
        }
    }

    private void doTransfer() {
        try {
            double amount = UiHelper.parseAmount(amountField.getText());
            String toAccount = toAccountField.getText().trim().toUpperCase();
            bank.transfer(customer.getAccountNumber(), toAccount, amount);
            afterSuccess("Transferred Rs. " + UiHelper.money(amount) + " to " + toAccount + ".");
        } catch (InvalidAccountException | InvalidAmountException | InsufficientBalanceException ex) {
            Theme.flash(statusLabel, ex.getMessage(), false);
        }
    }

    private void afterSuccess(String message) {
        amountField.setText("");
        toAccountField.setText("");
        refresh();
        Theme.flash(statusLabel, message, true);
        amountField.requestFocusInWindow();
    }

    /** Reloads the balance card and the history table from the account. */
    private void refresh() {
        try {
            Account account = bank.getAccountOf(customer);
            typePill.setText(account.getAccountType().toUpperCase());
            accountNumberLabel.setText(account.getAccountNumber());
            balanceLabel.setText("Rs. " + UiHelper.money(account.getBalance()));
            // POLYMORPHISM: these two values come from the Savings or Current version
            infoLabel.setText("<html>Yearly interest: Rs. " + UiHelper.money(account.calculateInterest())
                    + "<br>Minimum allowed balance: Rs. "
                    + UiHelper.money(account.getMinimumAllowedBalance()) + "</html>");

            historyModel.setRowCount(0);
            List<Transaction> list = account.getTransactions();
            for (int i = list.size() - 1; i >= 0; i--) { // newest first
                Transaction t = list.get(i);
                historyModel.addRow(new Object[] {
                        t.getTransactionId(), UiHelper.formatTime(t.getTimestamp()), t.getType(),
                        UiHelper.signedMoney(t.getType(), t.getAmount()),
                        UiHelper.money(t.getBalanceAfter()), t.getRemarks() });
            }
        } catch (InvalidAccountException ex) {
            Theme.flash(statusLabel, ex.getMessage(), false);
        }
    }

    private void logout() {
        dispose();
        new LoginFrame(bank).setVisible(true);
    }
}
