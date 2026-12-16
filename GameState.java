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
    private final Set<Position> gravityBoxPositions;
    private final Set<Position> supportBoxPositions;
    private final Set<Position> goalPositions;
    private final Deque<GameCommand> undoStack;
    private int moveCount;
    private final Position initialPlayerPosition;
    private final Set<Position> initialBoxPositions;
    private final Set<Position> initialGravityBoxPositions;
    private final Set<Position> initialSupportBoxPositions;

    public GameState(
            Cell[][] grid,
            Position playerPosition,
            Set<Position> boxes,
            Set<Position> goals
    ) {
        this(grid, playerPosition, boxes, goals, Collections.emptySet(), Collections.emptySet());
    }

    public GameState(
            Cell[][] grid,
            Position playerPosition,
            Set<Position> boxes,
            Set<Position> goals,
            Set<Position> gravityBoxes
    ) {
        this(grid, playerPosition, boxes, goals, gravityBoxes, Collections.emptySet());
    }

    public GameState(
            Cell[][] grid,
            Position playerPosition,
            Set<Position> boxes,
            Set<Position> goals,
            Set<Position> gravityBoxes,
            Set<Position> supportBoxes
    ) {
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            throw new IllegalArgumentException("Grid must be non-empty");
        }
        this.grid = copyGrid(grid);
        this.playerPosition = Objects.requireNonNull(playerPosition, "playerPosition must not be null");
        this.boxPositions = new LinkedHashSet<>(Objects.requireNonNull(boxes, "boxes must not be null"));
        this.gravityBoxPositions = new LinkedHashSet<>(
                Objects.requireNonNull(gravityBoxes, "gravityBoxes must not be null"));
        if (!this.boxPositions.containsAll(this.gravityBoxPositions)) {
            throw new IllegalArgumentException("Gravity boxes must also be present in box positions");
        }
        this.supportBoxPositions = new LinkedHashSet<>(
                Objects.requireNonNull(supportBoxes, "supportBoxes must not be null"));
        if (!this.boxPositions.containsAll(this.supportBoxPositions)
                || !Collections.disjoint(this.gravityBoxPositions, this.supportBoxPositions)) {
            throw new IllegalArgumentException(
                    "Support boxes must be present in box positions and cannot be gravity boxes");
        }
        this.initialPlayerPosition = this.playerPosition;
        this.initialBoxPositions = Collections.unmodifiableSet(
                new LinkedHashSet<>(this.boxPositions)
        );
        this.initialGravityBoxPositions = Collections.unmodifiableSet(
                new LinkedHashSet<>(this.gravityBoxPositions));
        this.initialSupportBoxPositions = Collections.unmodifiableSet(
                new LinkedHashSet<>(this.supportBoxPositions));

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
        this.gravityBoxPositions.clear();
        this.gravityBoxPositions.addAll(this.initialGravityBoxPositions);
        this.supportBoxPositions.clear();
        this.supportBoxPositions.addAll(this.initialSupportBoxPositions);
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

    public boolean canBoxEnter(Position from, Position to) {
        return isInside(to) && getCellAt(to).canHoldBox();
    }

    public Set<Position> getBoxPositions() {
        return Collections.unmodifiableSet(boxPositions);
    }

    public Set<Position> getGravityBoxPositions() {
        return Collections.unmodifiableSet(gravityBoxPositions);
    }

    public Set<Position> getSupportBoxPositions() {
        return Collections.unmodifiableSet(supportBoxPositions);
    }

    public Set<Position> getGoalPositions() {
        return goalPositions;
    }

    public void moveBox(Position from, Position to) {
        if (!boxPositions.remove(from)) {
            throw new IllegalStateException("No box at source position: (" + from.getRow() + ", " + from.getCol() + ")");
        }
        boxPositions.add(to);
        if (gravityBoxPositions.remove(from)) {
            gravityBoxPositions.add(to);
        }
        if (supportBoxPositions.remove(from)) {
            supportBoxPositions.add(to);
        }
    }

    public void restoreBoxes(Set<Position> boxes, Set<Position> gravityBoxes) {
        restoreBoxes(boxes, gravityBoxes, Collections.emptySet());
    }

    public void restoreBoxes(Set<Position> boxes, Set<Position> gravityBoxes,
                             Set<Position> supportBoxes) {
        boxPositions.clear();
        boxPositions.addAll(boxes);
        gravityBoxPositions.clear();
        gravityBoxPositions.addAll(gravityBoxes);
        supportBoxPositions.clear();
        supportBoxPositions.addAll(supportBoxes);
    }

    public void restoreTurn(Position player, Set<Position> boxes,
                            Set<Position> gravityBoxes, Set<Position> supportBoxes,
                            int moves) {
        setPlayerPosition(player);
        restoreBoxes(boxes, gravityBoxes, supportBoxes);
        moveCount = moves;
    }

    public void applyGravity() {
        boolean moved;
        do {
            moved = false;
            Set<Position> fallingBoxes = new LinkedHashSet<>(gravityBoxPositions);
            for (Position box : fallingBoxes) {
                Position below = box.translate(sokoban.model.Direction.DOWN);
                while (isInside(below)
                        && canBoxEnter(box, below)
                        && !isGravityBarrier(below)
                        && !hasBoxAt(below)
                        && !playerPosition.equals(below)) {
                    moveBox(box, below);
                    box = below;
                    below = box.translate(sokoban.model.Direction.DOWN);
                    moved = true;
                }
            }
        } while (moved);
    }

    private boolean isGravityBarrier(Position position) {
        Cell cell = getCellAt(position);
        return cell instanceof FloorCell && ((FloorCell) cell).isUpwardEntryOnly();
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
        if (goalPositions.isEmpty()) {
            return false;
        }
        for (Position goal : goalPositions) {
            if (!boxPositions.contains(goal) || supportBoxPositions.contains(goal)) {
                return false;
            }
        }
        return true;
    }
}
