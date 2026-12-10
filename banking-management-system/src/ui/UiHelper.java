package ui;

import java.awt.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import exception.InvalidAmountException;

/**
 * Small shared helpers for the screens. Contains no banking logic.
 */
public class UiHelper {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private UiHelper() { } // private constructor: this class is never instantiated

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Converts text typed by the user into a number, or throws InvalidAmountException. */
    public static double parseAmount(String text) throws InvalidAmountException {
        try {
            // allow "5,000" as well as "5000"
            double value = Double.parseDouble(text.trim().replace(",", ""));
            // parseDouble also accepts the words "NaN" and "Infinity"; reject them
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidAmountException("Please enter a valid number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Please enter a valid number.");
        }
    }

    /** 1234567.5 becomes "1,234,567.50". */
    public static String money(double value) {
        return String.format("%,.2f", value);
    }

    public static String formatTime(LocalDateTime time) {
        return time.format(TIME_FORMAT);
    }

    /** "+ 500.00" for money coming in, "- 500.00" for money going out. */
    public static String signedMoney(String type, double amount) {
        return ("DEPOSIT".equals(type) ? "+ " : "- ") + money(amount);
    }

    /** A table model whose cells cannot be edited by the user. */
    public static DefaultTableModel createTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** "Asha Rao" becomes "AR"; "System Admin" becomes "SA"; "Ravi" becomes "RA". */
    public static String initials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] words = name.trim().split("\\s+");
        if (words.length == 1) {
            String w = words[0];
            return w.substring(0, Math.min(2, w.length())).toUpperCase();
        }
        return ("" + words[0].charAt(0) + words[words.length - 1].charAt(0)).toUpperCase();
    }
}
