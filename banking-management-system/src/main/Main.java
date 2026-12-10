package main;

import exception.AuthenticationFailedException;
import exception.DuplicateUserException;
import exception.InsufficientBalanceException;
import exception.InvalidAccountException;
import exception.InvalidAmountException;
import model.Account;
import model.Customer;
import model.Transaction;
import model.User;
import service.BankService;

/**
 * Console test for BankService (batch 2). No UI yet.
 * To test only the model classes, run: run.bat ModelDemo
 */
public class Main {

    public static void main(String[] args) {
        BankService bank = new BankService();

        // ---------- 1. Login ----------
        System.out.println("--- Login ---");
        try {
            User admin = bank.login("admin", "admin123", "ADMIN");
            System.out.println("Logged in: " + admin.getName() + " (" + admin.getRole() + ")");
            bank.login("admin", "wrong", "ADMIN");
        } catch (AuthenticationFailedException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // ---------- 2. Admin creates accounts ----------
        System.out.println("\n--- Create accounts ---");
        try {
            Account a1 = bank.createAccount("Asha Rao", "SAVINGS", 5000, "asha", "pass123");
            Account a2 = bank.createAccount("Ravi Traders", "CURRENT", 2000, "ravi", "pass456");
            System.out.println(a1);
            System.out.println(a2);
        } catch (InvalidAccountException | InvalidAmountException | DuplicateUserException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            bank.createAccount("Test User", "SAVINGS", 100, "test", "pw");
        } catch (InvalidAccountException | InvalidAmountException | DuplicateUserException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        try {
            bank.createAccount("Another Asha", "SAVINGS", 1000, "asha", "pw");
        } catch (InvalidAccountException | InvalidAmountException | DuplicateUserException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        try {
            bank.createAccount("Test User", "LOAN", 1000, "test", "pw");
        } catch (InvalidAccountException | InvalidAmountException | DuplicateUserException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        try {
            bank.createAccount("", "SAVINGS", 1000, "blank", "pw");
        } catch (IllegalArgumentException e) {          // unchecked exception
            System.out.println("Caught: " + e.getMessage());
        } catch (InvalidAccountException | InvalidAmountException | DuplicateUserException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // ---------- 3. Customer login and transactions ----------
        System.out.println("\n--- Customer operations ---");
        try {
            User u = bank.login("asha", "pass123", "CUSTOMER");
            Customer asha = (Customer) u;
            Account account = bank.getAccountOf(asha);
            System.out.println("Logged in: " + asha.getName() + " | " + account);

            bank.deposit(account.getAccountNumber(), 2000);
            bank.withdraw(account.getAccountNumber(), 500);
            System.out.println("After deposit 2000 and withdraw 500: " + account.getBalance());

            bank.transfer("SB1001", "CA1002", 1000);
            System.out.println("After transfer of 1000 to CA1002:");
            System.out.println("  " + bank.getAccount("SB1001"));
            System.out.println("  " + bank.getAccount("CA1002"));
        } catch (AuthenticationFailedException | InvalidAccountException
                 | InvalidAmountException | InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---------- 4. Failed transfers (balances must not change) ----------
        System.out.println("\n--- Failed transfers ---");
        tryTransfer(bank, "SB1001", "XX9999", 100);   // receiver does not exist
        tryTransfer(bank, "SB1001", "SB1001", 100);   // same account
        tryTransfer(bank, "SB1001", "CA1002", -10);   // invalid amount
        tryTransfer(bank, "SB1001", "CA1002", 99999); // not enough balance
        try {
            System.out.println("Balances unchanged: " + bank.getAccount("SB1001").getBalance()
                    + " and " + bank.getAccount("CA1002").getBalance());
        } catch (InvalidAccountException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---------- 5. Admin views ----------
        System.out.println("\n--- Admin: all accounts ---");
        for (Account a : bank.getAllAccounts()) {
            System.out.println(a);
        }
        System.out.println("Customers: " + bank.getAllCustomers().size());

        System.out.println("\n--- History of SB1001 ---");
        try {
            for (Transaction t : bank.getAccount("SB1001").getTransactions()) {
                System.out.println(t);
            }
        } catch (InvalidAccountException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---------- 6. Update and close ----------
        System.out.println("\n--- Update and close ---");
        try {
            bank.updateHolderName("CA1002", "Ravi Enterprises");
            System.out.println(bank.getAccount("CA1002"));

            double payout = bank.closeAccount("SB1001");
            System.out.println("Closed SB1001, paid out: " + payout);
            System.out.println("Accounts left: " + bank.getAllAccounts().size());
            bank.getAccount("SB1001");
        } catch (InvalidAccountException | InsufficientBalanceException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }

    private static void tryTransfer(BankService bank, String from, String to, double amount) {
        try {
            bank.transfer(from, to, amount);
            System.out.println("Transfer succeeded (unexpected)");
        } catch (InvalidAccountException | InvalidAmountException | InsufficientBalanceException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}
