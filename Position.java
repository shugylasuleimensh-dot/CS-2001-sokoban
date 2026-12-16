package sokoban.model;

import java.util.Objects;

public final class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("Position coordinates must be non-negative: (" + row + ", " + col + ")");
        }
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Position translate(Direction direction) {
        Objects.requireNonNull(direction, "direction must not be null");
        int nextRow = row + direction.getDeltaRow();
        int nextCol = col + direction.getDeltaCol();
        if (nextRow < 0 || nextCol < 0) {
            throw new IllegalArgumentException("Resulting position out of non-negative bounds");
        }
        return new Position(nextRow, nextCol);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position other)) return false;
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
