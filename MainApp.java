package security;

import javax.swing.SwingUtilities;

public class MainApp {

    public static void main(String[] args) {

        AutoDeleteService.start();
       
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginFrame();
            }
        });
    }
}
