package security;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {

        setTitle("Login - Security Through Forgetting");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        add(loginBtn);
        add(registerBtn);

        loginBtn.addActionListener(e -> loginUser());

        registerBtn.addActionListener(e -> {
            new RegisterFrame();
            dispose();
        });

        setVisible(true);
    }

    private void loginUser() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE username=?");
            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                if (rs.getBoolean("account_locked")) {
                    JOptionPane.showMessageDialog(this, "Account is Locked");
                    return;
                }

                String storedHash = rs.getString("password_hash");
                String inputHash = PasswordUtil.hashPassword(password);

                if (storedHash.equals(inputHash)) {

                    PreparedStatement reset = con.prepareStatement(
                            "UPDATE users SET failed_attempts=0 WHERE username=?");
                    reset.setString(1, username);
                    reset.executeUpdate();

                    int userId = rs.getInt("user_id");

                    JOptionPane.showMessageDialog(this, "Login Successful");

                    new DashboardFrame(userId);
                    dispose();

                } else {

                    int attempts = rs.getInt("failed_attempts") + 1;

                    if (attempts >= 3) {

                        PreparedStatement lock = con.prepareStatement(
                                "UPDATE users SET failed_attempts=?, account_locked=true WHERE username=?");
                        lock.setInt(1, attempts);
                        lock.setString(2, username);
                        lock.executeUpdate();

                        JOptionPane.showMessageDialog(this, "Account Locked after 3 Failed Attempts");

                    } else {

                        PreparedStatement update = con.prepareStatement(
                                "UPDATE users SET failed_attempts=? WHERE username=?");
                        update.setInt(1, attempts);
                        update.setString(2, username);
                        update.executeUpdate();

                        JOptionPane.showMessageDialog(this, "Wrong Password");
                    }
                }

            } else {
                JOptionPane.showMessageDialog(this, "User Not Found");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error");
        }
    }
}
