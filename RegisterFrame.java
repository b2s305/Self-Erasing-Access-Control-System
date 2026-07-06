package security;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public RegisterFrame() {

        setTitle("Register");
        setSize(350, 200);
        setLayout(new GridLayout(3, 2, 10, 10));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        JButton registerBtn = new JButton("Register");
        JButton loginBtn = new JButton("Go to Login");

        add(registerBtn);
        add(loginBtn);

        registerBtn.addActionListener(e -> registerUser());

        loginBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        setVisible(true);
    }

    private void registerUser() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            String hashed = PasswordUtil.hashPassword(password);

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(username, password_hash) VALUES (?, ?)");

            ps.setString(1, username);
            ps.setString(2, hashed);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "User Registered Successfully");

            new LoginFrame();
            dispose();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Registration Failed");
        }
    }
}
