package sokoban.model;

public class FloorCell extends Cell {
    private final boolean goal;

    public FloorCell(Position position, boolean goal) {
        super(position);
        this.goal = goal;
    }

    public boolean isGoal() {
        return goal;
    }

    @Override
    public boolean isPassable() {
        return true;
    }

    @Override
    public char getBaseSymbol() {
        return goal ? '.' : ' ';
    }
}
