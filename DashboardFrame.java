package security;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private int userId;

    public DashboardFrame(int userId) {
        this.userId = userId;

        setTitle("Secure Notes Dashboard");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(3,1,10,10));

        JButton createBtn = new JButton("Create Note");
        JButton viewBtn = new JButton("View Notes");
        JButton logoutBtn = new JButton("Logout");

        add(createBtn);
        add(viewBtn);
        add(logoutBtn);

        createBtn.addActionListener(e ->
                new CreateNoteFrame(userId));

        viewBtn.addActionListener(e ->
                new ViewNotesFrame(userId));

        logoutBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        setVisible(true);
    }
}
