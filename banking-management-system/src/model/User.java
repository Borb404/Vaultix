package model;

import java.io.Serializable;

/**
 * ABSTRACTION: User is the common parent of Admin and Customer (the two roles).
 * It cannot be instantiated; each role must define its own role name and permissions.
 *
 * ENCAPSULATION: password is private and has NO getter.
 * The only way to use it is checkPassword(), which returns true or false.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userId;
    private String name;
    private String password;

    public User(String userId, String name, String password) {
        this.userId = userId;
        this.name = name;
        this.password = password;
    }

    public abstract String getRole();
    public abstract String getPermissions();

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
