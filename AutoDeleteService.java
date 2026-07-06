package security;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

public class AutoDeleteService {

    public static void start() {

        Timer timer = new Timer(true);

        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                deleteExpiredNotes();
            }
        }, 0, 30000); // every 30 seconds
    }

    private static void deleteExpiredNotes() {

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM notes WHERE expiry_time < NOW()");
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
