package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import exception.AuthenticationFailedException;
import model.Admin;
import model.Customer;
import model.User;
import service.BankService;

/**
 * Login screen: a blue brand panel on the left and the sign-in form on the right.
 * The only logic is the CONNECTOR: read the fields, call bank.login(),
 * then open the screen for the role that came back.
 */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color LIGHT_TEXT = new Color(0xDCE7FF);

    private final transient BankService bank;
    private String role = "ADMIN";

    private final FlatButton adminButton = new FlatButton("Admin", FlatButton.Kind.SEGMENT);
    private final FlatButton customerButton = new FlatButton("Customer", FlatButton.Kind.SEGMENT);
    private final HintTextField userField = new HintTextField("Enter your user ID", 20);
    private final PasswordInput passField = new PasswordInput();
    private final JLabel errorLabel = Theme.label(" ", Theme.SMALL, Theme.DANGER);

    public LoginFrame(BankService bank) {
        this.bank = bank;
        setTitle("Banking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        add(buildBrandPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> userField.requestFocusInWindow());
    }

    // ---------------- left side: branding ----------------

    private JPanel buildBrandPanel() {
        GradientPanel panel = new GradientPanel(new Color(0x2563EB), new Color(0x1E3A8A), 0, false, true);
        panel.setLayout(new GridBagLayout());
        panel.setPreferredSize(new Dimension(450, 0));

        JPanel inner = new JPanel(new GridBagLayout());
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(0, 44, 0, 28));
        Theme.addRow(inner, new Logo(56, Color.WHITE, Theme.ACCENT), 0);
        Theme.addRow(inner, Theme.label("Banking System", Theme.font(java.awt.Font.BOLD, 30f), Color.WHITE), 22);
        Theme.addRow(inner, Theme.label(
                "<html>Role-Based Banking and<br>Transaction Management System</html>",
                Theme.BASE, LIGHT_TEXT), 8);
        Theme.addRow(inner, feature("Separate Admin and Customer access"), 40);
        Theme.addRow(inner, feature("Deposit, withdraw and transfer"), 12);
        Theme.addRow(inner, feature("Live balance and full history"), 12);

        GridBagConstraints gc = new GridBagConstraints();
        gc.weightx = 1;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.CENTER;
        panel.add(inner, gc);
        return panel;
    }

    /** One line of the feature list: a small white dot and some text. */
    private JPanel feature(String text) {
        JComponent dot = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 210));
                g2.fillOval(0, 0, 8, 8);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(8, 8));
        dot.setMinimumSize(new Dimension(8, 8));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.add(dot);
        row.add(Theme.label(text, Theme.BASE, Color.WHITE));
        return row;
    }

    // ---------------- right side: the form ----------------

    private JPanel buildFormPanel() {
        JPanel right = new JPanel(new GridBagLayout()); // centres the card
        right.setOpaque(false);

        Theme.Card card = new Theme.Card();
        card.setLayout(new GridBagLayout());
        card.setPadding(30, 30, 26, 30);

        JPanel roles = new JPanel(new GridLayout(1, 2, 8, 0));
        roles.setOpaque(false);
        roles.add(adminButton);
        roles.add(customerButton);
        adminButton.addActionListener(e -> selectRole("ADMIN"));
        customerButton.addActionListener(e -> selectRole("CUSTOMER"));
        selectRole("ADMIN");

        FlatButton loginButton = new FlatButton("Login", FlatButton.Kind.PRIMARY);
        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);   // pressing Enter clicks Login
        passField.addActionListener(e -> doLogin());   // Enter inside the password field logs in

        JLabel demo = Theme.label("Demo logins:  admin / admin123   |   asha / pass123",
                Theme.SMALL, Theme.HINT);
        demo.setHorizontalAlignment(SwingConstants.CENTER);

        Theme.addRow(card, Theme.label("Welcome back", Theme.TITLE, Theme.TEXT), 0);
        Theme.addRow(card, Theme.label("Sign in to your account", Theme.BASE, Theme.MUTED), 4);
        Theme.addRow(card, Theme.label("Sign in as", Theme.SMALL_BOLD, Theme.MUTED), 24);
        Theme.addRow(card, roles, 6);
        Theme.addRow(card, Theme.label("User ID", Theme.SMALL_BOLD, Theme.MUTED), 16);
        Theme.addRow(card, userField, 6);
        Theme.addRow(card, Theme.label("Password", Theme.SMALL_BOLD, Theme.MUTED), 14);
        Theme.addRow(card, passField, 6);
        Theme.addRow(card, errorLabel, 8);
        Theme.addRow(card, loginButton, 4);
        Theme.addRow(card, demo, 16);

        card.setPreferredSize(new Dimension(380, card.getPreferredSize().height));
        right.add(card);
        return right;
    }

    private void selectRole(String newRole) {
        role = newRole;
        adminButton.setActive(role.equals("ADMIN"));
        customerButton.setActive(role.equals("CUSTOMER"));
    }

    private void doLogin() {
        String userId = userField.getText().trim();
        String password = passField.getPassword();
        try {
            User user = bank.login(userId, password, role);
            if (user instanceof Admin) {
                new AdminDashboard(bank, (Admin) user).setVisible(true);
            } else {
                new CustomerDashboard(bank, (Customer) user).setVisible(true);
            }
            dispose(); // close the login window
        } catch (AuthenticationFailedException ex) {
            Theme.flash(errorLabel, ex.getMessage(), false);
            passField.setText("");
            passField.focusField();
        }
    }
}
