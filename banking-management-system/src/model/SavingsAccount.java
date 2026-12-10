package model;

/**
 * INHERITANCE: SavingsAccount extends Account, so it reuses accountNumber, balance,
 * deposit(), withdraw() and the transaction history without rewriting them.
 *
 * POLYMORPHISM (method overriding): it supplies its own version of the abstract methods.
 */
public class SavingsAccount extends Account {
    private static final long serialVersionUID = 1L;

    private static final double INTEREST_RATE = 4.0;   // percent per year
    private static final double MIN_BALANCE = 500.0;   // must always keep this much

    public SavingsAccount(String accountNumber, String holderName, double openingBalance) {
        super(accountNumber, holderName, openingBalance); // calls the Account constructor
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE / 100;
    }

    @Override
    public double getMinimumAllowedBalance() {
        return MIN_BALANCE;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}
