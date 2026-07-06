package security;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

 class ViewNotesFrame extends JFrame {

    private int userId;
    private JTable table;
    private DefaultTableModel model;

    public ViewNotesFrame(int userId) {

        this.userId = userId;

        setTitle("View Secure Notes");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{
                "Note ID", "Content", "Expiry Time", "Access"
        });

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        JButton openBtn = new JButton("Open Note");
        add(openBtn, BorderLayout.SOUTH);

        openBtn.addActionListener(e -> openSelectedNote());

        loadNotes();

        setVisible(true);
    }

    private void loadNotes() {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM notes " +
                    "WHERE user_id = ? " +
                    "AND expiry_time > NOW() " +
                    "AND access_count < max_access";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            model.setRowCount(0);

            while (rs.next()) {

                int id = rs.getInt("note_id");
                String content = rs.getString("content");
                Timestamp expiry = rs.getTimestamp("expiry_time");
                int access = rs.getInt("access_count");
                int max = rs.getInt("max_access");

                model.addRow(new Object[]{
                        id,
                        content,
                        expiry.toString(),
                        access + "/" + max
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading notes");
        }
    }

    private void openSelectedNote() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a note first");
            return;
        }

        int noteId = (int) model.getValueAt(selectedRow, 0);

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT content, access_count, max_access FROM notes WHERE note_id = ?");
            ps.setInt(1, noteId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String content = rs.getString("content");
                int access = rs.getInt("access_count");
                int max = rs.getInt("max_access");

                if (access >= max) {
                    JOptionPane.showMessageDialog(this,
                            "Max access limit reached");
                    return;
                }

                JOptionPane.showMessageDialog(this,
                        content,
                        "Secure Note",
                        JOptionPane.INFORMATION_MESSAGE);

                PreparedStatement update = con.prepareStatement(
                        "UPDATE notes SET access_count = access_count + 1 WHERE note_id = ?");
                update.setInt(1, noteId);
                update.executeUpdate();

                loadNotes();
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error opening note");
        }
    }
}
