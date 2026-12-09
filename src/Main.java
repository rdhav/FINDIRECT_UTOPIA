import gui.MainFrame;
import gui.Theme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Theme.install(); // pasang tema dulu sebelum membuat jendela
        // Semua pembuatan GUI Swing harus di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}