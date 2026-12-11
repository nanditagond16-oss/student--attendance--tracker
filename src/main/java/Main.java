import database.DatabaseConnection;

import gui.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        try {

            // Initialize SQLite database
            DatabaseConnection.initializeDatabase();

            // Open Admin Login Window
            SwingUtilities.invokeLater(() -> {
                new LoginFrame();
            });

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Database Error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}