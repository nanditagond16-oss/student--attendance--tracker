package gui;

import javax.swing.*;

import service.AttendanceManager;

import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {

        setTitle("Student Attendance - Admin Login");

        setSize(400, 300);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel panel = new JPanel();

        panel.setLayout(null);

        JLabel title = new JLabel("Admin Login");

        title.setBounds(140, 20, 150, 30);

        panel.add(title);

        JLabel userLabel = new JLabel("Username:");

        userLabel.setBounds(40, 80, 100, 25);

        panel.add(userLabel);

        usernameField = new JTextField();

        usernameField.setBounds(140, 80, 180, 25);

        panel.add(usernameField);

        JLabel passLabel = new JLabel("Password:");

        passLabel.setBounds(40, 120, 100, 25);

        panel.add(passLabel);

        passwordField = new JPasswordField();

        passwordField.setBounds(140, 120, 180, 25);

        panel.add(passwordField);

        JButton loginButton = new JButton("Login");

        loginButton.setBounds(140, 175, 100, 30);

        panel.add(loginButton);

        loginButton.addActionListener(e -> login());

        add(panel);

        setVisible(true);
    }

    private void login() {

        try {

            AttendanceManager manager =
                    new AttendanceManager();

            String username = usernameField.getText();

            String password =
                    new String(passwordField.getPassword());

            if (manager.login(username, password)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Login Successful!"
                );

                dispose();

                new MainFrame();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid username or password!"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage()
            );
        }
    }
}