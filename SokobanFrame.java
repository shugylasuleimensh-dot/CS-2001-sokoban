package sokoban.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import sokoban.io.Level;
import sokoban.io.LevelCodec;
import sokoban.logic.CornerDeadlockDetector;
import sokoban.logic.GameEngine;
import sokoban.logic.NoOpDeadlockDetector;
import sokoban.model.Direction;

public class SokobanFrame extends JFrame {
    private final BoardPanel boardPanel;
    private final JLabel titleLabel;
    private final JLabel movesLabel;
    private GameEngine engine;
    private String title;
    private boolean winDialogShown;
    private Path currentPath;

    public SokobanFrame(Level level) {
        super("Sokoban");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        title = level.getTitle();
        engine = new GameEngine(level.getState(), new CornerDeadlockDetector());
        boardPanel = new BoardPanel(level.getState());
        titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        movesLabel = new JLabel();

        buildMenu();
        buildLayout();
        bindKeys();
        refresh();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildLayout() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        top.add(titleLabel, BorderLayout.WEST);
        top.add(movesLabel, BorderLayout.EAST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton undo = new JButton("Undo");
        JButton restart = new JButton("Restart");
        undo.addActionListener(e -> {
            engine.undo();
            refresh();
        });
        restart.addActionListener(e -> {
            engine.restart();
            winDialogShown = false;
            refresh();
        });
        controls.add(undo);
        controls.add(restart);

        add(top, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
    }

    private void buildMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu file = new JMenu("File");

        JMenuItem load = new JMenuItem("Load...");
        load.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O,
                InputEvent.CTRL_DOWN_MASK));
        load.addActionListener(e -> loadLevel());

        JMenuItem save = new JMenuItem("Save...");
        save.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
                InputEvent.CTRL_DOWN_MASK));
        save.addActionListener(e -> saveLevel());

        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());

        file.add(load);
        file.add(save);
        file.addSeparator();
        file.add(exit);

        JMenu game = new JMenu("Game");
        JMenuItem undo = new JMenuItem("Undo");
        undo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z,
                InputEvent.CTRL_DOWN_MASK));
        undo.addActionListener(e -> {
            engine.undo();
            refresh();
        });

        JCheckBoxMenuItem deadlock = new JCheckBoxMenuItem("Deadlock highlighting", true);
        deadlock.addActionListener(e -> {
            engine.setDeadlockDetector(deadlock.isSelected()
                    ? new CornerDeadlockDetector()
                    : new NoOpDeadlockDetector());
            refresh();
        });

        game.add(undo);
        game.add(deadlock);

        JMenu levels = new JMenu("Levels");
        for (int levelNumber = 1; levelNumber <= 6; levelNumber++) {
            final int number = levelNumber;
            JMenuItem levelItem = new JMenuItem("Level " + number);
            levelItem.addActionListener(e -> loadLevel(
                    Path.of("src", "sokoban", "levels", "level" + number + ".txt")));
            levels.add(levelItem);
        }
        menuBar.add(file);
        menuBar.add(game);
        menuBar.add(levels);
        setJMenuBar(menuBar);
    }

    private void bindKeys() {
        bindDirection("UP_ARROW", "move-up", KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0),
                KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), Direction.UP);
        bindDirection("DOWN_ARROW", "move-down", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0),
                KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), Direction.DOWN);
        bindDirection("LEFT_ARROW", "move-left", KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0),
                KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), Direction.LEFT);
        bindDirection("RIGHT_ARROW", "move-right", KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0),
                KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), Direction.RIGHT);

        javax.swing.InputMap inputMap = boardPanel.getInputMap(
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap actionMap = boardPanel.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z,
                InputEvent.CTRL_DOWN_MASK), "undo");
        actionMap.put("undo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                engine.undo();
                refresh();
            }
        });
        boardPanel.setFocusable(true);
    }

    private void bindDirection(String keyName, String actionName,
                               KeyStroke first, KeyStroke second, Direction direction) {
        javax.swing.InputMap inputMap = boardPanel.getInputMap(
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap actionMap = boardPanel.getActionMap();
        inputMap.put(first, actionName);
        inputMap.put(second, actionName);
        actionMap.put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                engine.move(direction);
                refresh();
            }
        });
    }

    private void loadLevel() {
        JFileChooser chooser = new JFileChooser(
                currentPath == null ? new java.io.File(".") : currentPath.toFile());
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        loadLevel(chooser.getSelectedFile().toPath());
    }

    private void loadLevel(Path path) {
        try {
            Level level = LevelCodec.load(path);
            currentPath = path;
            title = level.getTitle();
            engine = new GameEngine(level.getState(), new CornerDeadlockDetector());
            boardPanel.setState(level.getState());
            winDialogShown = false;
            refresh();
            pack();
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Unable to load level", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveLevel() {
        JFileChooser chooser = new JFileChooser(
                currentPath == null ? new java.io.File(".") : currentPath.toFile());
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Path path = chooser.getSelectedFile().toPath();
            LevelCodec.save(new Level(title, engine.getState()), path);
            currentPath = path;
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Unable to save level", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        titleLabel.setText(title);
        movesLabel.setText("Moves: " + engine.getState().getMoveCount());
        boardPanel.setDeadlockedBoxes(engine.getDeadlockedBoxes());
        boardPanel.refresh();
        setTitle("Sokoban - " + title);

        if (engine.isLevelCompleted() && !winDialogShown) {
            winDialogShown = true;
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "Congratulations! You completed the level.", "Level complete",
                    JOptionPane.INFORMATION_MESSAGE));
        }
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    public GameEngine getEngine() {
        return engine;
    }
}
