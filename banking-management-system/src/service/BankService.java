package service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import exception.AuthenticationFailedException;
import exception.DuplicateUserException;
import exception.InsufficientBalanceException;
import exception.InvalidAccountException;
import exception.InvalidAmountException;
import model.Account;
import model.Admin;
import model.CurrentAccount;
import model.Customer;
import model.SavingsAccount;
import model.Transaction;
import model.User;

/**
 * The business logic of the bank. The UI will only ever call methods of this class;
 * it never changes balances or users directly.
 *
 * Data is kept in two maps:
 *   accounts: account number -> Account
 *   users:    user ID        -> User (Admin or Customer)
 * A map finds an item by its key directly, without searching the whole list.
 * LinkedHashMap is a map that also remembers insertion order, so lists print in creation order.
 */
public class BankService {

    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final Map<String, User> users = new LinkedHashMap<>();
    private int nextAccountNumber = 1001;

    // The file used for saving. null means "do not save" (used by the console tests).
    private final File dataFile;

    /** Creates a bank that keeps its data in memory only. */
    public BankService() {
        this((String) null);
    }

    /** Creates a bank that loads its data from this file (if it exists) and saves after every change. */
    public BankService(String dataFilePath) {
        this.dataFile = (dataFilePath == null) ? null : new File(dataFilePath);
        loadFromFile();
        // A default admin so that someone can log in the first time
        if (!users.containsKey("admin")) {
            Admin defaultAdmin = new Admin("admin", "System Admin", "admin123");
            users.put(defaultAdmin.getUserId(), defaultAdmin);
        }
    }

    // ===================== SAVING AND LOADING =====================
    // SERIALIZATION: Java can turn objects into bytes (writeObject) and back into
    // objects (readObject). This works because Account, User and Transaction
    // implement Serializable.

    /** Everything that must survive a restart, bundled into one object. */
    private static class BankData implements Serializable {
        private static final long serialVersionUID = 1L;

        private final Map<String, Account> accounts;
        private final Map<String, User> users;
        private final int nextAccountNumber;
        private final int transactionCounter;

        BankData(Map<String, Account> accounts, Map<String, User> users,
                 int nextAccountNumber, int transactionCounter) {
            this.accounts = accounts;
            this.users = users;
            this.nextAccountNumber = nextAccountNumber;
            this.transactionCounter = transactionCounter;
        }
    }

