package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One record of money moving in or out of an account.
 *
 * ENCAPSULATION: all fields are private and final (cannot change after creation).
 * They can only be read through getters, so a record cannot be edited later.
 *
 * "implements Serializable" lets objects of this class be saved to a file later.
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    // static: one counter shared by ALL Transaction objects, used to make unique IDs
    private static int counter = 1000;

    private final String transactionId;
    private final String type;          // "DEPOSIT" or "WITHDRAWAL"
    private final double amount;
    private final double balanceAfter;  // balance right after this transaction
    private final LocalDateTime timestamp;
    private final String remarks;

    // Used by BankService when saving to / loading from a file, so IDs keep counting
    // upward after a restart instead of starting from T1001 again.
    public static int getCounter() { return counter; }
    public static void setCounter(int value) { counter = value; }

    public Transaction(String type, double amount, double balanceAfter, String remarks) {
        this.transactionId = "T" + (++counter);
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now();
        this.remarks = remarks;
    }

    public String getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getRemarks() { return remarks; }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return transactionId + " | " + timestamp.format(f) + " | " + type
                + " | " + amount + " | Balance: " + balanceAfter + " | " + remarks;
    }
}
