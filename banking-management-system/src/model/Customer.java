package model;

/**
 * INHERITANCE: Customer extends User.
 * It stores only the account NUMBER, not the Account object.
 * BankService looks the account up by this number.
 */
public class Customer extends User {
    private static final long serialVersionUID = 1L;

    private final String accountNumber;

    public Customer(String userId, String name, String password, String accountNumber) {
        super(userId, name, password);
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    @Override
    public String getPermissions() {
        return "View own balance, deposit, withdraw, transfer, view own transaction history";
    }
}
