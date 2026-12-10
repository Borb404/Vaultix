package model;

/**
 * INHERITANCE: Admin extends User.
 */
public class Admin extends User {
    private static final long serialVersionUID = 1L;

    public Admin(String userId, String name, String password) {
        super(userId, name, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String getPermissions() {
        return "Create, update and close accounts; view all customers and all transactions";
    }
}
