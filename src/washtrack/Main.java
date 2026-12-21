package washtrack;

import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import washtrack.gui.MainFrame;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            Font fontDefault = new Font("Segoe UI", Font.PLAIN, 13);
            UIManager.put("OptionPane.messageFont", fontDefault);
            UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.BOLD, 12));
            UIManager.put("ComboBox.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("Spinner.font", new Font("Segoe UI", Font.PLAIN, 14));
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
