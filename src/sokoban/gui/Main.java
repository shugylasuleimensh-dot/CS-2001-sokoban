package sokoban.gui;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import sokoban.io.Level;
import sokoban.io.LevelCodec;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            try {
                java.nio.file.Path path;
                if (args.length > 0) {
                    path = java.nio.file.Paths.get(args[0]);
                } else {
                    path = java.nio.file.Paths.get("src/sokoban/levels/level1.txt");
                }
                Level level = LevelCodec.load(path);
                new SokobanFrame(level).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Unable to start Sokoban: " + ex.getMessage(),
                        "Sokoban", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
