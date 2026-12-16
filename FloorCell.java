package sokoban.model;

public class FloorCell extends Cell {
    private final boolean goal;
    private final boolean playerOnly;
    private final boolean upwardEntryOnly;

    public FloorCell(Position position, boolean goal) {
        this(position, goal, false, false);
    }

    public FloorCell(Position position, boolean goal, boolean playerOnly) {
        this(position, goal, playerOnly, false);
    }

    public FloorCell(Position position, boolean goal, boolean playerOnly, boolean upwardEntryOnly) {
        super(position);
        this.goal = goal;
        this.playerOnly = playerOnly;
        this.upwardEntryOnly = upwardEntryOnly;
    }

    public boolean isGoal() {
        return goal;
    }

    public boolean isPlayerOnly() {
        return playerOnly;
    }

    public boolean isUpwardEntryOnly() {
        return upwardEntryOnly;
    }

    @Override
    public boolean isPassable() {
        return true;
    }

    @Override
    public boolean canHoldBox() {
        return upwardEntryOnly || !playerOnly;
    }

    @Override
    public char getBaseSymbol() {
        return upwardEntryOnly ? '^' : (playerOnly ? ':' : (goal ? '.' : ' '));
    }
}
