package sokoban.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import sokoban.model.Cell;
import sokoban.model.FloorCell;
import sokoban.model.GameState;
import sokoban.model.Position;
import sokoban.model.WallCell;

public class LevelCodec {
    private LevelCodec() {
    }

    public static Level load(String path) throws IOException {
        return load(Path.of(path));
    }

    public static void save(Level level, String path) throws IOException {
        save(level, Path.of(path));
    }

    public static Level load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        LevelValidator.validate(lines);

        String title = lines.get(0).substring("TITLE:".length()).trim();
        int rows = lines.size() - 1;
        int cols = lines.get(1).length();
        Cell[][] grid = new Cell[rows][cols];
        Set<Position> boxes = new LinkedHashSet<>();
        Set<Position> gravityBoxes = new LinkedHashSet<>();
        Set<Position> supportBoxes = new LinkedHashSet<>();
        Set<Position> goals = new LinkedHashSet<>();
        Position player = null;

        for (int r = 0; r < rows; r++) {
            String row = lines.get(r + 1);
            for (int c = 0; c < cols; c++) {
                char symbol = row.charAt(c);
                Position position = new Position(r, c);
                switch (symbol) {
                    case '#':
                        grid[r][c] = new WallCell(position);
                        break;
                    case ' ':
                        grid[r][c] = new FloorCell(position, false);
                        break;
                    case ':':
                        grid[r][c] = new FloorCell(position, false, true);
                        break;
                    case '^':
                        grid[r][c] = new FloorCell(position, false, false, true);
                        break;
                    case '.':
                        grid[r][c] = new FloorCell(position, true);
                        goals.add(position);
                        break;
                    case '$':
                        grid[r][c] = new FloorCell(position, false);
                        boxes.add(position);
                        break;
                    case 'G':
                        grid[r][c] = new FloorCell(position, false);
                        boxes.add(position);
                        gravityBoxes.add(position);
                        break;
                    case 'S':
                        grid[r][c] = new FloorCell(position, false);
                        boxes.add(position);
                        supportBoxes.add(position);
                        break;
                    case '*':
                        grid[r][c] = new FloorCell(position, true);
                        boxes.add(position);
                        goals.add(position);
                        break;
                    case 'g':
                        grid[r][c] = new FloorCell(position, true);
                        boxes.add(position);
                        gravityBoxes.add(position);
                        goals.add(position);
                        break;
                    case '@':
                        grid[r][c] = new FloorCell(position, false);
                        player = position;
                        break;
                    case '+':
                        grid[r][c] = new FloorCell(position, true);
                        player = position;
                        goals.add(position);
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid character: " + symbol);
                }
            }
        }

        if (player == null) {
            throw new IllegalArgumentException("Level must contain exactly one player");
        }
        return new Level(title, new GameState(
                grid, player, boxes, goals, gravityBoxes, supportBoxes));
    }

    public static void save(Level level, Path path) throws IOException {
        if (level == null) {
            throw new IllegalArgumentException("Level must not be null");
        }
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }

        GameState state = level.getState();
        List<String> lines = new ArrayList<>();
        lines.add("TITLE: " + level.getTitle());
        for (int r = 0; r < state.getRows(); r++) {
            StringBuilder row = new StringBuilder(state.getCols());
            for (int c = 0; c < state.getCols(); c++) {
                Position position = new Position(r, c);
                boolean box = state.hasBoxAt(position);
                boolean goal = state.getGoalPositions().contains(position)
                        || (state.getCellAt(position) instanceof FloorCell
                        && ((FloorCell) state.getCellAt(position)).isGoal());
                boolean player = state.getPlayerPosition().equals(position);
                boolean gravityBox = state.getGravityBoxPositions().contains(position);
                Cell cell = state.getCellAt(position);

                if (player) {
                    row.append(goal ? '+' : '@');
                } else if (box) {
                    boolean supportBox = state.getSupportBoxPositions().contains(position);
                    row.append(supportBox ? 'S'
                            : (gravityBox ? (goal ? 'g' : 'G') : (goal ? '*' : '$')));
                } else if (!cell.isPassable()) {
                    row.append('#');
                } else if (cell instanceof FloorCell
                        && ((FloorCell) cell).isUpwardEntryOnly()) {
                    row.append('^');
                } else if (cell instanceof FloorCell && ((FloorCell) cell).isPlayerOnly()) {
                    row.append(':');
                } else if (goal) {
                    row.append('.');
                } else {
                    row.append(' ');
                }
            }
            lines.add(row.toString());
        }
        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}
