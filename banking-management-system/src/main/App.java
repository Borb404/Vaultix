package main;

import java.io.File;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import service.BankService;
import ui.LoginFrame;

/**
 * Entry point of the application (with the UI).
 * Run with: run.bat App
 *
 * All data is saved in the file bank-data.dat (in the project folder).
 * Delete that file to reset everything to the sample data.
 */
public class App {

    private static final String DATA_FILE = "bank-data.dat";

    public static void main(String[] args) {
        // Smoother text; must be set before any window is created
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        UIManager.put("swing.boldMetal", Boolean.FALSE);

        boolean firstRun = !new File(DATA_FILE).exists();
        BankService bank = new BankService(DATA_FILE); // loads the saved data if the file exists
        if (firstRun) {
            loadSampleData(bank);
        }

        // Swing screens must be created on the Swing event thread
        SwingUtilities.invokeLater(() -> {
            try {
                // the cross-platform look lets us control colours the same way on every computer
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // keep the default look if it is unavailable
            }
            new LoginFrame(bank).setVisible(true);
        });
    }

    /** Sample accounts for the very first run, so that there is something to show. */
    private static void loadSampleData(BankService bank) {
        try {
            bank.createAccount("Asha Rao", "SAVINGS", 5000, "asha", "pass123");
            bank.createAccount("Ravi Traders", "CURRENT", 2000, "ravi", "pass456");
            bank.deposit("SB1001", 1500);
            bank.transfer("SB1001", "CA1002", 500);
        } catch (Exception e) {
            System.out.println("Could not load sample data: " + e.getMessage());
        }
    }
}
