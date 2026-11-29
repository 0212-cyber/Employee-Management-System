import javax.swing.*;

// START HERE: run this file.
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // ignore, use the default look
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
