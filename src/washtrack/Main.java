package washtrack;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import washtrack.gui.MainFrame;

public class Main {
    public static void main(String[] args) {
        // Entry point aplikasi WashTrack
        public static void main(String[] args) {
        try {

            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {

        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            }
        });
    }
    }
}
