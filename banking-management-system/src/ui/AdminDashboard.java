package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import exception.DuplicateUserException;
import exception.InsufficientBalanceException;
import exception.InvalidAccountException;
import exception.InvalidAmountException;
import model.Account;
import model.Admin;
import model.Transaction;
import service.BankService;

/**
 * Admin screen: a sidebar with three pages (accounts, create account, transactions).
 * Every button handler only reads the screen, calls ONE BankService method,
 * and shows the result or the exception message.
 */
public class AdminDashboard extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient BankService bank;
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);

    private final FlatButton accountsNav = new FlatButton("Accounts", FlatButton.Kind.NAV);
    private final FlatButton createNav = new FlatButton("Create account", FlatButton.Kind.NAV);
    private final FlatButton transactionsNav = new FlatButton("Transactions", FlatButton.Kind.NAV);

    private final DefaultTableModel accountsModel = UiHelper.createTableModel(
            "Account No", "Type", "Holder", "Balance (Rs.)", "Yearly Interest (Rs.)");
    private final DefaultTableModel transactionsModel = UiHelper.createTableModel(
            "Account", "Txn ID", "Date / Time", "Type", "Amount (Rs.)", "Balance After", "Remarks");
    private final JTable accountsTable = new JTable(accountsModel);
    private final JTable transactionsTable = new JTable(transactionsModel);

    private final JLabel accountsStatus = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final JLabel createStatus = Theme.label(" ", Theme.SMALL, Theme.MUTED);

    // summary numbers at the top of the Accounts page
    private final JLabel totalAccountsLabel = Theme.label("0", Theme.font(Font.BOLD, 26f), Theme.TEXT);
    private final JLabel totalBalanceLabel = Theme.label("0.00", Theme.font(Font.BOLD, 26f), Theme.TEXT);
    private final JLabel totalTransactionsLabel = Theme.label("0", Theme.font(Font.BOLD, 26f), Theme.TEXT);

    // create-account form
    private final HintTextField nameField = new HintTextField("e.g. Asha Rao", 20);
    private final HintTextField balanceField = new HintTextField("e.g. 5000", 20);
    private final HintTextField userIdField = new HintTextField("Login ID for the customer", 20);
    private final PasswordInput passwordField = new PasswordInput();
    private final FlatButton savingsButton = new FlatButton("Savings", FlatButton.Kind.SEGMENT);
    private final FlatButton currentButton = new FlatButton("Current", FlatButton.Kind.SEGMENT);
    private String accountType = "SAVINGS";

    public AdminDashboard(BankService bank, Admin admin) {
        this.bank = bank;
        setTitle("Banking System - Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 700);
        setMinimumSize(new Dimension(920, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        add(buildSidebar(admin), BorderLayout.WEST);

        pages.setOpaque(false);
        pages.add(buildAccountsPage(), "ACCOUNTS");
        pages.add(buildCreatePage(), "CREATE");
        pages.add(buildTransactionsPage(), "TRANSACTIONS");
        add(pages, BorderLayout.CENTER);

        accountsNav.addActionListener(e -> showPage("ACCOUNTS"));
        createNav.addActionListener(e -> showPage("CREATE"));
        transactionsNav.addActionListener(e -> showPage("TRANSACTIONS"));
        showPage("ACCOUNTS");
    }

    // ---------------- layout ----------------

    private JPanel buildSidebar(Admin admin) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                BorderFactory.createEmptyBorder(24, 16, 20, 16)));
        sidebar.setPreferredSize(new Dimension(236, 0));

        // logo + app name
        JLabel appName = Theme.label("Banking System", Theme.HEADING, Theme.TEXT);
        appName.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);
        brand.add(new Logo(34, Theme.ACCENT, Color.WHITE));
        brand.add(appName);

        // avatar + name + role
        JPanel who = new JPanel(new GridLayout(2, 1));
        who.setOpaque(false);
        who.add(Theme.label(admin.getName(), Theme.font(Font.BOLD, 13f), Theme.TEXT));
        who.add(Theme.label(admin.getRole(), Theme.SMALL, Theme.MUTED));
        JPanel user = new JPanel(new BorderLayout(10, 0));
        user.setOpaque(false);
        user.add(new Avatar(admin.getName(), 38), BorderLayout.WEST);
        user.add(who, BorderLayout.CENTER);

        JPanel top = new JPanel(new GridBagLayout());
        top.setOpaque(false);
        Theme.addRow(top, brand, 0);
        Theme.addRow(top, user, 24);
        Theme.addRow(top, accountsNav, 26);
        Theme.addRow(top, createNav, 4);
        Theme.addRow(top, transactionsNav, 4);
        sidebar.add(top, BorderLayout.NORTH);

        FlatButton logout = new FlatButton("Logout", FlatButton.Kind.SECONDARY);
        logout.addActionListener(e -> logout());
        sidebar.add(logout, BorderLayout.SOUTH);
        return sidebar;
    }

    /** A small card with a title and one big number. */
    private Theme.Card statCard(String title, JLabel value) {
        Theme.Card card = new Theme.Card();
        card.setLayout(new GridBagLayout());
        card.setPadding(14, 18, 14, 18);
        Theme.addRow(card, Theme.label(title, Theme.SMALL_BOLD, Theme.MUTED), 0);
        Theme.addRow(card, value, 4);
        return card;
    }

    private JPanel buildAccountsPage() {
        Theme.styleTable(accountsTable, 3, 4);
        Theme.pillColumn(accountsTable, 1);
        accountsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        HintTextField search = new HintTextField("Search accounts...", 18);
        Theme.attachFilter(accountsTable, accountsModel, search);

        FlatButton renameButton = new FlatButton("Rename selected", FlatButton.Kind.SECONDARY);
        FlatButton closeButton = new FlatButton("Close selected", FlatButton.Kind.DANGER);
        renameButton.addActionListener(e -> renameSelected());
        closeButton.addActionListener(e -> closeSelected());

        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(renameButton);
        buttonRow.add(closeButton);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); // no left gap, lines up with the table
        buttons.setOpaque(false);
        buttons.add(buttonRow);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(buttons, BorderLayout.WEST);
        accountsStatus.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        actions.add(accountsStatus, BorderLayout.CENTER);

        Theme.Card tableCard = new Theme.Card();
        tableCard.setLayout(new BorderLayout(0, 14));
        tableCard.add(Theme.scroll(accountsTable), BorderLayout.CENTER);
        tableCard.add(actions, BorderLayout.SOUTH);

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total accounts", totalAccountsLabel));
        stats.add(statCard("Total balance (Rs.)", totalBalanceLabel));
        stats.add(statCard("Total transactions", totalTransactionsLabel));

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(stats, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);
        return Theme.page("Accounts", search, content);
    }

    private JPanel buildCreatePage() {
        JPanel types = new JPanel(new GridLayout(1, 2, 8, 0));
        types.setOpaque(false);
        types.add(savingsButton);
        types.add(currentButton);
        savingsButton.addActionListener(e -> selectType("SAVINGS"));
        currentButton.addActionListener(e -> selectType("CURRENT"));
        selectType("SAVINGS");

        FlatButton createButton = new FlatButton("Create account", FlatButton.Kind.PRIMARY);
        createButton.addActionListener(e -> createAccount());
        passwordField.addActionListener(e -> createAccount()); // Enter in the last field submits

        Theme.Card card = new Theme.Card();
        card.setLayout(new GridBagLayout());
        card.setPadding(24, 26, 24, 26);
        Theme.addRow(card, Theme.label("Account holder name", Theme.SMALL_BOLD, Theme.MUTED), 0);
        Theme.addRow(card, nameField, 6);
        Theme.addRow(card, Theme.label("Account type", Theme.SMALL_BOLD, Theme.MUTED), 14);
        Theme.addRow(card, types, 6);
        Theme.addRow(card, Theme.label("Opening balance (Rs.)", Theme.SMALL_BOLD, Theme.MUTED), 14);
        Theme.addRow(card, balanceField, 6);
        Theme.addRow(card, Theme.label("Customer user ID", Theme.SMALL_BOLD, Theme.MUTED), 14);
        Theme.addRow(card, userIdField, 6);
        Theme.addRow(card, Theme.label("Customer password", Theme.SMALL_BOLD, Theme.MUTED), 14);
        Theme.addRow(card, passwordField, 6);
        Theme.addRow(card, createStatus, 10);
        Theme.addRow(card, createButton, 4);
        card.setPreferredSize(new Dimension(440, card.getPreferredSize().height));

        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        holder.setOpaque(false);
        holder.add(card);
        return Theme.page("Create account", null, holder);
    }

    private JPanel buildTransactionsPage() {
        Theme.styleTable(transactionsTable, 4, 5);
        Theme.pillColumn(transactionsTable, 3);
        Theme.setColumnWidths(transactionsTable, 78, 62, 148, 118, 112, 110, 160);
        HintTextField search = new HintTextField("Search transactions...", 18);
        Theme.attachFilter(transactionsTable, transactionsModel, search);

        Theme.Card card = new Theme.Card();
        card.setLayout(new BorderLayout());
        card.add(Theme.scroll(transactionsTable), BorderLayout.CENTER);
        return Theme.page("Transactions", search, card);
    }

    // ---------------- actions (each one: read screen, call BankService, show result) ----------------

    private void showPage(String name) {
        cards.show(pages, name);
        accountsNav.setActive(name.equals("ACCOUNTS"));
        createNav.setActive(name.equals("CREATE"));
        transactionsNav.setActive(name.equals("TRANSACTIONS"));
        refreshAll();
        if (name.equals("CREATE")) {
            nameField.requestFocusInWindow();
        }
    }

    private void selectType(String type) {
        accountType = type;
        savingsButton.setActive(type.equals("SAVINGS"));
        currentButton.setActive(type.equals("CURRENT"));
    }

    private void createAccount() {
        try {
            double opening = UiHelper.parseAmount(balanceField.getText());
            Account account = bank.createAccount(nameField.getText(), accountType, opening,
                    userIdField.getText().trim(), passwordField.getPassword());
            nameField.setText("");
            balanceField.setText("");
            userIdField.setText("");
            passwordField.setText("");
            refreshAll();
            Theme.flash(createStatus, "Account " + account.getAccountNumber() + " created.", true);
            nameField.requestFocusInWindow();
        } catch (InvalidAccountException | InvalidAmountException
                 | DuplicateUserException | IllegalArgumentException ex) {
            Theme.flash(createStatus, ex.getMessage(), false);
        }
    }

    /** Returns the account number of the selected row, or null if nothing is selected. */
    private String selectedAccountNumber() {
        int viewRow = accountsTable.getSelectedRow();
        if (viewRow < 0) {
            Theme.flash(accountsStatus, "Select an account in the table first.", false);
            return null;
        }
        int modelRow = accountsTable.convertRowIndexToModel(viewRow); // needed because the table can be filtered
        return (String) accountsModel.getValueAt(modelRow, 0);
    }

    private void renameSelected() {
        String accountNumber = selectedAccountNumber();
        if (accountNumber == null) {
            return;
        }
        String newName = JOptionPane.showInputDialog(this, "New holder name for " + accountNumber + ":");
        if (newName == null) {
            return; // the user pressed Cancel
        }
        try {
            bank.updateHolderName(accountNumber, newName);
            refreshAll();
            Theme.flash(accountsStatus, "Renamed " + accountNumber + ".", true);
        } catch (InvalidAccountException | IllegalArgumentException ex) {
            Theme.flash(accountsStatus, ex.getMessage(), false);
        }
    }

    private void closeSelected() {
        String accountNumber = selectedAccountNumber();
        if (accountNumber == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Close account " + accountNumber + "? This cannot be undone.",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            double payout = bank.closeAccount(accountNumber);
            refreshAll();
            Theme.flash(accountsStatus, "Closed " + accountNumber + ". Paid out Rs. " + UiHelper.money(payout), true);
        } catch (InvalidAccountException | InsufficientBalanceException ex) {
            Theme.flash(accountsStatus, ex.getMessage(), false);
        }
    }

    private void refreshAll() {
        accountsModel.setRowCount(0);
        transactionsModel.setRowCount(0);
        double totalBalance = 0;
        int transactionCount = 0;
        for (Account a : bank.getAllAccounts()) {
            totalBalance += a.getBalance();
            accountsModel.addRow(new Object[] {
                    a.getAccountNumber(), a.getAccountType(), a.getHolderName(),
                    UiHelper.money(a.getBalance()), UiHelper.money(a.calculateInterest()) });
            for (Transaction t : a.getTransactions()) {
                transactionCount++;
                transactionsModel.addRow(new Object[] {
                        a.getAccountNumber(), t.getTransactionId(),
                        UiHelper.formatTime(t.getTimestamp()), t.getType(),
                        UiHelper.signedMoney(t.getType(), t.getAmount()),
                        UiHelper.money(t.getBalanceAfter()), t.getRemarks() });
            }
        }
        totalAccountsLabel.setText(String.valueOf(accountsModel.getRowCount()));
        totalBalanceLabel.setText(UiHelper.money(totalBalance));
        totalTransactionsLabel.setText(String.valueOf(transactionCount));
    }

    private void logout() {
        dispose();
        new LoginFrame(bank).setVisible(true);
    }
}
