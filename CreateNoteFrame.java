package security;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class CreateNoteFrame extends JFrame {

    private JTextArea noteArea;
    private JSpinner expirySpinner;
    private JTextField maxAccessField;
    private JButton saveButton;

    private int userId;

    public CreateNoteFrame(int userId) {
        this.userId = userId;

        setTitle("Create Secure Note");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Note Area
        noteArea = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(noteArea);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(3, 2, 10, 10));

        // Expiry
        bottomPanel.add(new JLabel("Expiry (yyyy-MM-dd HH:mm):"));

        SpinnerDateModel dateModel = new SpinnerDateModel();
        expirySpinner = new JSpinner(dateModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(expirySpinner, "yyyy-MM-dd HH:mm");
        expirySpinner.setEditor(editor);

        // Default expiry = 24 hours from now
        dateModel.setValue(new Date(System.currentTimeMillis() + 86400000));

        bottomPanel.add(expirySpinner);

        // Max Access
        bottomPanel.add(new JLabel("Max Access Count:"));
        maxAccessField = new JTextField();
        bottomPanel.add(maxAccessField);

        // Save Button
        saveButton = new JButton("Save Note");
        bottomPanel.add(new JLabel()); 
        bottomPanel.add(saveButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // Save Button Action
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveNote();
            }
        });

        setVisible(true);
    }

    private void saveNote() {
        try {
            String noteText = noteArea.getText().trim();

            if (noteText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Note cannot be empty");
                return;
            }

            int maxAccess;
            try {
                maxAccess = Integer.parseInt(maxAccessField.getText().trim());
                if (maxAccess <= 0) {
                    JOptionPane.showMessageDialog(this, "Max access must be greater than 0");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid number for Max Access");
                return;
            }

            Date selectedDate = (Date) expirySpinner.getValue();
            LocalDateTime expiry = selectedDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO notes (user_id, content, expiry_time, max_access, access_count) VALUES (?, ?, ?, ?, 0)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, userId);
            ps.setString(2, noteText);
            ps.setObject(3, expiry);
            ps.setInt(4, maxAccess);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Note saved successfully");
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving note");
        }
    }
}
