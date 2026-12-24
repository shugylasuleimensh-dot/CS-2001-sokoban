package sokoban.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Set;
import javax.swing.JPanel;
import sokoban.model.Cell;
import sokoban.model.FloorCell;
import sokoban.model.GameState;
import sokoban.model.Position;

public class BoardPanel extends JPanel {
    private static final int TILE_SIZE = 48;
    private static final Color WALL = new Color(70, 74, 82);
    private static final Color FLOOR = new Color(238, 235, 220);
    private static final Color GOAL = new Color(235, 135, 135);
    private static final Color PLAYER_ONLY = new Color(245, 220, 90);
    private static final Color UPWARD_GATE = new Color(165, 95, 205);
    private static final Color BOX = new Color(65, 125, 215);
    private static final Color BOX_ON_GOAL = new Color(40, 90, 180);
    private static final Color GRAVITY_BOX = new Color(215, 45, 50);
    private static final Color PLAYER = new Color(70, 130, 180);
    private static final Color DEADLOCK = new Color(210, 70, 70);

    private GameState state;
    private Set<Position> deadlockedBoxes = Set.of();

    public BoardPanel() {
        this(null);
    }

    public BoardPanel(GameState state) {
        setState(state);
        setBackground(Color.DARK_GRAY);
    }

    public void setState(GameState state) {
        this.state = state;
        if (state != null) {
            setPreferredSize(new Dimension(state.getCols() * TILE_SIZE, state.getRows() * TILE_SIZE));
        }
        revalidate();
        repaint();
    }

    public void setGameState(GameState state) {
        setState(state);
    }

    public void setDeadlockedBoxes(Set<Position> deadlockedBoxes) {
        this.deadlockedBoxes = deadlockedBoxes == null ? Set.of() : deadlockedBoxes;
        repaint();
    }

    public void refresh() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (state == null) {
            return;
        }

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int r = 0; r < state.getRows(); r++) {
            for (int c = 0; c < state.getCols(); c++) {
                Position position = new Position(r, c);
                int x = c * TILE_SIZE;
                int y = r * TILE_SIZE;
                Cell cell = state.getCellAt(position);
                boolean goal = state.getGoalPositions().contains(position)
                        || (cell instanceof FloorCell && ((FloorCell) cell).isGoal());
                boolean box = state.hasBoxAt(position);
                boolean gravityBox = state.getGravityBoxPositions().contains(position);
                boolean player = state.getPlayerPosition().equals(position);
                boolean playerOnly = cell instanceof FloorCell
                        && ((FloorCell) cell).isPlayerOnly();
                boolean upwardEntryOnly = cell instanceof FloorCell
                        && ((FloorCell) cell).isUpwardEntryOnly();

                g.setColor(goal ? GOAL : (upwardEntryOnly ? UPWARD_GATE
                        : (playerOnly ? PLAYER_ONLY : (cell.isPassable() ? FLOOR : WALL))));
                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                g.setColor(new Color(0, 0, 0, 35));
                g.drawRect(x, y, TILE_SIZE - 1, TILE_SIZE - 1);

                if (goal) {
                    g.setColor(new Color(170, 20, 35));
                    g.fillOval(x + 16, y + 16, 16, 16);
                }
                if (box) {
                    g.setColor(deadlockedBoxes.contains(position)
                            ? DEADLOCK : (gravityBox ? GRAVITY_BOX : (goal ? BOX_ON_GOAL : BOX)));
                    g.fillRoundRect(x + 7, y + 7, TILE_SIZE - 14, TILE_SIZE - 14, 10, 10);
                    g.setColor(new Color(255, 255, 255, 110));
                    g.drawRoundRect(x + 9, y + 9, TILE_SIZE - 18, TILE_SIZE - 18, 8, 8);
                }
                if (player) {
                    g.setColor(PLAYER);
                    g.fillOval(x + 9, y + 9, TILE_SIZE - 18, TILE_SIZE - 18);
                    g.setColor(Color.WHITE);
                    g.fillOval(x + 17, y + 15, 6, 6);
                    g.fillOval(x + 25, y + 15, 6, 6);
                }
            }
        }
        g.dispose();
    }
}
