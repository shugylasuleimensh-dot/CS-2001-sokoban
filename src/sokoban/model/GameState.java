package sokoban.model;

import sokoban.logic.GameCommand;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class GameState {
    private final Cell[][] grid;
    private Position playerPosition;
    private final Set<Position> boxPositions;
    private final Set<Position> goalPositions;
    private final Deque<GameCommand> undoStack;
    private int moveCount;
    private final Position initialPlayerPosition;
    private final Set<Position> initialBoxPositions;

    public GameState(
            Cell[][] grid,
            Position playerPosition,
            Set<Position> boxes,
            Set<Position> goals
    ) {
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            throw new IllegalArgumentException("Grid must be non-empty");
        }
        this.grid = copyGrid(grid);
        this.playerPosition = Objects.requireNonNull(playerPosition, "playerPosition must not be null");
        this.boxPositions = new LinkedHashSet<>(Objects.requireNonNull(boxes, "boxes must not be null"));
        this.initialPlayerPosition = this.playerPosition;
        this.initialBoxPositions = Collections.unmodifiableSet(
        new LinkedHashSet<>(this.boxPositions)
        );

        this.goalPositions = Collections.unmodifiableSet(
                new LinkedHashSet<>(Objects.requireNonNull(goals, "goals must not be null"))
        );
        
        this.undoStack = new ArrayDeque<>();
        this.moveCount = 0;
    }

    public void restart() {
        this.playerPosition = this.initialPlayerPosition;
        this.boxPositions.clear();
        this.boxPositions.addAll(this.initialBoxPositions);
        this.undoStack.clear();
        this.moveCount = 0;
    }

    private Cell[][] copyGrid(Cell[][] source) {
        int rows = source.length;
        int cols = source[0].length;
        Cell[][] copy = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            if (source[r] == null || source[r].length != cols) {
                throw new IllegalArgumentException("Grid rows must be non-null and equal width");
            }
            for (int c = 0; c < cols; c++) {
                copy[r][c] = Objects.requireNonNull(source[r][c], "Cell at (" + r + "," + c + ") is null");
            }
        }
        return copy;
    }

    public int getRows() {
        return grid.length;
    }

    public int getCols() {
        return grid[0].length;
    }

    public boolean isInside(Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < getRows()
                && pos.getCol() >= 0 && pos.getCol() < getCols();
    }

    public Cell getCellAt(Position pos) {
        if (!isInside(pos)) {
            throw new IllegalArgumentException("Position outside grid: (" + pos.getRow() + ", " + pos.getCol() + ")");
        }
        return grid[pos.getRow()][pos.getCol()];
    }

    public Position getPlayerPosition() {
        return playerPosition;
    }

    public void setPlayerPosition(Position playerPosition) {
        this.playerPosition = Objects.requireNonNull(playerPosition);
    }

    public boolean hasBoxAt(Position pos) {
        return boxPositions.contains(pos);
    }

    public Set<Position> getBoxPositions() {
        return Collections.unmodifiableSet(boxPositions);
    }

    public Set<Position> getGoalPositions() {
        return goalPositions;
    }

    public void moveBox(Position from, Position to) {
        if (!boxPositions.remove(from)) {
            throw new IllegalStateException("No box at source position: (" + from.getRow() + ", " + from.getCol() + ")");
        }
        boxPositions.add(to);
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void incrementMoveCount() {
        moveCount++;
    }

    public void decrementMoveCount() {
        if (moveCount > 0) {
            moveCount--;
        }
    }

    public void pushCommand(GameCommand command) {
        undoStack.push(Objects.requireNonNull(command));
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public GameCommand popCommand() {
        return undoStack.isEmpty() ? null : undoStack.pop();
    }

    public boolean isWon() {
        return !goalPositions.isEmpty()
                && boxPositions.containsAll(goalPositions)
                && boxPositions.size() == goalPositions.size();
    }
}
