package main;

import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import model.Account;
import model.Admin;
import model.CurrentAccount;
import model.Customer;
import model.SavingsAccount;
import model.Transaction;
import model.User;

/**
 * Console test for the model classes only (batch 1). Run with: run.bat ModelDemo
 */
public class ModelDemo {
    public static void main(String[] args) {

        Account savings = new SavingsAccount("SB1001", "Asha Rao", 5000);
        Account current = new CurrentAccount("CA2001", "Ravi Traders", 2000);

        // 1. Polymorphism: one loop, an Account reference, different behaviour per object
        System.out.println("--- Polymorphism ---");
        Account[] accounts = { savings, current };
        for (Account a : accounts) {
            System.out.println(a.getAccountType() + " | yearly interest: " + a.calculateInterest()
                    + " | minimum allowed balance: " + a.getMinimumAllowedBalance());
        }

        // 2. Valid operations
        System.out.println("\n--- Valid deposit and withdraw ---");
        try {
            savings.deposit(1500);
            savings.withdraw(1000);
            System.out.println("Savings balance: " + savings.getBalance());
        } catch (InvalidAmountException | InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // 3. Exceptions
        System.out.println("\n--- Exceptions ---");
        try {
            savings.withdraw(10000);
        } catch (InsufficientBalanceException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (InvalidAmountException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        try {
            savings.deposit(-50);
        } catch (InvalidAmountException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // 4. Overdraft on the current account
        System.out.println("\n--- Current account overdraft ---");
        try {
            current.withdraw(5000);
            System.out.println("Current balance: " + current.getBalance());
            current.withdraw(3000);
        } catch (InvalidAmountException | InsufficientBalanceException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // 5. Transaction history
        System.out.println("\n--- Savings history ---");
        for (Transaction t : savings.getTransactions()) {
            System.out.println(t);
        }

        // 6. Users and roles
        System.out.println("\n--- Users ---");
        User admin = new Admin("admin", "System Admin", "admin123");
        User customer = new Customer("cust1", "Asha Rao", "pass123", "SB1001");
        User[] users = { admin, customer };
        for (User u : users) {
            System.out.println(u.getRole() + " | " + u.getName() + " | " + u.getPermissions());
        }
        System.out.println("Correct password: " + customer.checkPassword("pass123"));
        System.out.println("Wrong password:   " + customer.checkPassword("abc"));
    }
}
