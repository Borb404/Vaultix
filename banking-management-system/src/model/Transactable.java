package model;

import exception.InsufficientBalanceException;
import exception.InvalidAmountException;

/**
 * INTERFACE: a contract. It lists WHAT operations must exist,
 * but gives no code for HOW they work.
 * Any class that implements Transactable must provide both methods.
 */
public interface Transactable {

    void deposit(double amount) throws InvalidAmountException;

    void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException;
}
