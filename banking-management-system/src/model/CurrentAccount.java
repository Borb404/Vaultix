package model;

/**
 * INHERITANCE: CurrentAccount extends Account.
 * Different rules from SavingsAccount: no interest, but an overdraft is allowed
 * (the balance may go down to -OVERDRAFT_LIMIT).
 * The inherited withdraw() works unchanged, because it only asks
 * getMinimumAllowedBalance(), which returns a negative number here.
 */
public class CurrentAccount extends Account {
    private static final long serialVersionUID = 1L;

    private static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(String accountNumber, String holderName, double openingBalance) {
        super(accountNumber, holderName, openingBalance);
    }

    @Override
    public double calculateInterest() {
        return 0.0; // current accounts earn no interest
    }

    @Override
    public double getMinimumAllowedBalance() {
        return -OVERDRAFT_LIMIT;
    }

    @Override
    public String getAccountType() {
        return "Current";
    }
}