    private void loadFromFile() {
        if (dataFile == null || !dataFile.exists()) {
            return;
        }
        // try-with-resources: the stream is closed automatically
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(dataFile))) {
            BankData data = (BankData) in.readObject();
            accounts.putAll(data.accounts);
            users.putAll(data.users);
            nextAccountNumber = data.nextAccountNumber;
            Transaction.setCounter(data.transactionCounter);
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("Could not read " + dataFile.getName() + " (" + e.getMessage()
                    + "). Starting with empty data.");
            accounts.clear();
            users.clear();
            nextAccountNumber = 1001;
            // keep the unreadable file as a backup instead of overwriting it
            dataFile.renameTo(new File(dataFile.getPath() + ".bad"));
        }
    }

    /** Called after every successful change. */
    private void autoSave() {
        if (dataFile == null) {
            return;
        }
        BankData data = new BankData(accounts, users, nextAccountNumber, Transaction.getCounter());
        File temp = new File(dataFile.getPath() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp))) {
            out.writeObject(data);
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
            return;
        }
        try {
            // write to a temp file first, then swap it in, so a crash cannot leave a half-written file
            Files.move(temp.toPath(), dataFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    // ===================== LOGIN =====================

    /**
     * Returns the logged-in user, or throws AuthenticationFailedException.
     * The same message is used for every failure, so an attacker cannot tell
     * whether the user ID or the password was wrong.
     */
    public User login(String userId, String password, String role)
            throws AuthenticationFailedException {
        User user = users.get(userId);
        if (user == null || !user.checkPassword(password) || !user.getRole().equalsIgnoreCase(role)) {
            throw new AuthenticationFailedException("Invalid user ID, password or role.");
        }
        return user; // the real object is an Admin or a Customer (polymorphism)
    }

    // ===================== ADMIN OPERATIONS =====================

    /** Creates an account together with the customer's login. */
    public Account createAccount(String holderName, String accountType, double openingBalance,
                                 String userId, String password)
            throws InvalidAccountException, InvalidAmountException, DuplicateUserException {

        requireText(holderName, "Holder name");
        requireText(userId, "User ID");
        requireText(password, "Password");
        if (users.containsKey(userId)) {
            throw new DuplicateUserException("User ID '" + userId + "' is already taken.");
        }

        String type = (accountType == null) ? "" : accountType.trim().toUpperCase();
        String number;
        Account account;
        if (type.equals("SAVINGS")) {
            number = "SB" + nextAccountNumber;
            account = new SavingsAccount(number, holderName, openingBalance);
        } else if (type.equals("CURRENT")) {
            number = "CA" + nextAccountNumber;
            account = new CurrentAccount(number, holderName, openingBalance);
        } else {
            throw new InvalidAccountException("Unknown account type: " + accountType);
        }

        // POLYMORPHISM: the minimum differs per type (500 for Savings, -5000 for Current)
        if (openingBalance < 0 || openingBalance < account.getMinimumAllowedBalance()) {
            throw new InvalidAmountException("Opening balance must be at least "
                    + Math.max(0, account.getMinimumAllowedBalance()) + ".");
        }

        nextAccountNumber++;
        accounts.put(number, account);
        users.put(userId, new Customer(userId, holderName, password, number));
        autoSave();
        return account;
    }

    /** Changes the account holder's name (and the linked customer's name). */
    public void updateHolderName(String accountNumber, String newName)
            throws InvalidAccountException {
        requireText(newName, "Name");
        Account account = getAccount(accountNumber);
        account.setHolderName(newName);
        Customer customer = findCustomerByAccount(accountNumber);
        if (customer != null) {
            customer.setName(newName);
        }
        autoSave();
    }

    /**
     * Closes an account and removes the customer's login.
     * Returns the balance that is paid out to the customer.
     * An overdrawn account cannot be closed until the overdraft is cleared.
     */
    public double closeAccount(String accountNumber)
            throws InvalidAccountException, InsufficientBalanceException {
        Account account = getAccount(accountNumber);
        if (account.getBalance() < 0) {
            throw new InsufficientBalanceException("Account is overdrawn by "
                    + (-account.getBalance()) + ". Clear it before closing.");
        }
        double payout = account.getBalance();
        Customer customer = findCustomerByAccount(accountNumber);
        accounts.remove(accountNumber);
        if (customer != null) {
            users.remove(customer.getUserId());
        }
        autoSave();
        return payout;
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values()); // a copy, so callers cannot change the map
    }

    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        for (User u : users.values()) {
            if (u instanceof Customer) {     // instanceof: is this User really a Customer?
                customers.add((Customer) u); // cast: treat it as a Customer
            }
        }
        return customers;
    }

    // ===================== ACCOUNT LOOKUP =====================

    public Account getAccount(String accountNumber) throws InvalidAccountException {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
        }
        return account;
    }

    public Account getAccountOf(Customer customer) throws InvalidAccountException {
        return getAccount(customer.getAccountNumber());
    }

    // ===================== TRANSACTIONS =====================

    public void deposit(String accountNumber, double amount)
            throws InvalidAccountException, InvalidAmountException {
        getAccount(accountNumber).deposit(amount);
        autoSave();
    }

    public void withdraw(String accountNumber, double amount)
            throws InvalidAccountException, InvalidAmountException, InsufficientBalanceException {
        getAccount(accountNumber).withdraw(amount);
        autoSave();
    }

    /**
     * Moves money between two accounts.
     * Order matters: both accounts are looked up first, and the withdrawal comes BEFORE
     * the deposit. If anything is wrong, an exception is thrown before any money moves,
     * so a failed transfer never leaves the accounts half-updated.
     */
    public void transfer(String fromAccountNumber, String toAccountNumber, double amount)
            throws InvalidAccountException, InvalidAmountException, InsufficientBalanceException {
        Account from = getAccount(fromAccountNumber);
        Account to = getAccount(toAccountNumber);
        if (from == to) {
            throw new InvalidAccountException("Cannot transfer to the same account.");
        }
        // Uses the overloaded versions that take remarks
        from.withdraw(amount, "Transfer to " + toAccountNumber);
        to.deposit(amount, "Transfer from " + fromAccountNumber);
        autoSave();
    }

    // ===================== HELPERS =====================

    private Customer findCustomerByAccount(String accountNumber) {
        for (User u : users.values()) {
            if (u instanceof Customer) {
                Customer c = (Customer) u;
                if (c.getAccountNumber().equals(accountNumber)) {
                    return c;
                }
            }
        }
        return null;
    }

    // IllegalArgumentException is a built-in UNCHECKED exception (no "throws" needed).
    private static void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}
