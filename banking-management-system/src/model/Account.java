package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import exception.InsufficientBalanceException;
import exception.InvalidAmountException;

/**
 * ABSTRACTION: Account is an abstract class. You cannot write "new Account(...)".
 * It holds what every account has in common and leaves the parts that differ
 * (interest, minimum balance, type name) as abstract methods for subclasses to fill in.
 *
 * INTERFACE: implements Transactable, so it must provide deposit() and withdraw().
 *
 * ENCAPSULATION: balance is private. It changes ONLY inside deposit() and withdraw(),
 * and both methods validate the amount first. There is no setBalance().
 */
public abstract class Account implements Transactable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String accountNumber;
    private String holderName;
    private double balance;
    private final List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber, String holderName, double openingBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = openingBalance;
    }

    // ---------- abstract methods: each subclass MUST override these ----------

    public abstract double calculateInterest();          // yearly interest on current balance
    public abstract double getMinimumAllowedBalance();   // lowest balance allowed after a withdrawal
    public abstract String getAccountType();

    // ---------- deposit ----------

    // Required by the Transactable interface
    @Override
    public void deposit(double amount) throws InvalidAmountException {
        deposit(amount, "Cash deposit");
    }

    // METHOD OVERLOADING: same name, different parameters (this one also takes remarks).
    // BankService will use it for transfers, so the history shows "Transfer from ...".
    public void deposit(double amount, String remarks) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        balance += amount;
        addTransaction("DEPOSIT", amount, remarks);
    }

    // ---------- withdraw ----------

    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        withdraw(amount, "Cash withdrawal");
    }

    public void withdraw(double amount, String remarks)
            throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        // POLYMORPHISM: getMinimumAllowedBalance() runs the version of the ACTUAL object
        // (SavingsAccount or CurrentAccount), decided at runtime.
        if (balance - amount < getMinimumAllowedBalance()) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. You can withdraw at most "
                            + (balance - getMinimumAllowedBalance()) + ".");
        }
        balance -= amount;
        addTransaction("WITHDRAWAL", amount, remarks);
    }

    // private: only this class records transactions
    private void addTransaction(String type, double amount, String remarks) {
        transactions.add(new Transaction(type, amount, balance, remarks));
    }

    // ---------- getters (read access only) ----------

    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    public void setHolderName(String holderName) { this.holderName = holderName; }

    // Read-only view: callers can read the list but cannot add or remove items
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // Overrides Object.toString()
    @Override
    public String toString() {
        return getAccountType() + " [" + accountNumber + "] " + holderName
                + " | Balance: " + balance;
    }
}
