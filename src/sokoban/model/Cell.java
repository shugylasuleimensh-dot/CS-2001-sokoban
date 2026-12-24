package sokoban.model;

public abstract class Cell {
    private final Position position;

    protected Cell(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("Cell position must not be null");
        }
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public abstract boolean isPassable();

    public boolean canHoldBox() {
        return isPassable();
    }

    public abstract char getBaseSymbol();
}
